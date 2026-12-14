# YSM GEO Compat

[下载最新版](https://github.com/HSZK2017/ysm_geo_compat/releases/latest) · [历史版本与更新日志](CHANGELOG.md) · [安装](#安装) · [配置](#配置) · [构建](#构建)

将 Touhou Little Maid（车万女仆，TLM）模型包中的 GEO 模型在运行时转换为 Epic Fight 的 SkinnedMesh，使自定义女仆模型可以直接使用史诗战斗（Epic Fight）的战斗动画系统。

**本模组不包含任何 YSM 模型支持**（不解析 `config/yes_steve_model`、不解密 `.ysm` 包）。玩家 YSM 模型与"使用 YSM 模型的女仆"由 **YSM_EpicFight_Compat** 模组负责；两者共存时，本模组在女仆渲染钩子上对 YSM 女仆主动让位。

| 项目 | 值 |
|---|---|
| Mod ID | `ysm_geo_compat` |
| 当前版本 | [1.1.3](https://github.com/HSZK2017/ysm_geo_compat/releases/tag/1.1.3) |
| Minecraft | 1.20.1（Forge `[47,)`） |
| 必装依赖 | Epic Fight `[20.14,)`（与 EpicFight_TouhouLittleMaid 自身区间保持一致，原因见下） |
| 可选依赖 | Touhou Little Maid `[1.5,)`、EpicFight_TouhouLittleMaid `[1.1,)`、YSM_EpicFight_Compat（YSM 女仆支持） |

依赖区间说明：本模组会被 **jarJar 内置**进 EpicFight_TouhouLittleMaid（EFTLM 的 `libs/YSM_GEO_Compat.jar`），
因此这里的 Epic Fight 区间必须与 EFTLM 自身声明的 `[20.14,)` **一致**——一旦更窄，能正常加载 EFTLM 的玩家
（例如 EF 20.14.5）会撞上**嵌套模组的强制依赖报错**，错误信息指向内置模组，极难排查。
超出已验证版本（20.14.17）的部分由运行时的失败容忍查找兜底：mixin 目标、反射的 `SkinnedMesh` 字段与
`ComputeShaderSetup` API 都在失败时回退到 Epic Fight 自带绘制路径。EF 20.15 出现时需重新校验，
并与 EFTLM 同步放宽区间。

---

## 功能特性

- **GEO 模型 → Epic Fight 网格**：将 TLM 模型包（`tlm_custom_pack` 目录包、ZIP 包与 jar 内置 `maid_model.json` 条目，含 GeckoLib 模型）转换为 Epic Fight `animmodels` 网格 JSON。
- **女仆支持**：通过可选 mixin 钩住 EpicFight_TouhouLittleMaid 的 `PatchedLivingMaidRenderer`，女仆的 TLM 模型替换为转换网格；支持 `extra_textures` 变体（hash 变体 id）与 `show_backpack` 配置。
- **服务器模型包同步**：联机时按非 YSM 女仆的模型 ID 查询服务器的 TLM 包（包括 EFTLM 已有内置战斗网格的模型），仅在版本哈希不同且本地没有相同包时下载；下载请求在客户端限流排队，已见模型每约 60 秒复查版本，F3+T 后安排立即复查。服务端只打包女仆几何、PNG 贴图和 Gecko JSON 动画，椅子与音效等无关资源不计入传输大小；客户端按服务器 ID 缓存并校验哈希、ZIP 路径及解压大小，断线后撤销本次连接的模型覆盖。远端 JavaScript 动画不会执行。
- **武器手心定位**：女仆持物层读取转换模型的手部姿势，同时保留原持物层及其他模组的绘制逻辑；后续注册的持物层也会在绘制前识别。
- **故障诊断**：启动日志提示 JVM 内存、Android 启动器和图形驱动的兼容风险；女仆回退到 EFTLM 默认网格时，日志区分模型包缺失、包无法扫描、转换失败与服务器传输状态。环境诊断可用 `-Dysm_geo_compat.disable_env_check=true` 关闭。
- **运行时变体控制**：解析模型包的 bedrock molang 动画脚本（平行脚本/状态动画/条件动画），在战斗中只显示默认形态（低血狐狸、魔法阵、枪械、背包等变体正确隐藏），空闲时按真实实体状态（血量/手持物品）动态切换。
- **外部模组联动动画过滤**：`iss:*`（Iron's Spells）、`tac:*`（TAC 枪械）等与第三方模组联动的动画被自动排除，其变体骨骼按平行脚本保持默认隐藏。
- **两条直接蒙皮渲染路径**：
  - **GPU 路径**：骨骼 SSBO + 蒙皮着色器，整模型一次 `glDrawArrays`（桌面 OpenGL 4.3+ / OpenGL ES 3.1+）。
  - **CPU 路径**：逐顶点 CPU 蒙皮 + 动态 VBO + `cpu_skin` 着色器，只需桌面 OpenGL 3.3 / OpenGL ES 3.0，适配老旧显卡、核显与低内存设备（整部件刚性单关节时走预计算矩阵快速路径）。
  - 两者都不可用或按设计让位时（GUI 预览、轮廓 pass、光影包等）回退 Epic Fight 自带路径。
- **性能优化**：molang 整数 ID 内联求值、运行时模型后台预编译、非本地实体异步脚本求值（双缓冲）+ LOD 距离降频（40/64 格 → 30/10Hz）、逐实体动画器清扫（15s/60s）、关键帧增量游标、零分配矩阵合成、着色器启动期预编译、热路径探针缓存。

---

## 架构

```
com.ysmef.geomodel
├── YSMGeoCompat                # 模组主类（@Mod, modId=ysm_geo_compat）；安装 molang 失败告警
├── YSMGeoModel                 # Bedrock 几何解析（TLM 模型包 gecko/非 gecko 共用）
│                               #   + MAX_BONE_DEPTH 深度守卫 + texture_width/height 夹取
├── config/
│   └── YSMCompatConfig         # 客户端配置（enableGpuRender、scriptAsyncEval、lazyModelCacheSize）+ DIAG 开关常量
├── ysm/script/                 # 迷你 molang 解释器 + bedrock 动画 JSON 互转
│   ├── Molang                  # 编译缓存 + 路径整数 ID 内联 + 常量折叠 + 解析深度守卫
│   │                           #   + 三元简写 a?b + 裸字符串字面量 + ErrorReporter 接口
│   ├── ScriptAnim              # 动画数据结构
│   └── ScriptJson              # bedrock 动画 JSON ↔ 运行时 JSON 互转 + 相关性过滤
├── model/
│   ├── EFMeshJsonWriter        # 生成 EF animmodels JSON（quad 扇形三角化、关节绑定、运行时 JSON）
│   ├── JointTable              # GEO 关节名称兼容与 TLM 规则选择
│   ├── MeshReleaser            # 资源释放接口（渲染路径自注册）
│   ├── RenderBridgeRegistry    # 绘制分派接口（GpuSkinRender / CpuSkinRender）
│   ├── TlmGeoModelParser       # TLM 非 gecko 女仆模型的几何解析
│   ├── TlmModelLibrary         # TLM 模型包扫描/转换、动画文件→运行时、变体、show_backpack
│   ├── TlmPackArchive/Zip      # 目录包与 ZIP 包统一读取、路径和大小校验
│   ├── TlmServerOverlay        # 联机包覆盖及断线清理
│   ├── YSMJointMapper          # 骨骼名 → EF biped 关节 id（含唯一 normalizeBoneName）
│   ├── YSMMesh                 # 网格子类：贴图覆盖、逐帧运行时变换、姿势裁剪、路径分派
│   ├── YSMMeshLibrary          # 稳定入口：协调重载与逐帧资源任务
│   ├── GeneratedPackStore      # 生成包路径、路径围栏及文件镜像/清理
│   ├── YSMTextureDecoder       # PNG/JPEG/WebP/AVIF/原始像素解码
│   ├── YSMTextureRegistry      # 贴图归属、异步解码、上传与延迟释放
│   ├── YSMMeshResidency        # 网格 LRU 与延迟释放
│   ├── YSMRuntimePreloader     # 后台运行时预编译任务池
│   └── runtime/
│       ├── YSMRuntimeModel     # 运行时模型编译（骨骼表/绑定矩阵/动画编译 + 默认可见性 + 失败退避）
│       ├── YSMPlayerAnimator   # 逐实体 molang 求值器（状态机/时间线/插值/异步双缓冲/LOD）
│       ├── YsmBindArmature     # 按模型自身骨骼枢轴重建绑定骨架（战斗旋转轴心矫正）
│       └── YSMRuntimeBridge    # 按女仆渲染范围传递实体，缺少钩子时按单次绘制回退
├── renderer/
│   ├── GlRenderState           # GL 状态快照/还原 + 唯一 packNormal 实现
│   ├── RenderPaths             # 启动期触发两条路径自注册 + 着色器预编译
│   ├── YSMMeshSelector         # 女仆网格选择（运行时模型 ID + 贴图覆盖）
│   └── YSMBattleMode           # 战斗模式判定（反射 isFightMode，女仆）
├── cpu/                        # CPU 蒙皮路径：YsmCpuMesh / YsmCpuRenderPath / YsmCpuSkinShader
├── gpu/                        # GPU 蒙皮路径：YsmGpuMesh / YsmGpuRenderPath / YsmBoneSkinShader
│                               #   / YsmGpuCapability / YsmGpuRenderEnable / GpuShaderUtil
├── eftlm/
│   └── YsmMaidMeshSupport      # 女仆 TLM 模型网格选择桥（YSM 女仆让位给 YSMEF）
├── env/EnvironmentCheck        # 运行环境兼容诊断
├── network/                    # 模型版本查询、分块传输、下载队列和定期复查
├── tlm/TlmClientPackBridge     # 服务端模型包接入客户端转换流程
└── mixin/
    ├── RenderSystemAccessorMixin / SkinnedMeshCpuRenderMixin / YsmArmaturePoseMixin
    ├── YsmGeoMixinPlugin       # 可选 YSM 守卫的开关插件（装了 YSMEF 时禁用）
    ├── eftlm/YsmMaidRendererMixin   # 劫持 EFTLM 女仆网格选择（可选配置）
    └── ysm/YsmAnimationTransitionGuardMixin  # YSM 空 transition 守卫（可选配置）
```

事件入口两个（总线不同，勿混）：

- `event/YSMCompatClientEvents`（**MOD 总线**）：资源包注册、客户端启动生成、重载监听。
- `event/YSMGeoClientTickHandler`（**FORGE 总线**）：渲染帧开始时按预算上传贴图。客户端 tick 结束时处理模型包同步、延迟释放、LRU 淘汰和分批预热。

### 数据流

```
启动
 ├─ FMLClientSetupEvent ── RenderPaths.init()（触发两条路径自注册 + 着色器预编译）
 │                       └─ TlmModelLibrary.generateAll()（渲染线程 + Semaphore(2)）
 │                             └─ 扫描 tlm_custom_pack 目录包/ZIP 包 + jar 内置 maid_model.json
 │                                   └─ 每条目：几何 → 网格 JSON；动画文件 → 过滤 → 运行时 JSON
 └─ AddPackFindersEvent ── 注册 config/ysm_geo_compat/resourcepack 为客户端资源包

客户端 tick（每 tick END，YSMGeoClientTickHandler）
  ├─ processPendingTextureUploads()        # 后台解码完成的贴图，10 ms/帧预算上传
  ├─ processPendingTexture/MeshReleases()  # 5 tick 前淘汰的网格/贴图，此处释放
  ├─ trimIfNeeded()                        # 超过 lazyModelCacheSize 时按 LRU 淘汰
  └─ TlmModelLibrary.prewarmMeshes()       # 8 ms/tick 实例化新生成的网格（达到上限即停）

渲染（每帧）
  getMeshProvider（女仆 mixin）
    └─ YsmMaidMeshSupport.selectMaidMesh → 找到转换网格 + 设置 runtimeModelId + 当前实体
  YSMMesh.draw()
    ├─ 姿势裁剪（poses 超出当前 armature 关节数时截断）→ YsmBindArmature 轴心矫正
    ├─ YSMRuntimeBridge.apply()
    │    ├─ 战斗模式（EF 接管）→ applyDefaultVisibility（平行脚本 + 中性环境 → 默认形态）
    │    └─ 空闲模式 → YSMPlayerAnimator（真实血量/物品 → 变体动态切换，非本地实体异步求值）
    ├─ GPU 路径（经 RenderBridgeRegistry 分派）→ 不可用/让位时 ↓
    ├─ CPU 路径（经 RenderBridgeRegistry 分派）→ 不可用/让位时 ↓
    └─ Epic Fight 自带路径（compute / drawPosed）
```

### 生成文件（运行时）

```
config/ysm_geo_compat/
└── resourcepack/                # 注册为客户端资源包的生成包
    ├── pack.mcmeta
    └── assets/ysm_geo_compat/
        ├── animmodels/entity/tlm/   # EF 网格 JSON（namespace__path 命名）
        ├── ysm_runtime/entity/tlm/  # 运行时脚本 JSON（骨骼表 + molang 动画）
        └── textures/tlm/            # 贴图副本（按资源位置可被资源管理器直接取到）
```

### 关键设计

- **YSM 让位**：`YsmMaidRendererMixin` 对 `EntityMaid#isYsmModel()` 的女仆直接返回、不设置返回值——YSM 女仆完整交给 YSM_EpicFight_Compat 的同名注入器，避免两个模组对同一 `CallbackInfoReturnable` 双重 `setReturnValue`（Mixin 0.8.5 下第二次调用抛 CancellationException）。
- **默认形态**（`YSMRuntimeModel.computeDefaultHidden`）：用中性 molang 环境（满血 20/20、站立、空闲）静态求值平行脚本，得到默认形态骨骼可见性；战斗模式只渲染默认形态。
- **依赖方向**：`model` 包不引用 `gpu`/`cpu` 包——绘制经 `RenderBridgeRegistry`、释放经 `MeshReleaser`，两条路径在静态块中自注册，`RenderPaths.init()` 负责在启动期触发并校验（注册不完整会 ERROR，不会静默退化）。
- **路径安全**：模型包是第三方文件，所有 `model_id` 与清单内 `model`/`texture`/`animation`/`extra_textures` 路径都经 `sanitize`（中和 `..`/`.` 与空段）与 `resolveInside` 词法围栏后才落地文件系统；磁盘读取另做真实路径检查，生成文件拒绝链接目录，单文件默认限制为 128 MiB。
- **部件与关节匹配**：`y/<骨骼名>` 网格部件精确对应运行时骨骼。Epic Fight 关节先由骨骼语义确定类型，再依据骨骼层级、模型空间顶点位置、髋部高度和大腿长度校正左右肢体及腰部衣物的归属；网格顶点与运行时骨骼表共用这一决策。
- **逐动画容错**：单个动画 molang 编译失败只跳过该动画并告警（`Molang.ErrorReporter`），不会让整个模型退回"全变体可见"。
- **变体 id 算法**：与 TLM 完全一致——`MD5(extraTexture.getPath()).toLowerCase()`，`模型id_<32hex>`。
- **GL 状态自恢复**：两条直接路径都用 `GlRenderState` 快照/还原，且还原在 `finally` 中逐项守护，异常不会污染后续渲染。

---

## 共享核心维护

普通构建只读取本仓库的 [vendor](vendor) 源码包和 SHA-256。无需检出主模组，玩家也不用安装额外的核心模组。

几何、双足关节映射、Molang、动画 JSON、渲染上下文、GL 状态等共用逻辑统一在主模组维护。源码清单由主模组的 `model-core/build.gradle` 管理。[Gradle 导入脚本](gradle/model-core.gradle) 在编译前验证源码包，生成 `build/generated/sources/modelCore` 下的私有 `com.ysmef.geomodel` 类。改动生成目录不会更新源码包。

在本仓库根目录使用 JDK 17 和 PowerShell 运行以下命令。将路径替换为本机主模组目录。

```powershell
$main = '..\ysm_epicfight_compat'
.\scripts\Sync-ModelCore.ps1 -MainProject $main -CheckOnly
.\scripts\Sync-ModelCore.ps1 -MainProject $main
```

第一条命令比较主模组导出的内容与本仓库固定版本。第二条命令更新 `vendor/ysm-model-core-sources.zip` 和同名 `.sha256`，并执行 GEO 测试与打包。离线环境可加 `-Offline`。两份文件应一起纳入版本控制。更新后如果测试失败，请先核查差异，脚本不会自动回滚。

- `JointTable.PROFILE` 选择 TLM 关节命名和空定位骨规则。`TlmGeoModelParser` 保留普通 TLM 模型的坐标约定。模型包扫描、EFTLM 优先级、变体、配置及同步通道由本项目维护。
- `TlmBipedParityTest` 在本地 TLM 1.5.3 的 234 个模型上核对每一根骨骼的关节与直接映射标记。更新 TLM 或有意变更映射时，先检查逐模型差异，再决定是否更新基准。
- Java 核心库及源码包都不放入游戏的 `mods` 目录。EFTLM 内嵌的是最终的 GEO 模组 JAR。上游样本与编译依赖各自独立，更新样本不会替换本项目的 `libs/ef_tlm-1.1.1.jar`。

## 构建

使用 JDK 17 和仓库自带的 Gradle 8.8。Windows PowerShell 使用 `.\gradlew.bat`，Linux 和 macOS 使用 `./gradlew`。首次构建需要联网下载 Gradle 和 Forge 依赖。

```bash
./gradlew build     # 产物：build/libs/YSM_GEO_Compat-1.20.1-1.1.3.jar（无内嵌库，无 -all 变体）
./gradlew test      # 单元测试（molang 求值/路径围栏/关节表与骨名归一化）
./gradlew build releaseChecksum  # 测试、打包并在最终 JAR 旁生成 .sha256 文件
```

依赖来源：Epic Fight（Modrinth Maven）、TLM / EFTLM（本地 `libs/` flatDir）。

发布时在 `gradle.properties` 更新 `mod_version`，构建会将同一版本写入 JAR 文件名和 `META-INF/mods.toml`。同步更新 README 和 [更新日志](CHANGELOG.md)。使用与版本号完全一致的标签（例如 `1.1.3`），从该提交构建，上传 JAR 和对应的 `.sha256`，并核对下载文件。旧标签及其大小写见[发布记录](CHANGELOG.md)。

## 安装

1. 使用 Minecraft 1.20.1、Forge 47 和 Epic Fight 20.14 以上版本。女仆功能还需要 Touhou Little Maid 和 EpicFight_TouhouLittleMaid（EFTLM）。
2. 先确认 EFTLM 或整合包是否已内置 GEO。已内置时优先使用配套版本，避免重复安装。需要独立安装时，从 [Releases](https://github.com/HSZK2017/ysm_geo_compat/releases) 下载 `YSM_GEO_Compat-1.20.1-1.1.3.jar` 放入 `mods/`。源码压缩包和 `.sha256` 校验文件无需放入游戏。
3. 需要玩家 YSM 模型或 YSM 女仆时，同时安装 YSM_EpicFight_Compat（本模组与其共存时仅处理 TLM 模型）。

## 使用

- 女仆：选用 TLM 模型包的模型即自动生效；`extra_textures` 变体纹理也会按 TLM 的 hash 变体 id 匹配。使用 YSM 模型的女仆由 YSM_EpicFight_Compat 渲染。
- 战斗中（EF 接管渲染）显示默认形态；空闲时 molang 驱动的变体（低血狐狸、手持御币魔法阵等）正常切换。
- 模型文件变更后按 `F3+T` 触发重新转换（贴图与运行时脚本一并失效重载）。
- 联机服务器若安装本模组并将 TLM 包放在 `tlm_custom_pack`，客户端可自动获取当前女仆使用的包；服务器没有对应包或同步通道时继续使用本地模型及原有渲染回退。下载缓存位于 `config/ysm_geo_compat/server_models/<服务器 ID>`，不会写入 `tlm_custom_pack`；下次使用该服务器缓存时会清理异常中断遗留的临时下载文件和解压目录。
- GEO 1.1.2 和 1.1.3 均使用模型包同步协议 `1.1.0`。从模组 `1.1.1` 升级时，请同时更新客户端和服务端以继续使用模型包同步。等待响应或下载停滞时会释放下载名额并延后重试。

## 配置

`config/ysm_geo_compat-client.toml`：

- `enableGpuRender`：使用 GPU 蒙皮路径。运行时不可用会自动关闭（与 ModernYSM 的 `UseGpuRenderer` 行为一致）。
- `scriptAsyncEval`：非本地实体的脚本求值在后台线程执行（双缓冲），默认开。
- `lazyModelCacheSize`：常驻女仆网格数上限（默认 64，范围 8–512；共享网格的额外贴图变体只计一次）。超出时按 LRU 释放网格与贴图，
  该模型下次被绘制时由 Epic Fight 从生成的网格 JSON 重新加载（不重转换、不会永久失效；
  贴图从生成资源包文件重新读取）。
- `downloadServerModels`：允许下载服务器的 TLM 模型包，默认开；`maxDownloadedModelSizeMiB`：单包压缩大小上限，默认 64 MiB。
- `extraWeaponLayerClasses`：其他模组的持物图层类名列表；Epic Fight 自带持物层会自动识别，列表仅用于其他类型的图层。

服务器配置 `<世界目录>/serverconfig/ysm_geo_compat-server.toml`：`modelTransferEnabled` 默认开，`maxModelSizeMiB` 默认 64 MiB，`transferKiBPerTick` 默认每玩家每 tick 64 KiB，`maxConcurrentTransfers` 默认 2。

转换与生命周期说明：

- 网格 JSON 与贴图在启动/重载时全量写入 `config/ysm_geo_compat/resourcepack`；网格**首次被请求时**
  才实例化（含解析、`SkinnedMesh` 构建、compute setup）。
- 实例化由客户端 tick 分帧预热（8 ms/tick，达到 `lazyModelCacheSize` 即停），避免女仆首次入画时
  在加载帧里付解析成本。
- 贴图解码在后台线程，GL 上传在渲染线程按 10 ms/帧预算排空；淘汰的网格与贴图延迟 5 tick 再释放。
- 若 Epic Fight 的私有网格缓存不可达（字段改名等），LRU 淘汰会**整体禁用并告警一次**，而不是
  只删自己表里的条目（后者会让 EF 继续发放已销毁的实例）。

系统属性（诊断/验证用）：

| 属性 | 作用 |
|---|---|
| `-Dysm_geo_compat.diag=true` | 输出逐次绘制被哪条路径拒绝及原因、GPU 输入诊断等 |
| `-Dysm_geo_compat.disable_gpu` | 强制停用 GPU 路径 |
| `-Dysm_geo_compat.force_cpu_render` | 跳过 EF 计算着色器，强制走 CPU 蒙皮路径（验证回退链） |
| `-Dysm_geo_compat.max_pack_file_bytes=134217728` | 模型包单文件读取上限，默认 128 MiB |

## 开发注意事项

- mixin 配置共三个：`ysm_geo_compat.mixins.json`（required）、`ysm_geo_compat.eftlm.mixins.json`（可选 EFTLM）、`ysm_geo_compat.ysm.mixins.json`（可选 YSM 守卫，带 `YsmGeoMixinPlugin`）。**不要**把 YSM 守卫并入 required 配置——没装 YSM 的玩家会启动失败。
- 转换算法变更时无需清单版本号（TLM 网格每次启动全量重转，无 manifest 缓存）。
- `libs/` 下的 `ysm-2.6.5.jar`（若存在）仅作参考，构建未引用（本模组无 YSM 依赖）。
- 单元测试只覆盖纯 Java 部分（不需要启动 Minecraft）：`./gradlew test`。
