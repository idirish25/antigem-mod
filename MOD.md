# AntiGem Pro

A fork of [AntiGem](https://github.com/antigem/antigem) 3.0.0-beta.9, built from the source archive of that release.

## What it changes

- **The Thinking switch always works.** Some models (for example OpenCode's free DeepSeek V4.1 Flash) list only
  effort levels such as `low`, `high` and `max`, so the app used to say the model always thinks and could not be
  turned off. Now the switch is shown for every model that can think. Turning it off asks the bridge to add a
  `none` level to that model's OpenCode config (a `reasoningEffort: "none"` setting, plus DeepSeek's
  `chat_template_kwargs.thinking = false`), reloads OpenCode, and selects it.
- **Updates come from this fork.** The in-app updater reads this repository's `published.json` and releases instead of
  upstream's.
- **X11 Desktop works.** Termux:X11 and its companion package are built for AntiGem Pro's own package: the X11 app is
  `ai.antimod.x11` (shared UID `ai.antimod`, signed with this repo's key) and the companion's scripts and loader use
  `/data/data/ai.antimod`. The `build-x11-companion` job in `.github/workflows/release.yml` builds them from
  `idirish25/termux-x11` (the fork's Gradle accepts `-PantigemAppId=ai.antimod`) and uploads them to the same release
  as `antigem-termux-x11-sharedUid.apk` and `antigem-termux-x11-*-all.deb`; `X11DesktopManager` downloads them from
  the release with the same tag as the installed app version (GitHub's `/releases/latest` skips prerelease betas).

Everything else is the unmodified AntiGem 3.0.0-beta.9 source.

## Build and release

`.github/workflows/release.yml` builds the arm64, chroot and x86_64 release APKs on GitHub Actions and publishes them as a GitHub Release. A push that changes `version.json` starts it (or run it by hand from the Actions tab). After the release is uploaded, the same workflow writes `published.json`, the changelog and the app guide back to `main`.

- The APKs are built as **AntiGem Pro** with the package id `ai.antimod`, so they install next to the official
  AntiGem instead of replacing it. Its chats, settings and login are separate.
- The release APKs are signed with the key in the repository secret `RELEASE_KEYSTORE_BASE64`. Keep that secret: an
  update can only install over the app if it is signed with the same key. A local copy of the keystore is kept
  outside the repository (in the `keystore/` folder, which Git ignores).
- The Network Interceptor engine is the one published by upstream; `netcap/release.json` pins its hashes.

## Versioning

`version.json` holds the version. `3.0.0-beta.11` (code 182) is the current release (named AntiGem Pro). Bump the
beta `version_code` and `version_name` for every new release, or the updater will not see it.
