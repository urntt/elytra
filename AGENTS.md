# AGENTS.md

Instructions for AI coding agents working in this repository. `CLAUDE.md` imports this file, so keep all agent guidance here.

## Project

`elytra` is a client-side [Fabric](https://fabricmc.net/) mod for Minecraft: Java Edition that gives the local player more control over elytra flight: gliding without an elytra or not at all, starting and stopping glides, steering them with the movement keys, keeping them clear of walls, swapping elytras and chestplates, and boosting with client-side firework rockets.

The configuration modes, the configuration screen, and the optional OneConfig integration follow [urntt/noclip](https://github.com/urntt/noclip); the main switch's scene rules (defaults, reset rules, and multiplayer rules) follow [urntt/nojumpdelay](https://github.com/urntt/nojumpdelay), as noclip's do. Consult them for verified 26.x API usage, OneConfig API usage, and screen patterns; keep the mods' conventions aligned.

## Project decisions

These decisions are settled. Do not deviate from them without the user's explicit approval.

### Minecraft and toolchain

- Development started on Minecraft 26.3 with Java 25. `gradle.properties` is the single source of truth for the mod, Minecraft, Fabric Loader, Loom, Fabric API, Mod Menu, OneConfig, and Java versions. `build.gradle`, `fabric.mod.json`, the mixin config, and the CI workflows read them from there; do not restate them elsewhere.
- Follow the latest official Fabric template ([FabricMC/fabric-example-mod](https://github.com/FabricMC/fabric-example-mod), also available from the [template generator](https://fabricmc.net/develop/template/)): the `net.fabricmc.fabric-loom` Gradle plugin, Mojang's official names with no `mappings` dependency, and `implementation` (not `modImplementation`) for dependencies. Do not use Yarn.
- Pin `loom_version` to a release version instead of the template's `-SNAPSHOT`, so builds are reproducible.
- Target only the latest stable (release) Minecraft version. Updates, fixes, and new features are always developed against it. Snapshots, pre-releases, and release candidates are not supported targets.
- Do not maintain older Minecraft versions and do not set up multi-version builds (no per-version branches, no Stonecutter or other preprocessors). When a new stable version is released, port the mod to it and drop the previous one.

### Identity

| Item | Value |
| --- | --- |
| Mod ID | `elytra` |
| Display name | `elytra` |
| Maven group | `com.urntt` |
| Base package | `com.urntt.elytra` |
| Version format | `<SemVer>+<Minecraft version>`, for example `1.0.0+26.3` |
| License | MIT |

The mod version itself follows [Semantic Versioning](https://semver.org/); the `+<Minecraft version>` suffix is build metadata naming the Minecraft version the build targets. Version numbers start at `1.0.0`.

### Distribution

- Releases are published only as GitHub Releases. Do not publish to Modrinth, CurseForge, or any other mod platform, and do not add publishing tooling for them.
- `README.md` must clearly warn that this is a movement modification: it may conflict with server movement checks (the `player_movement_check` and `elytra_movement_check` game rules) and anti-cheat systems, and using it in multiplayer may get the player set back, kicked, or banned. It must also state that the mod does not try to bypass any anti-cheat, and that it is disabled in multiplayer until the player enables it: in custom mode through the multiplayer mode on the configuration screen, and in OneConfig mode, where the main switch is off until the player turns it on and the features then apply on every server.

### Scope and behavior

- Client-only: `fabric.mod.json` declares `"environment": "client"`. There is no server-side component and no networking beyond the vanilla packets a player sends anyway (the "start fall flying" command and inventory clicks).
- The mod does not try to bypass or hide from anti-cheat systems. Do not add packet spoofing (for example faking `onGround` to avoid fall damage), movement disguises, or anything else whose purpose is to get past server checks.
- Only the local player (`LocalPlayer`) is affected. Every other entity, including other players and the integrated server's copy of the local player, keeps vanilla behavior.
- Configuration mode, shown as the first button of the configuration screen, as in noclip:
  - Disabled: every feature is off, and the toggle and action keys change nothing and say so on the action bar.
  - Custom: the mod's own settings apply: the main switch, the features, the numeric settings, the Chest Swap options, and the scene rules (the scene defaults, the reset rules, the multiplayer mode, and the server list).
  - OneConfig: the settings registered with OneConfig apply. OneConfig manages the main switch, the toggle on the mod's card, which is off by default, and the features, the numeric settings, and the Chest Swap options, with the custom defaults. It has no scene rules: once the main switch is on, the features apply in singleplayer and on every server, and OneConfig's profiles, each with its own values, take the place of server lists. Contradicting features turn each other off on OneConfig's page too. The mod's own screen shows these settings greyed out with the values OneConfig applies, without the defaults, reset, and multiplayer sections, next to an "Open in OneConfig" button, and the mode button's tooltip repeats the multiplayer warning. This mode is only offered when OneConfig is installed.
  - The mode is stored only once the player picks one with the mode button. Until then, OneConfig mode applies while OneConfig is installed and custom mode otherwise; a configuration file from 1.2.0 or earlier keeps its settings and has no chosen mode. If the configuration file selects OneConfig mode but OneConfig is missing, the mod behaves as in custom mode and keeps the saved mode until the player changes it.
  - `ElytraSettings` is what the mod reads, `EditableSettings` what the toggle keys and reset rules change, and `ElytraValues` holds the defaults of each mode.
- The features are listed in `Feature`. Each has its own toggle key binding, unbound by default; each toggle changes the settings of the configuration mode (the mod's own in custom mode, OneConfig's in OneConfig mode), shows the new state on the action bar, and saves it. All features are off by default.
- A main switch gates all features at once, as one setting for all of them. In custom mode it follows nojumpdelay's single toggle: it is on by default and has its own toggle key binding (unbound by default), a singleplayer default and a server default (both on), and the reset rules "reset on world exit" and "reset on game exit" (both off). A reset restores the scene's default when the player joins an allowed scene, never on exit, so it uses the next scene's default and still works after a crash. Resets change only the main switch, never the features' own states. These scene rules (`SceneRules`) exist only in custom mode.
- Contradicting features are grouped in `Feature.Group`: turning one on turns the others in its group off (Fake Elytra and No Gliding; Ground Glide and Instant Landing; Fully Controlled Flying, Partially Controlled Flying, and Autopilot).
- `FeatureController` is the single owner of whether a feature is active: the main switch and the feature are on, and the current scene (singleplayer or a multiplayer server, determined on join) is allowed. It also applies the reset rules and the contradicting groups. It reads the settings of the configuration mode through suppliers, so the logic game test can give it any settings. Settings without scene rules (OneConfig's) allow every scene and reset nothing.
- The multiplayer mode is a hard limit: `DISABLED` (the default) rules out every server, `WHITELIST` allows only servers in the server list, and `BLACKLIST` allows every server except those in it. On a ruled-out server every feature stays off whatever the main switch says, and the keys only report that the mod is disabled there. Joining another player's LAN world or a Realm counts as multiplayer. Server list entries match like nojumpdelay's: by host (case-insensitive, after IDN conversion, valid domain name or IP address) and by port only when the entry specifies one.
- `GlideController` owns gliding on top of the server's fall flying flag. Fake Elytra and Ground Glide keep a client-side glide that the server does not know about; everything else starts and stops glides with the vanilla "start fall flying" command, which the server answers by starting a glide or by stopping one in progress. With a usable elytra, a client-side glide is handed back to the server once the player is airborne again. A glide started before the server's end of the previous one reached the client (a jump on landing with Instant Fly, or a press with Instant Landing) would only end the previous one, so it starts the moment that end arrives, when the client applies the server's update, or is dropped when the player lands first.
- Instant Landing ends a server glide on the client in the tick its movement touches the ground, and hides the server's glide flag until the server's end arrives. It sends nothing; the server still ends the glide on its own. Starting a glide in the meantime shows the server's glide again instead of sending the command. If the server missed the landing (the player left the ground before the server's next tick), its glide stays hidden until the player starts gliding or lands again.
- Keep Pose While Gliding changes only how the local client treats the local player's glide: `Player.getDesiredPose` yields `STANDING` instead of `FALL_FLYING` (which keeps the standing hitbox and eye height), the pose is recomputed at once when the server's `FALL_FLYING` pose arrives, and the render state, the elytra wing animation, and the cape do not see the glide. The server keeps its own gliding pose.
- Feature ids are saved in the configuration file. When one is renamed, map the old id to the new one in `ElytraConfig`'s `RENAMED_FEATURES`, so saved states carry over (Insta Stop became Instant Stop after 1.0.0). Key binding names follow the ids, so renamed features need their keys bound again; say so in the changelog.
- Elytra Boost spawns firework rockets on the client only, with negative entity IDs, and removes them after the configured duration.
- Chest Swap and Elytra Replace move items only with ordinary clicks in the player's own inventory menu, never while another container is open or an item is on the cursor.
- The numeric settings are listed in `Tuning` with their defaults; their ranges and slider steps are compile-time constants in `TuningRanges`, so OneConfig's slider annotations can use them too.
- Autopilot's pitches and switching speeds are constants in `FlightControl`, chosen by simulating vanilla's glide physics (see the comment there). Re-check them if Mojang changes `LivingEntity.updateFallFlyingMovement`.
- The configuration screen is built from vanilla widgets and opens through Mod Menu, the "open settings" key binding, which is also unbound by default, and the "Original menu" link on OneConfig's page. Settings are laid out two per row under section headers; the numeric settings and the Chest Swap options sit under their feature's name.

### Localization

- All user-facing text, including key binding names, the key binding category, action bar messages, the configuration screen, and the OneConfig option titles, uses translation keys. `SettingKeys` holds the settings' keys as compile-time constants, so OneConfig's annotations can use them; OneConfig translates a title, description, or subcategory that is a translation key. Never hard-code display strings.
- Provide translations for `en_us` and `zh_cn`, and keep both complete whenever a translation key is added or changed.
- Keep tooltips short enough for the smallest window (854 x 480, a GUI 240 pixels high). A tooltip that does not fit below its widget is drawn above the cursor and runs off the top of the screen; the mode button, the first widget of the settings screen, has room for 15 lines. English is usually the longest, and `ElytraConfigScreenGameTest` checks every tooltip of the settings screen in English.

### Dependencies

- Required: Fabric Loader and Fabric API.
- Optional: Mod Menu, declared under `suggests` in `fabric.mod.json`. The mod must load and work normally without it, so Mod Menu classes may only be referenced from the Mod Menu entrypoint.
- Optional: [OneConfig](https://modrinth.com/mod/oneconfig), approved by the user and declared under `suggests`. The build only compiles against its API (`clientCompileOnly`); it is never bundled. OneConfig classes may only be referenced from the `com.urntt.elytra.compat.oneconfig` package, which OneConfig reaches through its `oneconfig:config` entrypoint, so the mod loads and works normally without it. The rest of the mod reaches it only through `compat.OneConfigBridge`.
- Test-only: OneConfig and its dependencies (Fabric Language Kotlin, PolyCompose), from the Modrinth Maven repository at the Modrinth version ids in `gradle.properties` next to `oneconfig_version`, are loaded into the development client only with `-PoneConfigRuntime=true`. Update the ids together with `oneconfig_version`.
- The mod's own configuration is hand-written without a config library: a JSON file in the Fabric config directory, serialized with Gson (bundled with Minecraft). The mod's configuration screen uses vanilla widgets.
- Do not add other dependencies without the user's explicit approval.

### Implementation

- Language: Java only.
- Source sets: `src/main` holds only `fabric.mod.json` and the icon. All code and client resources live in `src/client`, and the client game tests live in `src/gametest`.
- The icon follows those of urntt's other mods (hiteffect, noclip): the same hair clip, with an elytra shaped like the vanilla item (two wings hanging from a strap) in place of their pictogram. Its source is `art/icon.svg`. `src/main/resources/assets/elytra/icon.png` is rendered from it at 512 x 512 pixels with a transparent background; render it again whenever the SVG changes.
- Mixins: prefer the MixinExtras injectors bundled with Fabric Loader (for example `@ModifyExpressionValue` and `@WrapOperation`) over `@Redirect` and `@Overwrite`, to stay compatible with other mods and keep porting work small. Every handler checks for `LocalPlayer` before changing anything.
- OneConfig settings are written through their property in the config tree (`getTree().getProp(...).setAs(...)`), never by assigning the field: OneConfig's card and menus only follow changes made through the property. A property change is not written to OneConfig's file until OneConfig saves for another reason (for example when its screen closes), so the OneConfig config calls `save()` after each change, as every setter of the mod's own configuration saves. The property ids, which are the fields' names and the keys in OneConfig's file, and the file's name are constants in `OneConfigBridge`.

### Testing

- The client game tests in `src/gametest` start Minecraft and measure every feature against vanilla in the same setup:
  - `ElytraLogicGameTest`: defaults, the configuration file, the configuration modes and upgrades, slider values, contradicting features, the main switch, the multiplayer rules, the reset rules (including "reset on game exit", which needs a fresh controller), settings without scene rules, and address matching.
  - `ElytraConfigScreenGameTest`: the configuration modes on the screen (clicked with the mouse), which settings are shown, greyed out, and applied in each mode, where vanilla draws every tooltip of the settings screen in each mode (including a saved OneConfig mode without OneConfig), the OneConfig page, and screenshots of the settings screens in both languages.
  - `ElytraGlideGameTest`: toggle keys in each configuration mode (in OneConfig mode, also OneConfig's file and the mod's card in OneConfig's mod list), the main switch and its reset on world exit, Instant Fly (including holding jump through repeated landings), Instant Stop, No Gliding, Fake Elytra, Ground Glide, Stop Flying in Water, Keep Pose While Gliding (pose, hitbox, eye and camera height, render state, and third-person screenshots), and the key that opens the settings screen.
  - `ElytraFlightGameTest`: Fully and Partially Controlled Flying, No Crash at a wall and at an unloaded chunk, Elytra Boost, and Autopilot.
  - `ElytraEquipmentGameTest`: Elytra Replace (including during a glide) and Chest Swap, on the client and on the server.
  - `ElytraMultiplayerGameTest`: each multiplayer mode on a local dedicated server.
  - `ElytraLatencyGameTest`: Instant Landing against vanilla's landing, jumping and gliding again right after landing, Instant Fly while holding jump, and a landing the server missed, on a local dedicated server over a connection that `SimulatedLatency` delays.
- Keep them passing and extend them when behavior changes.
- The run directory starts empty, so `ElytraConfigScreenGameTest` runs before the tests that join a world to see the configuration without a chosen mode. It leaves custom mode selected, and the world tests select custom mode themselves.
- OneConfig stores its settings in the same config directory as the mod's own `elytra.json` and watches its files, so its config file must keep a different name (`elytra-oneconfig.json`).
- The test mod has mixins of its own (`elytra-gametest.mixins.json`), which only observe: one records where vanilla draws each tooltip, and an accessor reads a widget's tooltip. The tooltip check hovers each widget with the real mouse in the 854 x 480 test window, in English, and requires that the drawn tooltip is that widget's and fits on the screen.
- The check of the mod's card in OneConfig's mod list compares two screenshots: the card's name bar is OneConfig's blue while the main switch is on and grey while it is off. It depends on OneConfig's look, so if it fails after an OneConfig update, look at the screenshots first. The tests open the mod list through `OneConfigScreens`, the only test class that references OneConfig (its `ui` module, `gametestCompileOnly`), and only while OneConfig is installed. OneConfig's file is read before OneConfig's screen opens, because closing that screen saves and would hide a missing `save()`.
- Run the client game tests twice: without extra mods, and with `-PoneConfigRuntime=true`, which also checks OneConfig mode; CI does both. With OneConfig loaded, a failing test crashes the game but the process does not exit, so a failing run only ends at its timeout: `timeout-minutes` in CI, and run it under `timeout` locally.
- Headless machines such as CI render with Mesa's lavapipe, a Vulkan driver that runs on the CPU, because Xvfb offers no sRGB-capable OpenGL visuals. Since 26.4, Minecraft's Vulkan backend skips CPU devices unless the system property `renderpearl.vulkan.allowcpudevice` is set, so `build.gradle` sets it for the `clientGameTest` run only. Without a backend the game shows a blocking error dialog, so a headless run then hangs instead of failing.
- The dedicated server needs `eula = true` in the `configureTests` block of `build.gradle`; it accepts the Minecraft EULA only for that local test server.
- After porting to a new Minecraft version, run the client game tests. A successful build does not prove that the mixins still have the intended effect.
- `README.md` describes how to run them, including on a headless machine.

### CI, releases, and changelog

- GitHub Actions (`.github/workflows/build.yml`) builds the project and runs the client game tests on every push and pull request: without extra mods and with OneConfig.
- Both workflows cache Gradle's dependencies through `actions/setup-java` and share that cache, because Maven Central rate-limits GitHub's runners. The cache key covers the Gradle files and `gradle.properties` without `mod_version`, so a release build restores what the CI build of the same commit downloaded, and a release commit reuses the cache of the commit before it.
- Maintain `CHANGELOG.md` following [Keep a Changelog](https://keepachangelog.com/). Record every user-visible change under `Unreleased` in the same change that introduces it.
- `.github/workflows/release.yml` builds the mod and publishes a GitHub Release for the project version, with the jar attached and the matching `CHANGELOG.md` section as release notes. It runs when a tag `v<version>` (for example `v1.0.0+26.3`) is pushed, or when started manually on a branch, in which case it creates that tag on the branch's latest commit. It fails if a pushed tag does not match the project version, if the changelog has no section for the version, or if the release already exists.
- Release only when the user asks. To release, set `mod_version` in `gradle.properties`, rename `Unreleased` in `CHANGELOG.md` to `[<version>] - <YYYY-MM-DD>` above a new empty `Unreleased` section, commit, and push. Then start the release workflow on `main`. Claude Code cloud sessions cannot push tags, so start the workflow through the GitHub Actions API instead.

## Engineering principles

- Fix root causes, not symptoms. Diagnose the underlying cause before implementing a permanent fix. If an immediate mitigation is necessary, treat it as temporary and follow through with a root-cause fix.
- Prefer configuration-driven design for values that are expected to vary by environment, deployment, or product requirements. Avoid unexplained or duplicated magic values, but do not introduce configuration where a well-named constant is the clearer source of truth.
- Preserve a single source of truth and clear ownership for data, state, configuration, business logic, and authoritative documentation. Avoid duplicating canonical information across multiple locations.
- Do not maintain parallel legacy and replacement implementations without an explicit migration and removal plan.

## Documentation

- Keep documentation aligned with the code. When a code change affects documented behavior, APIs, architecture, configuration, workflows, or usage, update the relevant documentation in the same change.
- Keep each document's responsibility clear. For example, use `README.md` for project overview and usage, and `VISION.md` for product direction, architectural principles, or long-term decisions.
- Always specify a language identifier for fenced code blocks in Markdown.

## Language

- Communicate with the user in Chinese, including explanations, progress updates, and user-facing planning.
- Use English for development artifacts, including source code, comments, docstrings, documentation, READMEs, Git branch names, commit messages, and other deliverables intended to live in the repository.
- As an exception, `README.md` may include a Simplified Chinese translation alongside the English text.

## Git

- Do not change or override the Git author or committer identity. When an identity must be configured for commits created during the task, use:
  - Name: `urntt`
  - Email: `urntts@gmail.com`
- Do all actions on the user's behalf. Do not rewrite existing commit authorship unless explicitly requested. Do not add `Co-Authored-By` trailers or session links to commit messages or pull request descriptions.
- Develop on `main` and push directly to it. Branches and pull requests are not required.
- Because changes land on `main` without review, make sure `./gradlew build` and the client game tests pass locally before pushing.
- If a branch is used, give it a category-based prefix that reflects the purpose of the change, such as `feat/`, `fix/`, `refactor/`, `docs/`, `test/`, or `chore/`.
- Follow the [Conventional Commits](https://www.conventionalcommits.org/) specification for commit messages.
