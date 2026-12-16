# elytra

## English

English | [中文](#中文)

A client-side Fabric mod for Minecraft: Java Edition that gives you more control over elytra flight. Each feature can be turned on and off on its own, from the configuration screen or with its own key, and a main switch turns all of them on or off at once. Only your own player is affected.

## Multiplayer warning

**This mod is disabled in multiplayer by default.**

In custom mode, it stays off on every server until you allow servers with the multiplayer mode on its configuration screen. In OneConfig mode, the main switch is off until you turn it on in OneConfig, and then the features you turned on apply on every server you join.

This mod changes player movement. Servers check how players move: the `player_movement_check` and `elytra_movement_check` game rules control vanilla's checks, and many servers also run anti-cheat plugins. Using this mod on a server can get your movement set back, get you kicked, or get you banned, and it may break the server's rules. **The mod does not try to get around any anti-cheat or movement check.** Check each server's rules before you enable it there, and use it in multiplayer at your own risk.

Some features are worth knowing about in particular:

- **Fake Elytra** and **Ground Glide** glide on your client only; the server does not know you are gliding. To the server you are falling, walking, or flying, so vanilla's movement checks treat you like a player without an elytra, and a dedicated server that does not allow flight kicks a player who hovers or climbs for more than about four seconds without gliding.
- **Fully Controlled Flying**, **Partially Controlled Flying**, **Elytra Boost**, and **Autopilot** move you in ways the server does not simulate. With `elytra_movement_check` on (the default), a vanilla server limits how fast a gliding player may move between two updates; anti-cheat plugins are usually much stricter.
- In singleplayer, including worlds you open to LAN, the game does not check your own movement.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Download the jar from this repository's [Releases](https://github.com/urntt/elytra/releases) page. Each release supports a single Minecraft version, shown after the `+` in its version number. For example, `1.0.0+26.3` is for Minecraft 26.3.
3. Put the jar into your `.minecraft/mods` folder.

[Mod Menu](https://modrinth.com/mod/modmenu) is optional. When installed, it opens the mod's configuration screen from its mod list.

[OneConfig](https://modrinth.com/mod/oneconfig) is optional. When installed, it can manage the mod's settings; see [Configuration modes](#configuration-modes).

## Features

| Feature | Default | What it does |
| --- | --- | --- |
| Fake Elytra | Off | Glide without wearing an elytra: press jump in the air as you would with one. |
| No Gliding | Off | Never start gliding, even with an elytra on. |
| Ground Glide | Off | Keep gliding when you touch the ground instead of landing. The glide ends once it comes to rest. |
| Instant Landing | Off | Stand up as soon as a glide touches the ground. Vanilla waits for the server to report the landing, so on a server you keep lying and sliding along the ground for a round trip, longer the higher your ping. If you start gliding again before the server has caught up, you glide on at once. |
| Instant Fly | Off | Pressing jump on the ground jumps and starts gliding right away, without a second press in the air. |
| Stop Flying in Water | Off | Stop gliding when you enter water. |
| Keep Pose While Gliding | Off | While gliding, keep the view height, hitbox, and animation you have when standing, instead of lying down. Where standing does not fit, you crouch or crawl as usual. Only your client changes: the server and other players still see you gliding. |
| Fully Controlled Flying | Off | Fly only as the keys say: movement keys move you horizontally, jump and sneak move you up and down, and with no key held you hover in place. The horizontal and vertical speeds are adjustable. |
| Partially Controlled Flying | Off | Keep vanilla gliding, but forward speeds you up along your facing, back slows you down, jump pushes you up, and sneak pushes you down. The amounts, the natural descent, the natural acceleration, and a maximum speed are adjustable. |
| No Crash | Off | Looks ahead along your velocity and slows you down before you fly into a wall or into a chunk that has not loaded yet, stopping just in front of it. Floors do not count, so you can still land. |
| Autopilot | Off | Flies on forever by diving and climbing in turns, which gains height over time. It only changes your pitch; you still steer left and right. Starting slowly, it first dives up to about 55 blocks to gain speed. |
| Elytra Replace | Off | Swaps in a spare elytra from your inventory when the worn one has the minimum durability (1 by default) or less left. An elytra with 1 durability left can no longer glide, so with the default your glide ends just before the swap; set the minimum to 2 or more to swap without interrupting the glide. |
| Chest Swap | Off | When you try to glide in a chestplate with an elytra in your inventory, puts the elytra on and starts the glide. Puts the chestplate back on when that glide ends. Both steps can be turned off. Also enables the swap key. |
| Elytra Boost | Off | While gliding, the boost key pushes you like a firework rocket, without using one. The boost lasts 20 ticks (1 second) by default. |
| Instant Stop | Off | The stop key ends your glide at once. |

Fake Elytra and No Gliding contradict each other, and so do Ground Glide and Instant Landing, and Fully Controlled Flying, Partially Controlled Flying, and Autopilot: turning one on turns the others in its group off.

All features are off by default.

### Main switch

The main switch, named **elytra** on the configuration screen, decides whether the features you turned on are active. Turning it off pauses all of them without changing which ones are turned on. In custom mode, like [nojumpdelay](https://github.com/urntt/nojumpdelay)'s single switch, it has a default for singleplayer worlds and one for servers, and it can return to the default whenever you join a world or the first time after restarting the game. It is on by default in custom mode, so turning a feature on is enough to use it. In OneConfig mode it is the toggle on the mod's OneConfig card, which is off by default.

### How the features work with the server

- Glides start and stop with the same command the game sends when you press jump in the air. Instant Stop and Stop Flying in Water send it again while you glide, which the server answers by ending the glide.
- Fake Elytra's glide exists only on your client. The server counts its descent as a fall, so landing from a fake glide can hurt.
- When Ground Glide lifts you back into the air with an elytra on, the mod asks the server to glide again, so the server no longer counts the flight as falling.
- Instant Landing changes only what your client shows: the server still ends the glide when it sees you on the ground, and the mod sends nothing for it. A glide you start before the server's end arrives is requested once it has arrived, because the same command sent earlier would only end the old glide. If the server missed the landing, which can happen when you leave the ground again right away, its glide simply goes on.
- Elytra Boost's rocket exists only on your client and is removed after the boost.
- Chest Swap and Elytra Replace move items with the same clicks you would make in your inventory, and only while no other container is open and nothing is on your cursor.

## Usage

The mod adds these key bindings in **Options → Controls → Key Binds**, all unbound by default:

- **Toggle elytra** turns the main switch on or off and shows the new state on the action bar.
- **Toggle &lt;feature&gt;** for each feature turns it on or off and shows the new state on the action bar. If the main switch is off, the message says so.
- On a server that the multiplayer settings rule out, all toggle keys only show that the mod is disabled there.
- **Elytra Boost**, **Instant Stop**, and **Swap Elytra and Chestplate** perform those actions while their features are on.
- **Open elytra Settings** opens the configuration screen. With Mod Menu installed, you can also open it from the mod list, and with OneConfig installed, from the **Original menu** link on the mod's OneConfig page.

The toggle keys change the settings of the current configuration mode: the mod's own settings in custom mode, and OneConfig's in OneConfig mode. In disabled mode they and the action keys change nothing and only show that elytra is disabled in its settings.

### Configuration modes

The first button on the configuration screen chooses where the settings come from:

| Mode | Meaning |
| --- | --- |
| Disabled | Every feature is off, whatever the settings say. |
| Custom | The settings on the mod's own configuration screen apply. |
| OneConfig | The settings in OneConfig apply: the toggle on the mod's card, which is off by default, is the main switch, and the features, their numbers, and the Chest Swap options have the same defaults as in custom mode. Turning a feature on there turns off the features it contradicts, as everywhere else. OneConfig has no defaults, reset rules, or multiplayer settings: once you turn the main switch on there, the features you turned on apply in singleplayer and on every server you join. To use different settings on some servers, use OneConfig profiles. The mod's own screen then shows the values OneConfig applies without letting you change them, and its **Open in OneConfig** button opens the mod's OneConfig page. This mode is only offered when OneConfig is installed. |

Until you choose a mode, OneConfig mode applies when OneConfig is installed, and custom mode otherwise. Settings saved by earlier versions are kept and apply in custom mode. Your choice is saved, and if you choose OneConfig mode and later remove OneConfig, the custom settings apply until you install it again or choose another mode.

### Settings

The mod's own settings are saved to `config/elytra.json` as soon as you change them. In OneConfig mode, OneConfig saves its settings itself. On the mod's screen, the settings can only be changed in custom mode; in the other modes they show the values that apply. Speeds are in blocks per tick; the game runs 20 ticks per second.

| Setting | Default | Meaning |
| --- | --- | --- |
| elytra | On (custom), Off (OneConfig) | The main switch, the same one the Toggle elytra key switches. |
| Each feature | Off | Whether the feature is turned on, the same setting its toggle key switches. |
| Fully Controlled Flying: Horizontal Speed | 1.00 | Speed while a movement key is held. |
| Fully Controlled Flying: Vertical Speed | 0.50 | Speed while jump or sneak is held. |
| Partially Controlled Flying: Acceleration | 0.05 | Speed added each tick along your facing while forward is held, and taken away while back is held. |
| Partially Controlled Flying: Ascend Rate | 0.08 | Upward speed added each tick while jump is held. |
| Partially Controlled Flying: Descend Rate | 0.04 | Downward speed added each tick while sneak is held. |
| Partially Controlled Flying: Natural Descent | 100% | How strongly gravity pulls the glide down. |
| Partially Controlled Flying: Natural Acceleration | 100% | How quickly the glide turns height into forward speed. |
| Partially Controlled Flying: Max Speed | 3.00 | The glide never goes faster than this. |
| Elytra Boost: Duration | 20 ticks | How long each boost pushes. |
| Elytra Replace: Min Durability | 1 | Swap when the worn elytra has this much durability left or less. |
| Chest Swap: Swap on Jump | On | Put on an elytra when you try to glide without one. |
| Chest Swap: Swap Back | On | Put the chestplate back on when a glide that Chest Swap started ends. |
| Singleplayer Default | On | The state a reset restores to the main switch in singleplayer worlds, including worlds you open to LAN. |
| Server Default | On | The state a reset restores to the main switch on servers that the multiplayer mode allows. |
| Reset on World Exit | Off | Every world starts with the main switch in its default state instead of keeping the last state. |
| Reset on Game Exit | Off | After restarting the game, the first world where the mod is allowed starts with the main switch in its default state. |
| Multiplayer Mode | Disabled | **Disabled**: never active on servers. **Whitelist**: active only on servers in the server list. **Blacklist**: active on all servers except those in the server list. |
| Server List | Empty | The addresses the whitelist and blacklist modes use. |

The last six settings, from Singleplayer Default to Server List, only exist in custom mode.

The multiplayer mode is a hard limit: on a server it rules out, every feature stays off, whatever the main switch and the feature's own setting say. Joining another player's LAN world or a Realm counts as multiplayer.

Server list entries are compared with the address you connect to, ignoring upper and lower case. An entry without a port, such as `mc.example.com`, matches the server on any port, while an entry with a port, such as `mc.example.com:25566`, matches only that port. The server list screen marks invalid addresses in red and does not save until they are fixed or removed.

## Development

Building requires the JDK version set by `java_version` in `gradle.properties`.

Build the mod:

```bash
./gradlew build
```

The jar is written to `build/libs/`.

Run the client game tests, which start Minecraft and measure every feature against vanilla in singleplayer worlds and on a local dedicated server, also over a connection with simulated latency, along with the key bindings, the main switch and its reset rules, the configuration modes and settings screens, the multiplayer modes, and the saved configuration:

```bash
./gradlew runClientGameTest
```

The game tests need a display. On a headless Linux machine, run them under Xvfb. Xvfb offers no sRGB-capable OpenGL visuals, so install Mesa's Vulkan driver (`mesa-vulkan-drivers` on Ubuntu). It renders on the CPU, and Minecraft only uses such a device when the system property `renderpearl.vulkan.allowcpudevice` is set, which `build.gradle` does for the game test run only:

```bash
xvfb-run -a -s "-screen 0 1920x1080x24" ./gradlew runClientGameTest
```

Run them again with OneConfig and its dependencies (Fabric Language Kotlin and PolyCompose) loaded in the development client, which also checks OneConfig mode. Their Modrinth version ids are set next to `oneconfig_version` in `gradle.properties`. With OneConfig loaded, a failing test leaves the game open, so run them with a timeout:

```bash
timeout 15m xvfb-run -a -s "-screen 0 1920x1080x24" ./gradlew runClientGameTest -PoneConfigRuntime=true
```

Screenshots taken by the tests are saved to `build/run/clientGameTest/screenshots/`.

The multiplayer tests start a local dedicated server, so the test setup in `build.gradle` accepts the [Minecraft EULA](https://aka.ms/MinecraftEULA) for that test server.

## License

[MIT](LICENSE)

## 中文

[English](#english) | 中文

一个让你更好地控制鞘翅飞行的客户端模组。每个功能都可以单独开启或关闭，既可以在配置界面中操作，也可以使用各自的快捷键；另有一个总开关，可以一次性开启或关闭所有功能。该模组只对自己有效。

## 多人游戏警告

**该模组在多人游戏下默认禁用。**

在自定义模式下，它会在所有服务器上保持关闭，但是可以在配置界面中通过多人模式针对相关服务器手动开启。在 OneConfig 模式下，总开关默认关闭，但是可以在 OneConfig 的界面中手动开启，之后已开启的功能会在每个服务器上生效。

该模组会影响玩家的移动。服务器会检查玩家的移动方式：游戏规则 `player_movement_check` 和 `elytra_movement_check` 控制原版的检查，许多服务器还运行反作弊插件。在服务器上使用该模组可能导致你的移动被拉回、踢出或封禁，也可能违反服务器规则。**此模组不会尝试绕过任何反作弊系统或移动检查**。请在服务器上启用前查看该服务器的规则，并自行承担在多人游戏中使用的风险。

其中一些功能需要特别注意：

- **伪鞘翅**和**贴地滑翔**只在你的客户端上滑翔，服务器并不知道你在滑翔。在服务器看来，你是在下落、行走或飞行，因此原版的移动检查会把你当作没有鞘翅的玩家对待；不允许飞行的专用服务器会把不在滑翔状态下悬停或上升超过大约四秒的玩家踢出。
- **完全控制飞行**、**部分控制飞行**、**鞘翅推进**和**自动驾驶**会以服务器不模拟的方式移动你。开启 `elytra_movement_check` 时（默认开启），原版服务器会限制滑翔中的玩家在两次更新之间能移动多快；反作弊插件通常要严格得多。
- 在单人游戏中（包括开放至局域网的世界），游戏不会检查你自己的移动。

## 安装

1. 安装 [Fabric Loader](https://fabricmc.net/use/) 和 [Fabric API](https://modrinth.com/mod/fabric-api)。
2. 从仓库的[发布页](https://github.com/urntt/elytra/releases)下载模组。每个模组版本都支持一个特定的 Minecraft 版本（模组版本号中加号后面那部分就对应这个版本的模组支持的 Minecraft 版本，比如模组版本 `1.0.0+26.3` 对应 Minecraft 26.3）。
3. 将下载的模组 jar 放进 `.minecraft/mods` 文件夹。

可选安装 [Mod Menu](https://modrinth.com/mod/modmenu)。安装后，该模组的配置界面可以从它的模组列表中打开。

可选安装 [OneConfig](https://modrinth.com/mod/oneconfig)。安装后，可以通过它管理该模组的设置，详见下方[配置模式](#配置模式)。

## 功能

| 功能 | 默认值 | 作用 |
| --- | --- | --- |
| 伪鞘翅 | 关闭 | 不穿鞘翅也能滑翔：像穿着鞘翅一样在空中按跳跃键。 |
| 禁止滑翔 | 关闭 | 即使穿着鞘翅也永远不会开始滑翔。 |
| 贴地滑翔 | 关闭 | 接触地面时继续滑翔而不是着陆。滑行停下后滑翔才结束。 |
| 立即着陆 | 关闭 | 滑翔一接触地面就立即站起来。原版会等待服务器确认着陆，所以在服务器上，你会在一次往返的时间里继续躺着贴地滑行，延迟越高时间越长。如果在服务器跟上之前再次开始滑翔，你会立即继续滑翔。 |
| 一键起飞 | 关闭 | 在地面按下跳跃键时，起跳后立即开始滑翔，不必在空中再按一次。 |
| 入水停飞 | 关闭 | 进入水中时停止滑翔。 |
| 滑翔时保持站姿 | 关闭 | 滑翔时保持站立时的视角高度、碰撞箱和动作，而不是躺下。站立放不下时会像平时一样蹲下或趴下。只影响你的客户端：服务器和其他玩家看到的仍然是滑翔姿态。 |
| 完全控制飞行 | 关闭 | 完全按按键飞行：移动键控制水平移动，跳跃键和潜行键控制上下移动，什么都不按时原地悬停。水平速度和垂直速度都可以调节。 |
| 部分控制飞行 | 关闭 | 保留原版滑翔，但前进键沿朝向加速、后退键减速、跳跃键向上推、潜行键向下推。各项加速度、自然下降、自然加速和最大速度都可以调节。 |
| 防撞 | 关闭 | 沿着你的速度方向向前探测，在撞上墙壁或飞进尚未加载的区块之前减速，并停在它前面。地面不算在内，所以你仍然可以着陆。 |
| 自动驾驶 | 关闭 | 交替俯冲和爬升，实现无限飞行，并会随时间逐渐升高。它只调整上下视角，左右方向仍由你控制。从低速开始时，它会先俯冲最多约 55 格来获得速度。 |
| 鞘翅替换 | 关闭 | 穿着的鞘翅剩余耐久不高于最低耐久（默认为 1）时，换上背包里的备用鞘翅。剩余 1 点耐久的鞘翅已经无法滑翔，所以使用默认值时，滑翔会在更换之前结束；把最低耐久设为 2 或更高，就可以在不中断滑翔的情况下更换。 |
| 胸甲切换 | 关闭 | 当你穿着胸甲尝试滑翔、且背包里有鞘翅时，换上鞘翅并开始滑翔。这次滑翔结束后换回胸甲。这两步都可以单独关闭。同时会启用切换快捷键。 |
| 鞘翅推进 | 关闭 | 滑翔时，推进快捷键会像烟花火箭一样推动你，但不消耗烟花。每次推进默认持续 20 刻（1 秒）。 |
| 立即停飞 | 关闭 | 停飞快捷键会立即结束滑翔。 |

伪鞘翅和禁止滑翔互相冲突，贴地滑翔和立即着陆互相冲突，完全控制飞行、部分控制飞行和自动驾驶也互相冲突：开启其中一个会关闭同组的其他功能。

所有功能默认关闭。

### 总开关

总开关在配置界面中名为 **elytra**，决定已开启的功能是否生效。关闭总开关会暂停所有功能，但不会改变哪些功能处于开启状态。在自定义模式下，总开关和 [nojumpdelay](https://github.com/urntt/nojumpdelay) 的唯一开关一样，单人世界和服务器各有一个默认值，并且可以在每次进入世界时，或重启游戏后第一次进入世界时恢复默认。在自定义模式下它默认开启，所以只需开启某个功能即可使用。在 OneConfig 模式下，总开关就是该模组 OneConfig 卡片上的开关，默认关闭。

### 功能如何与服务器配合

- 滑翔的开始和停止使用的是在空中按跳跃键时游戏发送的同一个指令。立即停飞和入水停飞会在滑翔时再次发送这个指令，服务器收到后会结束滑翔。
- 伪鞘翅的滑翔只存在于你的客户端。服务器会把这段下降算作摔落，所以伪鞘翅滑翔后落地可能受到伤害。
- 穿着鞘翅时，如果贴地滑翔让你重新回到空中，模组会请求服务器再次开始滑翔，这样服务器就不会再把这段飞行算作下落。
- 立即着陆只改变你的客户端所显示的内容：服务器仍会在看到你落地时结束滑翔，模组不会为此发送任何内容。如果你在服务器结束滑翔的消息到达之前开始新的滑翔，模组会等这条消息到达后再请求滑翔，因为提前发送同样的指令只会结束旧的滑翔。如果服务器没有察觉到这次着陆（你立刻再次离开地面时可能发生），服务器上的滑翔会直接继续。
- 鞘翅推进的火箭只存在于你的客户端，推进结束后会被移除。
- 胸甲切换和鞘翅替换会用你在物品栏中手动操作时相同的点击来移动物品，并且只在没有打开其他容器、光标上也没有物品时进行。

## 使用

该模组在**选项 → 按键控制 → 按键绑定**中添加了以下可绑定项，默认均未绑定：

- **切换 elytra** 会开启或关闭总开关，并在动作栏中提示新的状态。
- 每个功能对应的**切换&lt;功能&gt;** 会开启或关闭该功能，并在动作栏中提示新的状态。如果总开关处于关闭状态，提示中会说明这一点。
- 在被多人游戏设置排除的服务器中，所有切换快捷键都只会提示该模组在此已禁用。
- **鞘翅推进**、**立即停飞**和**切换鞘翅与胸甲**会在对应功能开启时执行相应操作。
- **打开 elytra 设置**会打开配置界面。若安装了 Mod Menu，可以从模组列表打开配置界面；若安装了 OneConfig，可以从该模组的 OneConfig 界面上的 **Original menu** 链接打开配置界面。

切换快捷键会根据当前配置模式修改对应设置：在自定义模式下会修改模组自己的设置，在 OneConfig 模式下则会修改 OneConfig 中的设置。在禁用模式下，切换快捷键和操作快捷键都不会修改任何设置，只会提示 elytra 已在配置中禁用。

### 配置模式

配置界面的第一个按钮用于选择模组设置的来源。

| 模式 | 说明 |
| --- | --- |
| 禁用 | 无论设置如何，所有功能都不生效。 |
| 自定义 | 使用模组自身配置界面中的设置。 |
| OneConfig | 使用 OneConfig 中的设置：模组卡片上的开关就是总开关，默认关闭；各项功能、它们的数值和胸甲切换的选项的默认值与自定义模式相同。和其他地方一样，在 OneConfig 中开启某个功能会关闭与它冲突的功能。只有安装了 OneConfig 后才能选择此模式。该模式下，模组自身的配置界面会显示 OneConfig 当前生效的值，但不能在这里修改。OneConfig 不提供默认值、恢复默认规则或多人游戏设置：在 OneConfig 中开启总开关后，已开启的功能会在单人游戏和加入的所有服务器上生效。如需按服务器区分，请使用 OneConfig profile。**在 OneConfig 中打开**按钮会打开该模组的 OneConfig 页面。 |

在手动选择配置模式之前，如果已经安装了 OneConfig，默认会使用 OneConfig 模式。如果没有安装 OneConfig，则默认使用自定义模式。旧版本保存的设置会被保留，并在自定义模式下使用。选择的配置模式会被保存。如果选择了 OneConfig 模式，但随后卸载了 OneConfig，那么模组会暂时使用自定义设置，直到重新安装 OneConfig 或选择其他模式。

### 设置

模组自身的设置保存在 `config/elytra.json`。每次修改设置时，配置文件都会立即保存。在 OneConfig 模式下，设置由 OneConfig 自行保存。在模组的配置界面中，只能在自定义模式下修改设置；在其他模式下，界面会显示当前生效的值。速度的单位为格/刻，游戏每秒运行 20 刻。

| 设置 | 默认值 | 说明 |
| --- | --- | --- |
| elytra | 开启（自定义模式），关闭（OneConfig 模式） | 总开关，和“切换 elytra”快捷键控制的是同一个设置。 |
| 每个功能 | 关闭 | 该功能是否开启，和它的切换快捷键控制的是同一个设置。 |
| 完全控制飞行：水平速度 | 1.00 | 按住移动键时的速度。 |
| 完全控制飞行：垂直速度 | 0.50 | 按住跳跃键或潜行键时的速度。 |
| 部分控制飞行：水平加速度 | 0.05 | 按住前进键时每刻沿朝向增加的速度，按住后退键时每刻减去的速度。 |
| 部分控制飞行：上升加速度 | 0.08 | 按住跳跃键时每刻增加的向上速度。 |
| 部分控制飞行：下降加速度 | 0.04 | 按住潜行键时每刻增加的向下速度。 |
| 部分控制飞行：自然下降 | 100% | 重力把滑翔向下拉的强度。 |
| 部分控制飞行：自然加速 | 100% | 滑翔把高度转换为前进速度的快慢。 |
| 部分控制飞行：最大速度 | 3.00 | 滑翔速度不会超过这个值。 |
| 鞘翅推进：推进时长 | 20 刻 | 每次推进持续的时间。 |
| 鞘翅替换：最低耐久 | 1 | 穿着的鞘翅剩余耐久不高于这个值时更换。 |
| 胸甲切换：跳跃时换上鞘翅 | 开启 | 没穿鞘翅时尝试滑翔，会换上鞘翅。 |
| 胸甲切换：结束后换回 | 开启 | 由胸甲切换开始的滑翔结束后，换回胸甲。 |
| 单人默认启用 | 开启 | 需要恢复默认时，单人世界里总开关恢复成的状态，包括开放至局域网的世界。 |
| 服务器默认启用 | 开启 | 需要恢复默认时，在多人模式允许的服务器上总开关恢复成的状态。 |
| 退出世界时恢复 | 关闭 | 每个世界开始时总开关都恢复为默认状态，而不是沿用上次的状态。 |
| 退出游戏时恢复 | 关闭 | 重启游戏后，第一个允许生效的世界开始时总开关恢复为默认状态。 |
| 多人模式 | 全部禁用 | **全部禁用**：在所有多人服务器上都不允许生效。**白名单**：只在服务器列表中的服务器上允许生效。**黑名单**：在服务器列表以外的服务器上允许生效。 |
| 服务器列表 | 空 | 白名单和黑名单模式使用的服务器地址。 |

最后六项设置（从单人默认启用到服务器列表）只存在于自定义模式中。

多人模式限制是一个强限制。如果当前服务器被多人模式排除，那么无论总开关和功能自身的设置如何，所有功能都不会生效。加入其他玩家开放的局域网世界或 Realm 也视为多人游戏。

服务器列表中的条目会与实际连接的服务器地址进行比较，不区分大小写。不带端口的条目（例如 `mc.example.com`）会匹配该服务器的所有端口，而带端口的条目（例如 `mc.example.com:25566`）只会匹配指定端口。服务器列表界面会以红色标记无效地址，在修正或删除这些地址之前无法保存。

## 开发

构建模组需要使用 `gradle.properties` 中 `java_version` 指定的 JDK 版本。

构建模组：

```bash
./gradlew build
```

生成的 jar 文件位于 `build/libs/`。

运行会启动 Minecraft 的客户端游戏测试，在单人世界和本地专用服务器上（也包括模拟延迟的连接）将每个功能与原版进行对比测量，并检查快捷键绑定、总开关及其恢复默认规则、配置模式和设置界面、多人模式以及配置文件的保存情况：

```bash
./gradlew runClientGameTest
```

游戏测试需要图形显示环境。在无图形界面的 Linux 机器上，需要通过 Xvfb 运行测试。由于 Xvfb 不提供支持 sRGB 的 OpenGL 图形配置，因此需要安装 Mesa 的 Vulkan 驱动（Ubuntu 上的软件包为 `mesa-vulkan-drivers`）。它使用 CPU 进行渲染，而 Minecraft 只有在设置了系统属性 `renderpearl.vulkan.allowcpudevice` 时才会使用这类设备，`build.gradle` 只会在运行游戏测试时设置该属性：

```bash
xvfb-run -a -s "-screen 0 1920x1080x24" ./gradlew runClientGameTest
```

在开发客户端中同时加载 OneConfig 及其依赖（Fabric Language Kotlin 和 PolyCompose），再次运行测试，以检查 OneConfig 模式。这些依赖的 Modrinth 版本 ID 在 `gradle.properties` 中与 `oneconfig_version` 一起配置。加载 OneConfig 时，测试失败后游戏会保持打开，因此请设置超时时间运行测试：

```bash
timeout 15m xvfb-run -a -s "-screen 0 1920x1080x24" ./gradlew runClientGameTest -PoneConfigRuntime=true
```

测试生成的截图保存在 `build/run/clientGameTest/screenshots/`。

多人游戏测试会启动本地专用服务器，因此 `build.gradle` 中的测试配置会为该测试服务器接受 [Minecraft EULA](https://aka.ms/MinecraftEULA)。

## 许可证

[MIT](LICENSE)
