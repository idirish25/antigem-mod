package opencode

import (
	"encoding/json"
	"net/http"
	"os"
	"path/filepath"
	"strings"
)

// Thinking levels: OpenCode lists a model's variants ("low", "high"…) but some models have no "off" level, so their
// Thinking switch cannot be turned off. When the user turns thinking off for such a model, the app asks the bridge
// for a "none" variant; it is kept here and merged into OpenCode's config as a model override.

func (m *Manager) thinkingPath() string { return filepath.Join(m.dataDir(), "thinking_off.json") }

// loadThinking reads which models got a no-thinking variant ("provider/model" → true). Callers hold provMu.
func (m *Manager) loadThinking() map[string]bool {
	set := map[string]bool{}
	data, err := os.ReadFile(m.thinkingPath())
	if err != nil {
		return set
	}
	_ = json.Unmarshal(data, &set)
	return set
}

// applyThinking adds the saved "none" variants to the providers written into OpenCode's config (see writeConfig).
// OpenCode merges a config model's variants into the model it already lists, so this adds an off level without
// touching the others.
func applyThinking(providers map[string]interface{}, set map[string]bool) {
	for ref, off := range set {
		if !off {
			continue
		}
		pid, mid, ok := strings.Cut(ref, "/")
		if !ok || pid == "" || mid == "" {
			continue
		}
		p, _ := providers[pid].(map[string]interface{})
		if p == nil {
			p = map[string]interface{}{}
			providers[pid] = p
		}
		models, _ := p["models"].(map[string]interface{})
		if models == nil {
			models = map[string]interface{}{}
			p["models"] = models
		}
		entry, _ := models[mid].(map[string]interface{})
		if entry == nil {
			entry = map[string]interface{}{}
			models[mid] = entry
		}
		variants, _ := entry["variants"].([]interface{})
		hasNone := false
		for _, v := range variants {
			if vm, _ := v.(map[string]interface{}); vm != nil && vm["id"] == "none" {
				hasNone = true
				break
			}
		}
		if hasNone {
			continue
		}
		variant := map[string]interface{}{
			"id":       "none",
			"settings": map[string]interface{}{"reasoningEffort": "none"},
		}
		// DeepSeek's hybrid models switch thinking off with this request field (OpenCode does the same for them).
		if strings.Contains(strings.ToLower(mid), "deepseek") {
			variant["body"] = map[string]interface{}{"chat_template_kwargs": map[string]interface{}{"thinking": false}}
		}
		entry["variants"] = append(variants, variant)
	}
}

// handleThinking: GET the models with a no-thinking variant;
//
//	POST {"provider","model","enabled"} adds or removes one (the config is rewritten and reloaded).
func (m *Manager) handleThinking(w http.ResponseWriter, r *http.Request) {
	switch r.Method {
	case http.MethodGet:
		m.provMu.Lock()
		set := m.loadThinking()
		m.provMu.Unlock()
		refs := make([]string, 0, len(set))
		for ref, off := range set {
			if off {
				refs = append(refs, ref)
			}
		}
		writeJSON(w, http.StatusOK, map[string]interface{}{"success": true, "models": refs})
	case http.MethodPost:
		var req struct {
			Provider string `json:"provider"`
			Model    string `json:"model"`
			Enabled  bool   `json:"enabled"`
		}
		if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
			writeJSON(w, http.StatusBadRequest, map[string]interface{}{"success": false, "error": "invalid request: " + err.Error()})
			return
		}
		req.Provider, req.Model = strings.TrimSpace(req.Provider), strings.TrimSpace(req.Model)
		if req.Provider == "" || req.Model == "" {
			writeJSON(w, http.StatusBadRequest, map[string]interface{}{"success": false, "error": "provider and model are required"})
			return
		}
		ref := req.Provider + "/" + req.Model
		m.provMu.Lock()
		set := m.loadThinking()
		if req.Enabled {
			set[ref] = true
		} else {
			delete(set, ref)
		}
		err := writePrivate(m.thinkingPath(), set)
		m.provMu.Unlock()
		if err != nil {
			writeJSON(w, http.StatusOK, map[string]interface{}{"success": false, "error": err.Error()})
			return
		}
		if err := m.writeConfig(); err != nil {
			writeJSON(w, http.StatusOK, map[string]interface{}{"success": false, "error": err.Error()})
			return
		}
		m.reloadQuietly(r.Context())
		writeJSON(w, http.StatusOK, map[string]interface{}{"success": true})
	default:
		w.Header().Set("Allow", "GET, POST")
		writeJSON(w, http.StatusMethodNotAllowed, map[string]interface{}{"success": false, "error": "method not allowed"})
	}
}
