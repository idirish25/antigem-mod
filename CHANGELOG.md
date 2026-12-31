# AntiGem changelog

Every change in every AntiGem release, newest first. Prereleases are marked *alpha* or *beta*.
This file is made from the history of `version.json` by `scripts/changelog_history.py` after each release: don't
edit it by hand.

For what the app can do today, see the [README](README.md) and the [docs](https://antigem.github.io/docs/). The whole
documentation as one text file, for AI tools: [llms-full.txt](https://antigem.github.io/llms-full.txt).

## 3.0.0-beta.11 (beta) · 2026-12-31

1. Fixed X11 Desktop in AntiGem Pro: Termux:X11 and its companion package now download from this app version's release, not GitHub's “latest” release (which skipped beta releases and had no X11 files). Termux:X11 now installs and the Linux desktop starts
2. X11 Desktop works in AntiGem Pro: Termux:X11 and its companion package are now built for AntiGem Pro's own package (ai.antimod.x11, signed with the same key) and published with each release. The app downloads and installs the right build, so it no longer reports Termux:X11 as not installed
3. Rebuilt on AntiGem 3.0.0-beta.9 as AntiGem Pro (package ai.antimod), installed beside the official AntiGem with separate data
4. The Thinking switch always works: turning it off adds a no-thinking level for models that list none
5. Updates come from this fork's GitHub releases
6. Long-press your floating pet over another app and tap Talk to start Jarvis. For a shortcut, set Double-tap to “Talk to Jarvis” in Settings → Appearance → Pets → Outside the app
7. Scroll wide chat tables sideways in Grid. For tables with three or more columns that don’t fit the screen, switch to Cards to expand one row or all rows at once
8. Zoomed images look sharper in chat and Mini Apps. Tap a full-screen chat image to hide or show the controls, or tap Reset Zoom to fit it to the screen
9. Set a separate startup timeout for each Codex MCP server. After saving, check the connection, view error details or retry a failed reload without re-entering your settings
10. Jarvis no longer marks Antigravity cloud tasks as finished too early. It keeps watching after a “no progress” alert so it can report the result when it arrives
11. Improved Antigravity cloud chat recovery after a connection drops. Fixed out-of-order messages and missing approval alerts
12. Jarvis quick settings now let you choose how long to wait for a follow-up, from 2 to 30 seconds. Starting Jarvis from the pet won’t interrupt an active voice call
13. Try the bottom bar in Settings without switching away from floating pills. Preview math and diagram formats without changing which ones are enabled
14. Improved Settings layouts in narrow windows and with large text. You can now use TalkBack actions or arrow keys to position a Jarvis picture or shortcut icon while cropping
15. Fixed the Connect to PC switch ignoring taps. You can now tap anywhere on the row to turn it on or off
16. REA now detects older JADX installations and checks that each component is installed before reporting success

## 3.0.0-beta.10 (beta) · 2026-12-30

1. X11 Desktop works in AntiGem Pro: Termux:X11 and its companion package are now built for AntiGem Pro's own package (ai.antimod.x11, signed with the same key) and published with each release. The app downloads and installs the right build, so it no longer reports Termux:X11 as not installed
2. Rebuilt on AntiGem 3.0.0-beta.9 as AntiGem Pro (package ai.antimod), installed beside the official AntiGem with separate data
3. The Thinking switch always works: turning it off adds a no-thinking level for models that list none
4. Updates come from this fork's GitHub releases
5. Long-press your floating pet over another app and tap Talk to start Jarvis. For a shortcut, set Double-tap to “Talk to Jarvis” in Settings → Appearance → Pets → Outside the app
6. Scroll wide chat tables sideways in Grid. For tables with three or more columns that don’t fit the screen, switch to Cards to expand one row or all rows at once
7. Zoomed images look sharper in chat and Mini Apps. Tap a full-screen chat image to hide or show the controls, or tap Reset Zoom to fit it to the screen
8. Set a separate startup timeout for each Codex MCP server. After saving, check the connection, view error details or retry a failed reload without re-entering your settings
9. Jarvis no longer marks Antigravity cloud tasks as finished too early. It keeps watching after a “no progress” alert so it can report the result when it arrives
10. Improved Antigravity cloud chat recovery after a connection drops. Fixed out-of-order messages and missing approval alerts
11. Jarvis quick settings now let you choose how long to wait for a follow-up, from 2 to 30 seconds. Starting Jarvis from the pet won’t interrupt an active voice call
12. Try the bottom bar in Settings without switching away from floating pills. Preview math and diagram formats without changing which ones are enabled
13. Improved Settings layouts in narrow windows and with large text. You can now use TalkBack actions or arrow keys to position a Jarvis picture or shortcut icon while cropping
14. Fixed the Connect to PC switch ignoring taps. You can now tap anywhere on the row to turn it on or off
15. REA now detects older JADX installations and checks that each component is installed before reporting success

## 3.0.0-beta.9 (beta) · 2026-12-29

1. Rebuilt on AntiGem 3.0.0-beta.9 as AntiGem Pro (package ai.antimod), installed beside the official AntiGem with separate data
2. The Thinking switch always works: turning it off adds a no-thinking level for models that list none
3. Updates come from this fork's GitHub releases
4. Long-press your floating pet over another app and tap Talk to start Jarvis. For a shortcut, set Double-tap to “Talk to Jarvis” in Settings → Appearance → Pets → Outside the app
5. Scroll wide chat tables sideways in Grid. For tables with three or more columns that don’t fit the screen, switch to Cards to expand one row or all rows at once
6. Zoomed images look sharper in chat and Mini Apps. Tap a full-screen chat image to hide or show the controls, or tap Reset Zoom to fit it to the screen
7. Set a separate startup timeout for each Codex MCP server. After saving, check the connection, view error details or retry a failed reload without re-entering your settings
8. Jarvis no longer marks Antigravity cloud tasks as finished too early. It keeps watching after a “no progress” alert so it can report the result when it arrives
9. Improved Antigravity cloud chat recovery after a connection drops. Fixed out-of-order messages and missing approval alerts
10. Jarvis quick settings now let you choose how long to wait for a follow-up, from 2 to 30 seconds. Starting Jarvis from the pet won’t interrupt an active voice call
11. Try the bottom bar in Settings without switching away from floating pills. Preview math and diagram formats without changing which ones are enabled
12. Improved Settings layouts in narrow windows and with large text. You can now use TalkBack actions or arrow keys to position a Jarvis picture or shortcut icon while cropping
13. Fixed the Connect to PC switch ignoring taps. You can now tap anywhere on the row to turn it on or off
14. REA now detects older JADX installations and checks that each component is installed before reporting success

## 3.0.0-beta.7 (beta) · 2026-12-25

1. Renamed the app to AI Gem
2. Fixed OpenCode installation and local Linux setup on 32-bit Android phones with a 64-bit kernel, including the Redmi 9A: the Termux bootstrap now uses the 32-bit ARM build while OpenCode and the bridge use the 64-bit kernel
3. Keeps the always-working Thinking switch and updates from this fork's GitHub releases

## 3.0.0-beta.6 (beta) · 2026-12-23

1. Renamed the app to AntiGem Pro
2. Installs as a separate app (package ai.antimod) beside the official AntiGem, even when AntiGem is already on the phone
3. Thinking can now be turned off for every model. When a model always thinks and lists no off level, turning the switch off first adds a no-thinking level for it
4. Updates are checked against this fork's GitHub releases

## 3.0.0-beta.5 (beta) · 2026-12-23

1. Thinking can now be turned off for every model. When a model always thinks and lists no off level, turning the switch off first adds a no-thinking level for it
2. The Thinking switch is now shown for every model that can think, instead of a message saying it cannot be turned off
3. Built from AntiGem 3.0.0-beta.4 source as AntiGem Mod (installs next to AntiGem)
4. Updates are checked against this fork's GitHub releases

## 3.0.0-beta.4 (beta) · 2026-12-23

1. Added a customizable bottom navigation bar. Pin and reorder your favorite pages in Settings → Chat & navigation → Bottom navigation
2. Fixed a database version mismatch that could prevent Teams from opening after an update. Your existing chats and team data are preserved
3. Network Interceptor now checks its engine at startup and automatically repairs it if a terminal package update replaced it

## 3.0.0-alpha.2 (alpha) · 2026-12-31

1. Added more options to Settings. The update is still in progress.

## 2.0.9 · 2026-12-31

1. This is the final update for AntiGem v2: development is now shifting to AntiGem v3 (alpha testing starting soon), and the next update will go straight to v3
2. Queue follow-up messages while any agent is replying. Edit, reorder or remove messages, pause the queue, or send each one manually
3. In Settings → Agents → Message queue, choose how long to wait before sending the next message and whether to keep queued messages and attachments after a restart. Restored queues start paused for review
4. Use Read aloud on a chat reply or selected text. Pause, resume, stop, or change the playback speed from 0.5× to 2×
5. The full-screen reader highlights the current sentence and word as it reads. Tap a sentence to jump to it, skip to the previous or next sentence, or turn auto-scroll off
6. Redesigned group and team chats. They now appear alongside other conversations in the sidebar, and the sidebar and New Chat offer shortcuts to start a group, message a member, or open Teams Hub
7. Teams members can now look up older decisions and exact messages in chats they have access to, including earlier DMs after a fresh start. They can also check their own work history and read the messages around a match
8. One-to-one Teams chats now use the agent and model you choose in New Chat. Group chats and tasks keep each member's configured agent and model, and changing a member's model or provider takes effect on their next reply in an existing chat
9. Your first message and a working indicator now appear while a Teams DM opens, group chats have more space around the text you type, picking an @mention places the cursor after the name and a space, and Teams overflow menus open next to their buttons
10. Built-in browser now supports file uploads with the system file picker (single and multiple files, accept-type filtering, and camera capture). Toggle it anytime under File uploads in the browser menu; the menu button now uses a three-line menu icon
11. Plain web links in chat are now tappable. Choose AntiGem's built-in browser or your phone's default browser and optionally remember your choice. Change it in Settings → Appearance → Open chat links in
12. Added a draggable button that opens the live Virtual screen preview while the display is running. Minimize the preview to return to the button
13. Preview and choose a custom font in Settings → Terminal. The terminal also reads ~/.termux/font.ttf and uses ~/.termux/colors.properties when Use app theme is off
14. Fixed accidental Page Up and Page Down presses when swiping across the terminal's extra keys to the text input page. The sessions drawer now has one Settings button, and you can hide the left-edge marker in Settings → Terminal → Show drawer swipe hint
15. Uninstall the CLI for Antigravity, Claude Code, Codex, OpenCode, or DeepSeek Harness from that agent's settings to free up storage. AntiGem keeps your chats, settings, and saved logins unless you choose to delete them too
16. Agent logos now appear in New Chat, Settings, onboarding, and the Sessions drawer (with icon filters), and Jarvis is available in the New Chat agent picker
17. Unsent New Chat drafts are now preserved when switching conversations, and the chat input card is slightly translucent when a theme wallpaper is active
18. Added a 0+ option for tool call grouping (previously 1+), and refreshed the token usage pill with a borderless look, softer colors, and exact cache counts for input, output, cache hits, cost, and model name
19. Jump-to-bottom button (↓) in chats now sits on the bottom-right by default with a translucent look, gently fades after 1s while you read, brightens as you scroll, and stays at full contrast with TalkBack on. Customize its position, edge distance, height above the input box, background/idle opacity, and fade delay with a live preview in Settings → Appearance → Jump to Bottom Button
20. Floating switcher and page overview settings are now in Settings → Appearance → Navigation pills. The switcher has a sparkles icon by default, an optional resizable right-edge handle you can drag up or down, and long-press to lock or unlock its position (with adjustable hold duration and panel lock button)
21. Added a configurable Response timeout setting under Providers for OpenCode, Claude Code, Codex, and DeepSeek Harness (with quick presets, custom duration, and per-provider overrides)
22. Fixed model thinking and reasoning effort controls across Codex, Claude Code, DeepSeek Harness, and OpenCode, including custom provider reasoning effort levels in OpenCode
23. OpenCode now loads its models automatically even when you use another agent by default, applies model and provider switches before the next message (including after a rate-limit error), and lets you name or rename connected provider accounts under Custom providers
24. Codex and Claude Code now show when a custom API is configured. If your selected model requires sign-in, New Chat offers configured API models and keeps your draft. Codex also shows when you're using an OpenAI API key and offers Switch to ChatGPT in Account & CLI
25. You can open the model picker and check usage during a reply, then switch models once the reply finishes or you stop it. Fixed idle chats showing a reply in progress after switching conversations in OpenCode, Codex, or DeepSeek Harness
26. Antigravity now refreshes its model list and quotas on account switch, clears stale quotas on sign-out, lets you retry sign-in cleanly after canceling the browser prompt, and adds an optional Disable AGY telemetry uploads setting for metered connections
27. If you skipped Linux setup during onboarding, Antigravity chat now offers to install the bootstrap. On devices without local setup support, it offers a shortcut to Connect to PC
28. The floating pet now comes back after Android closes AntiGem or you swipe the app out of Recents, and opens the floating chat properly. With Always enabled, it also returns after a reboot; choosing Exit hides it until you reopen AntiGem
29. Fixed a startup crash and an issue that prevented agents from starting when you opened AntiGem through a floating chat
30. Fixed crashes that could happen when AntiGem ran out of memory while loading long Antigravity chats, displaying large images or using the browser
31. Chats now load smaller image previews in the background so scrolling stays responsive. Antigravity shows previews of long notices and task results and frees memory when a reply finishes
32. Agent Memory now skips unchanged history and saves only new exchanges. Fixed duplicate saves and cases where an older copy could overwrite newer messages
33. Fixed missing prompts in OpenCode and brief flashes of the previous conversation when starting a new chat
34. MCP servers using an outdated device ID now show a warning, and editing and saving the server updates it to this phone's current device ID
35. Menus and dialogs now follow the layout direction of your chosen app language even when your phone uses a different direction. Fixed crashes in cloud previews and mini apps in some languages
36. Fixed Android foreground service startup crashes affecting the terminal, ADB, Jarvis, Network Interceptor, and voice calls, as well as startup crashes on some Android WebView versions, during beta update initialization, and when the Teams database fails to open (with a new Retry button on the Teams page)
37. Added file picker fallbacks for chat attachments, browser uploads, and imports (with a message if no picker can open), and fixed crashes when installing or updating AntiGem plugins from ZIP files on devices without a file picker
38. Fixed an error when the connection to the agent bridge closed while a request was finishing
39. Security hardening: prevented git argument injection and diff path traversal in the bridge, added size limits and staged extraction for archive installs and conversation restores, and updated the bridge and netcap Go toolchain to 1.26.12
