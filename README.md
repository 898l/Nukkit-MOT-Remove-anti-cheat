# Nukkit-MOT 无政府版（修改版）

> 这是 [MemoriesOfTime/Nukkit-MOT](https://github.com/MemoriesOfTime/Nukkit-MOT) 的修改版，
> 不是原版，也不是官方发布。原项目是 Nukkit 的 fork，支持基岩版多版本（1.1–1.26.70）
> 与网易客户端，许可证为 LGPL-3.0，本仓库沿用同一许可证。
> 下面写清改了什么，其余功能、文档、插件生态请看原仓库和下方原版 README。

## 改了什么：去掉全部反作弊（无政府服）

配置层能关的已在示例配置里关好，代码里写死的也已改掉：

- 移动检查写死关闭（插件也开不回来）；单包移动距离/速度上限去掉，
  只留一个世界尺度的有限上限防坐标溢出。
- 移动碰撞门（穿墙拉回/反穿墙）去掉；客户端发 NO_CLIP 不再踢、直接接受。
- 飞行评估/纠正/踢出去掉，飞行能力请求不再拒绝。
- 方块/实体交互的距离、朝向、视线检查去掉（隔空攻击、隔墙交互都不拦）；
  方块点击/破坏的距离门去掉。
- 自攻不再踢；无权限改游戏模式不再踢（只是不生效，权限本身还在）。
- 反矿透写死关闭；强制安全附魔、交互限速、移动碰撞检测默认关；
  网易客户端支持默认开。
- 默认值改无政府向：允许飞行、出生点保护 0、客户端权威移动、
  服务端方块破坏/背包验证默认关。
- Lite 启动器对本地 lib 的完整性复查默认关
  （`nukkit.libs.verify` 默认 false）；新下载依赖的哈希校验保留，
  防下到损坏文件起不来。完整版 jar 不走启动器。
- 顺带修了远距离/未加载区块下射箭、弩、三叉戟与实体生成可能空指针的问题。
- 合成/背包校验去掉：合成材料不一致不再抛异常，产物 NBT、配方匹配、
  物品平衡、手持装备比对（Toolbox 改 NBT 后手持消失/附魔变回）均不再拦截。
- 新增开挂白名单系统（见下节），可按人逐项开关上述权限。
- 对应上游测试已按无政府预期更新，验证被删反作弊的三个测试类已停用并注明原因。

## 还保留的（防崩服/管理，不是反作弊）

- NaN/Infinity 坐标包拒绝、数据包洪泛限流、看门狗、自动保存、区块发送限额。
- OP/命令方块等管理权限、封禁/白名单逻辑（示例配置里白名单关）。
  背包/合成校验默认不拦（见开挂白名单：开启时对无 nbt 权限者恢复）。
- 原版机制没动：摔落伤害、饥饿、耐久、攻击冷却等照常。

## 开挂白名单（可选）

服务端带一套开挂权限系统，名单单独存在服务端根目录的 `cheat-whitelist.yml`，重启不丢。

- 权限可独立开关：`fly` 飞行 / `noclip` 穿墙 / `speed` 加速瞬移 /
  `reach` 远程交互攻击 / `nbt` NBT 与合成/背包刷物品 / `all` 全部。
- 白名单**关闭**时（`/cheat disable`）：所有人可开挂，纯无政府。
- 白名单**开启**时（`/cheat enable`）：不在名单的人恢复正常反作弊校验，
  名单内按授予的权限逐项放行；OP 默认全开。
- 任何人输入 `/cheat` 打开 GUI 查询自己的权限；OP 可在 GUI 里选在线玩家逐项开关，
  或用指令：`/cheat grant <玩家> <权限>`、`/cheat revoke <玩家> <权限>`、
  `/cheat list`、`/cheat reload`、`/cheat enable` / `/cheat disable`（总开关）。

注意：`xbox-auth=off` 时白名单和 OP 都按游戏名认人，别人冒用名字即可获得对应权限。
开白名单模式前请先想清楚这一点，介意就改 `xbox-auth=on` 或装登录插件。

## 怎么用

1. 装 Java 21 或更高版本。
2. 从 [Releases](https://github.com/898l/Nukkit-MOT-Remove-anti-cheat/releases) 下载完整版 jar
   （或自己编译：`mvn package -DskipTests`）。
3. 把下面两份配置分别存为 `server.properties`、`nukkit-mot.yml`，与 jar 放同一文件夹。
4. 防火墙/安全组放行 **19132 UDP 和 TCP**（新版客户端走 NetherNet，需要 TCP）。
5. 启动：`java -Xms2G -Xmx4G -jar Nukkit-MOT-SNAPSHOT.jar`（内存按机器调），
   停服用控制台 `stop`，不要直接杀进程。

注意：配置里 `xbox-auth=off` 是为了老版本/网易/离线客户端都能进，
代价是任何人可用任意名字进服（包括冒充服主）。不要给任何人 OP，包括你自己的游戏账号，
管理只用控制台；已开同名保号，在线时别人顶不掉你，但你下线后别人仍可用你的名字进。
介意的话改回 `xbox-auth=on`（离线/部分老客户端进不来），或装登录插件。

首次启动会联网下载原版调色板数据，服务器要能连外网。定期备份整个服务端文件夹
（至少 `worlds/` 和 `players/`），无政府服被炸是玩法，存档损坏不是。

### server.properties

```properties
# Nukkit-MOT 无政府服配置
# 基岩版全版本 / 无白名单 / 配置层反作弊全部关闭
# 使用前先看同目录 README.md，尤其是 xbox-auth 一项

motd=Anarchy Server
sub-motd=No Rules - All Bedrock Versions
server-port=19132
server-ip=0.0.0.0
# NetherNet 媒体与 RakNet 共用 19132/UDP；信令走 19132/TCP，两个都要放行
server-udp-ports=19132
view-distance=8
max-players=50
language=chs
force-language=off
shutdown-message=Server closed

# 生存、困难、PVP 开；不强制玩家每次进服重置模式
gamemode=0
force-gamemode=off
difficulty=3
hardcore=off
pvp=on

level-name=world
level-seed=
level-type=default
generator-settings=

# 无政府核心项：出生点不保护、无白名单
spawn-protection=0
white-list=off

# 关 Xbox 验证：老版本 / 网易 / 离线客户端都能进
# 代价：任何人可用任意名字进服，所以千万不要给任何人 OP（见 README）
xbox-auth=off
# 同名重复登录时保住已在线的玩家，防止被同名顶号抢装备
keep-existing-session-on-duplicate-login=on

encryption=on
force-resources=off
force-resources-allow-client-packs=on
spawn-animals=on
spawn-mobs=on

# 反作弊关闭项
allow-flight=on
server-authoritative-movement=client-auth
server-authoritative-block-breaking=off
server-authoritative-inventory=off

auto-save=on
enable-rcon=off
rcon.port=25575
enable-query=on
```

### nukkit-mot.yml

```yaml
# Nukkit-MOT 无政府服高级配置
# 全版本兼容 + 网易客户端 + 配置层反作弊全部关闭
# 保留的只有防崩服项（看门狗、数据包限流、视距/模拟距离），原因见 README.md

performance-settings:
  async-workers: auto
  virtual-threads: true
  auto-tick-rate: true
  auto-tick-rate-limit: 20
  base-tick-rate: 1
  always-tick-players: false
  thread-watchdog: true
  thread-watchdog-tick: 60000
  ticks-per-autosave: 6000
  leveldb-cache-mb: 128
  enable-spark: false

network-settings:
  nethernet:
    # 必须开：1.26.60+ 客户端已移除 RakNet，只能走 NetherNet
    enabled: true
    ice-servers: []
    identity-file: keys/nethernet-identity.pem
    identity-domain: ''
  # 防崩服，不是反作弊：单 IP 数据包洪泛限流。关掉一个人就能刷包把全服打死
  rak-packet-limit: 2000
  timeout-milliseconds: 25000
  query-plugins: false
  enable-proxy-protocol: false

chunk-settings:
  sending-per-tick: 6
  ticking-per-tick: 40
  ticking-radius: 3
  generation-queue-size: 12
  generation-population-queue-size: 12
  light-updates: true
  clear-chunk-tick-list: true
  spawn-threshold: 56
  cache-chunks: false
  async-chunks: true
  client-cache: false
  sub-chunk-requests: true

entity-settings:
  spawn-eggs: true
  mob-ai: true
  auto-spawn-task: true
  despawn-task: true
  ticks-per-spawns: 200
  activation-blocks: 80

world-settings:
  nether: true
  end: true
  vanilla-portals: true
  portal-ticks: 80
  # 反矿透：空列表 = 所有世界都不开
  anti-xray-worlds: []
  do-not-tick-worlds: []
  entity-spawning-disabled-worlds: []
  load-all-worlds: true
  auto-save-disabled-worlds: []
  worlds: {}

player-settings:
  # 反作弊关闭：移动碰撞检测关（可穿墙/NoClip 不被拉回）
  movement-collision-check: false
  save-player-data: true
  save-player-data-by-uuid: true
  persona-skins: true
  do-not-limit-skin-geometry: true
  # 反作弊关闭：不限制右键交互数据包频率
  do-not-limit-interactions: true
  space-name-mode: ignore
  # xbox-auth 关闭时防冒名夺权：游戏内不能 stop / op，只能用控制台
  stop-in-game: false
  op-in-game: false

debug-settings:
  debug-level: 1
  deprecated-verbose: true
  automatic-bug-report: false
  update-notifications: true
  bstats-metrics: false

game-feature-settings:
  achievements: true
  announce-player-achievements: true
  bed-spawnpoints: true
  # 爆炸破坏方块：TNT / 苦力怕 / 末影水晶都能炸，关了就不叫无政府
  explosion-break-blocks: true
  piston-push-limit: 12
  drop-spawners: true
  anvils-enabled: true
  # 全版本：最低协议 0 = 不限制，最高 -1 = 不限制
  multiversion-min-protocol: 0
  multiversion-max-protocol: -1
  # 反作弊关闭：不强制安全附魔，超限附魔（32k 等）不被削
  forced-safety-enchant: false
  temp-ip-ban-failed-xbox-auth: false
  strong-ip-bans: false
  check-op-movement: false
  vanilla-armor-reduction: true
  vanilla-knockback-resistance: true

netease-settings:
  # 网易客户端可进，同时不排斥微软版
  client-support: true
  only-allow-netease-client: false

custom-block-settings:
  auto-download-vanilla-palette: true
  use-hashed-block-network-ids: true
```

---

<p align="center"><a href="https://www.nukkit-mot.com/"><img src="/.github/images/banner.png" alt="Nukkit-MOT"/></a></p>
<h3 align="center">Nukkit-MOT</h3>
<p align="center">
  <a href="https://www.gnu.org/licenses/lgpl-3.0.html"><img alt="License: LGPL v3" src="https://img.shields.io/github/license/MemoriesOfTime/Nukkit-MOT"></a>
    <a href="https://central.sonatype.com/artifact/com.nukkit-mot/nukkit-mot"><img alt="Maven Central" src="https://img.shields.io/maven-central/v/com.nukkit-mot/nukkit-mot?label=maven-central"></a>
    <a href="https://motci.cn/job/Nukkit-MOT/job/master/"><img alt="Jenkins Build" src="https://img.shields.io/jenkins/build?jobUrl=https%3A%2F%2Fmotci.cn%2Fjob%2FNukkit-MOT%2Fjob%2Fmaster%2F&label=jenkins&logo=jenkins"></a>
    <a href="https://discord.gg/pJjQDQC"><img alt="Discord" src="https://img.shields.io/discord/710480168598372354?label=Discord&logo=discord"></a>
<p align="center">
  <a href="/README.md"><img alt="English" src="https://img.shields.io/badge/English-d9d9d9"></a>
  <a href="/docs/README_zh.md"><img alt="中文" src="https://img.shields.io/badge/中文-d9d9d9"></a>
</p>

------

## Introduction
Nukkit-MOT is a fork of [Nukkit](https://github.com/CloudburstMC/Nukkit) that provides multi-version support, compatibility with NetEase clients, and a well-established plugin ecosystem.

### Nukkit-MOT Features
1. Support for versions 1.1 – 1.26.70 (you can set the minimum protocol in the config)
2. Support for almost all vanilla blocks
3. Support for most entities with AI
4. Support for the Nether and The End
5. Generation of dungeons, caves and other structures
6. Support for vanilla commands
7. Support for NetEase clients
8. World storage formats:
   - **LevelDB:** Bedrock Edition worlds up to 1.26.70
   - **Anvil:** Java Edition 1.2.1–26.4 worlds

## How to install?
1. Install Java 21 or higher
2. Download the .jar file from the links below
3. Write a command to run: `java -jar Nukkit-MOT-SNAPSHOT.jar` (change `Nukkit-MOT-SNAPSHOT.jar` to the name of the file you downloaded)

### Run with Docker
```bash
docker run -d --name nukkit-mot \
  -p 19132:19132/udp \
  -p 19132:19132/tcp \
  -v $(pwd)/data:/data \
  -e JAVA_OPTS="-Xms2G -Xmx2G" \
  --restart unless-stopped \
  memoriesoftime/nukkit-mot:latest
```
- `:latest` is a development snapshot built from the master branch, overwritten on every push. To pin an exact build, use its digest (`memoriesoftime/nukkit-mot@sha256:...`); the image labels carry the full commit SHA.
- `:1.26.30-R1` style tags are stable releases mirroring Maven Central.
- All worlds, plugins, players and `server.properties` live under the `/data` volume.
- `19132/udp` is RakNet; `19132/tcp` is the NetherNet (WebRTC) signaling. NetherNet media reuses the same UDP port, so these two mappings cover a default setup. Keep NetherNet enabled: clients 1.26.60+ dropped RakNet and can only join over it.
- Want NetherNet media on its own UDP port instead? Set `server-udp-ports` in `server.properties` (e.g. `19134`, then add `-p 19134:19134/udp`).

## Links
- __🌐 Download: [Jenkins](https://motci.cn/job/Nukkit-MOT/) / [GitHub Actions](https://github.com/MemoriesOfTime/Nukkit-MOT/actions/workflows/maven.yml?query=branch%3Amaster)__
- __💬 Discuss: [Discord](https://discord.gg/pJjQDQC) / [QQ Group](https://jq.qq.com/?_wv=1027&k=5aIuYMH)__
- __🔌 Plugins: [Nukkit Forum](https://cloudburstmc.org/resources/categories/nukkit-plugins.1/) / [Nukkit-MOT Forum](https://bbs.nukkit-mot.com/resources/)__
- __🐞 [Report a Bug](https://github.com/MemoriesOfTime/Nukkit-MOT/issues/new/choose)__

## Maven
#### Repository:
```xml
<repositories>
    <!-- Release builds come from Maven Central; SNAPSHOT builds require the repo.lanink.cn repo -->
    <repository>
        <id>repo-lanink-cn</id>
        <url>https://repo.lanink.cn/repository/maven-public/</url>
    </repository>
</repositories>
```

#### Dependencies:
```xml
<!-- Release -->
<dependencies>
    <dependency>
        <groupId>com.nukkit-mot</groupId>
        <artifactId>nukkit-mot</artifactId>
        <version>1.26.70-R1</version>
        <scope>provided</scope>
    </dependency>
</dependencies>

<!-- SNAPSHOT -->
<dependencies>
    <dependency>
        <groupId>cn.nukkit</groupId>
        <artifactId>Nukkit</artifactId>
        <version>MOT-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

## Gradle
#### Repository:
```kts
repositories {
    mavenCentral()
    // SNAPSHOT builds require the repo.lanink.cn repo
    maven("https://repo.lanink.cn/repository/maven-public/")
} 
```

#### Dependencies:
```kts
// Release
dependencies {
    compileOnly("com.nukkit-mot:nukkit-mot:1.26.70-R1")
}

// SNAPSHOT
dependencies {
    compileOnly("cn.nukkit:Nukkit:MOT-SNAPSHOT")
}
```

## Credits

### Projects

<table>
  <tr>
    <td align="center" width="20%">
      <a href="https://github.com/CloudburstMC/Nukkit">
        <img src="https://raw.githubusercontent.com/CloudburstMC/Nukkit/master/.github/images/logo.png" width="50"><br>
        <b>Nukkit</b>
      </a>
    </td>
    <td align="center" width="20%">
      <a href="https://github.com/PetteriM1/NukkitPetteriM1Edition">
        <img src="https://avatars.githubusercontent.com/u/26197131?v=4" width="50"><br>
        <b>NukkitPetteriM1</b>
      </a>
    </td>
    <td align="center" width="20%">
      <a href="https://github.com/EaseCation/Nukkit">
        <img src="https://avatars.githubusercontent.com/u/20168691?v=4" width="50"><br>
        <b>EaseCation/Nukkit</b>
      </a>
    </td>
    <td align="center" width="20%">
      <a href="https://github.com/PowerNukkitX/PowerNukkitX">
        <img src="https://avatars.githubusercontent.com/u/99014792?s=200&v=4" width="50"><br>
        <b>PowerNukkitX</b>
      </a>
    </td>
    <td align="center" width="20%">
      <a href="https://github.com/KoshakMineDEV/Lumi">
        <img src="https://avatars.githubusercontent.com/u/122298065?s=200&v=4" width="50"><br>
        <b>Lumi</b>
      </a>
    </td>
  </tr>
</table>

### Sponsors

<table>
  <tr>
    <td width="80" align="center">
      <a href="https://www.yourkit.com/java/profiler/">
        <img src="https://www.yourkit.com/images/yklogo.png" width="60">
      </a>
    </td>
    <td>
      YourKit supports open source projects with innovative and intelligent tools
      for monitoring and profiling Java and .NET applications.<br>
      <a href="https://www.yourkit.com/java/profiler/">YourKit Java Profiler</a> ·
      <a href="https://www.yourkit.com/dotnet-profiler/">YourKit .NET Profiler</a> ·
      <a href="https://www.yourkit.com/youmonitor/">YourKit YouMonitor</a>
    </td>
  </tr>
</table>

## Contributors

Thanks to everyone who has contributed to this project!

<a href="https://github.com/MemoriesOfTime/Nukkit-MOT/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=MemoriesOfTime/Nukkit-MOT" />
</a>

## Star History

If you like this project, please give us a Star ⭐

<a href="https://www.star-history.com/?repos=MemoriesOfTime%2FNukkit-MOT&type=date&legend=top-left">
 <picture>
   <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/chart?repos=MemoriesOfTime/Nukkit-MOT&type=date&theme=dark&legend=top-left&sealed_token=rpkJyH7BITcbbVSkLa1y4EhTnURtpmFGTNdSAJUCoXYyj21eOQuti54RMaTfE84DhzWCFg2ZIoJ7cFrvaqRfjhQSvwb5R3kmbth69h6JIOfMgmBr3t0npwoXC8VwBdctTg7Pilu2w6R-GPn-qr3NP3wbSylfcGmGUo13Xqo-NqxUdBFIgVhPXiINQR09" />
   <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/chart?repos=MemoriesOfTime/Nukkit-MOT&type=date&legend=top-left&sealed_token=rpkJyH7BITcbbVSkLa1y4EhTnURtpmFGTNdSAJUCoXYyj21eOQuti54RMaTfE84DhzWCFg2ZIoJ7cFrvaqRfjhQSvwb5R3kmbth69h6JIOfMgmBr3t0npwoXC8VwBdctTg7Pilu2w6R-GPn-qr3NP3wbSylfcGmGUo13Xqo-NqxUdBFIgVhPXiINQR09" />
   <img alt="Star History Chart" src="https://api.star-history.com/chart?repos=MemoriesOfTime/Nukkit-MOT&type=date&legend=top-left&sealed_token=rpkJyH7BITcbbVSkLa1y4EhTnURtpmFGTNdSAJUCoXYyj21eOQuti54RMaTfE84DhzWCFg2ZIoJ7cFrvaqRfjhQSvwb5R3kmbth69h6JIOfMgmBr3t0npwoXC8VwBdctTg7Pilu2w6R-GPn-qr3NP3wbSylfcGmGUo13Xqo-NqxUdBFIgVhPXiINQR09" />
 </picture>
</a>

