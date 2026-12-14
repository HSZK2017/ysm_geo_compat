# 更新日志 / Changelog

适用于 Minecraft 1.20.1 和 Forge 47。下表按 GitHub 正式发布时间（北京时间）排列。点击标签可下载安装包并查看 SHA-256。模组版本与联机模型包协议分别编号。

| 版本 | 发布日期 | GitHub Release | 模型包协议 | 主要变化 |
| --- | --- | --- | --- | --- |
| 1.1.3 | 2026-12-14 | [`1.1.3`](https://github.com/HSZK2017/ysm_geo_compat/releases/tag/1.1.3) | `1.1.0` | 嵌套渲染、Molang 与共享核心 |
| 1.1.2 | 2026-11-11 | [`1.1.2`](https://github.com/HSZK2017/ysm_geo_compat/releases/tag/1.1.2) | `1.1.0` | 联机同步与渲染稳定性 |
| 1.1.1 | 2026-10-18 | [`1.1.1`](https://github.com/HSZK2017/ysm_geo_compat/releases/tag/1.1.1) | `1.0.0` | ZIP 模型包与联机同步 |
| 1.1.0 | 2026-10-15 | [`V1.1.0`](https://github.com/HSZK2017/ysm_geo_compat/releases/tag/V1.1.0) | 无 | 几何关节匹配与持物定位 |
| 1.0.2 | 2026-08-17 | [`V1.0.2`](https://github.com/HSZK2017/ysm_geo_compat/releases/tag/V1.0.2) | 无 | 高面数模型与 CPU、GPU 蒙皮 |
| 1.0.0 | 2026-08-10 | [`V1.0.0`](https://github.com/HSZK2017/ysm_geo_compat/releases/tag/V1.0.0) | 无 | 独立的女仆 GEO 转换 |

## 1.1.3 — 2026-12-14（嵌套渲染、Molang 与共享核心）

- 嵌套绘制女仆时，动画和持物层共用当前实体上下文。内层绘制结束后恢复外层实体，跨帧及断线时清理残留状态。旧版 EFTLM 缺少完整渲染钩子时仍可逐次绘制。
- 恢复绘制前的 RGB 和 Alpha 混合因子，避免改变后续图层的透明混合效果。
- 修复嵌套 Molang 函数调用中内层求值覆盖外层实参的问题。
- GEO 在自己的包名下编译固定版本的共享源码，保留女仆专用关节规则。日常构建无需检出主模组，玩家无需额外安装核心库。
- 使用 TLM 1.5.3 内置的 234 个模型进行回归测试，22,207 根骨骼的关节编号和直接映射标记均与 1.1.2 一致。
- 补齐 Unix 构建脚本，取消固定的本机 JDK 路径。JAR 文件名和模组元数据共用版本号，新增 `releaseChecksum` 任务。

## 1.1.2 — 2026-11-11（联机同步与渲染稳定性）

- 服务端报价和下载共享同一来源模型包的已验证 ZIP 数据，缓存字节总量以单包传输上限为限。每次复用前检查来源签名，完整哈希最多缓存 30 秒。发送分块时直接编码对应区间，兼容现有协议。
- 修复同 UUID 的实体重建或 tick 回退后沿用旧动画时间基准的问题。断开连接时清理动画器，闲置清扫改用单调时钟。
- 距离限频改用截止时间调度，40 格外目标为 30 Hz，64 格外目标为 10 Hz。跳过的动画求值不会在后续帧集中补跑。
- 服务端模型查询按连接去重和限速，使用独立的有界队列。队列满时稍后重试，断线后撤销尚未执行的查询。
- 贴图上传在每帧开始时按 10 ms 预算处理，剩余任务留到下一帧。解码任务的票据保留至上传或丢弃，等待期间不会重复解码同一贴图。
- 将 `YSMMeshLibrary` 拆为生成资源包、纹理解码、贴图生命周期、网格驻留和预加载模块；保留原入口及重载顺序，回归测试直接核查各状态所有者。
- 异步动画在客户端线程采集实体/世界状态与物品标识，后台仅计算脚本和骨骼；重载时在移除旧模型缓存前清理其动画实例。
- 女仆持物图层改为包装原图层，保留其他模组的绘制逻辑；每次绘制前识别后续注册的持物层，并可通过 `extraWeaponLayerClasses` 指定额外图层。
- 服务器模型查询与下载停滞时释放客户端并发名额，按 1–5 分钟退避重新查询；下载心跳也受两小时总时限约束。服务端允许新查询取消旧传输，并在排队和准备期间发送心跳。同步协议升至 `1.1.0`，双方协议不一致时不传输模型包。
- 增加持物层替换、超时边界与复查排程的回归测试。
- 首次使用服务器缓存目录时清理上次异常退出遗留的下载分片与解压暂存目录，不触碰已验证的模型包。

## 1.1.1 — 2026-10-18（ZIP 模型包与联机同步）

- 读取 `tlm_custom_pack` 中的 ZIP 模型包，并让 ZIP 与目录包共用 GEO 模型、动画和贴图变体转换流程；包内资源读取保留路径校验与单文件大小限制。
- 增加多命名空间 ZIP 包、模型与贴图资源、路径穿越及解压读取上限的回归测试。
- 移植按模型 ID 查询的服务器 TLM 包同步：版本哈希比对、限速分块传输、逐服务器缓存、断线撤销覆盖与资源重载；接收端验证哈希和解压边界，并剔除远端 JavaScript 动画及非女仆资源。
- 增加包传输、哈希校验、非法路径、过度膨胀、缺失几何、脚本隔离和断线覆盖撤销回归测试。
- 移植环境兼容诊断，并为 EFTLM 默认网格回退补充模型包缺失、包扫描失败、转换失败及服务器传输状态的原因提示。
- 联机 TLM 包下载增加客户端并发窗口与本地待下载队列；服务器队列意外满时明确返回失败，不再让客户端永久停在下载中。
- EFTLM 自带网格或覆盖列表中的非 YSM 女仆也会查询服务器 TLM 包，网格选择仍优先使用 EFTLM 的现有资源。
- 服务端只打包女仆清单实际引用的安全资源；椅子、音效等无关大文件不再占用下载大小配额，版本哈希与客户端本地比对也改用这一传输内容。
- 已连接客户端定期复查已见女仆的服务器包版本，F3+T 后立即安排复查；更新后替换旧覆盖，服务器撤下模型包时撤销无引用的旧覆盖。

## 1.1.0 — 2026-10-15（几何关节匹配与持物定位）

此版本于 10 月 14 日提交，10 月 15 日发布。包含此前开发版本的坐标一致性修复，以及下列模型、渲染和资源管理改动。

### 网格与贴图生命周期

- 资源重载时立即销毁已从 Epic Fight 缓存移出的待释放网格，并释放旧动态贴图。
- 将 TLM 额外贴图变体按共享网格计入 LRU；网格淘汰后重建时恢复所有变体的贴图归属和运行时预加载。
- 异步贴图解码采用逐贴图版本标记，淘汰或替换后的旧任务不能覆盖新贴图或取消新任务标记。
- 运行时模型预加载在入队前登记任务票据；旧任务失效后不能清除新任务，加载失败的 10 秒退避也作用于渲染线程查询。
- 增加待释放队列、贴图归属与版本标记、预加载失效及失败退避的回归测试。

### 模型包读取与路径检查

- TLM 磁盘包的 `model` 资源按自身命名空间查找，与资源管理器分支一致；跨命名空间贴图的生成路径也保留来源命名空间。
- 磁盘包读取增加真实路径检查，拒绝指向包外的符号链接；生成包写入拒绝链接目录并使用随机临时文件原子替换。
- 模型包文件与资源管理器流均实行单文件 128 MiB 默认上限（可用 `ysm_geo_compat.max_pack_file_bytes` 调整）；运行时 JSON 和生成贴图回读也采用有界读取。

### 几何关节匹配与回归测试（2026-10-14）

- 确认 `y/<骨骼名>` 网格部件与运行时骨骼按精确名称对应；原有骨骼到 Epic Fight 关节的绑定主要依据名称。现移植主项目的模型空间几何测量：按骨骼层级和实际顶点位置校正左右肢体，并以模型自身的髋部与大腿长度区分腰部衣物和胸部装饰。
- 网格顶点和运行时骨骼表统一使用同一几何关节决策；保留 TLM 原有的单字母与默认形态名称兼容，并防止空定位骨骼下的编号主几何被误认作替换形态。
- 增加几何匹配、两种 GEO 解析器、延迟释放重排期、逐贴图版本判定、预加载任务去重与失效、失败退避到期后的回归测试。

### 武器手心定位（2026-10-14）

- 从手部几何求取左右手心，并将转换模型当前帧的手部姿势传给 EFTLM 的 Epic Fight 持物层；无独立手部几何时依次使用前臂末端、手腕和肘部。
- 对持物层内再次读取骨架姿势的附加武器渲染器同步修正，保持其他渲染层和原始姿势数组不变。
- 增加手心几何、左右手、体型变化、嵌套渲染和附加武器骨骼的回归测试。

### P0（安全与崩溃）

- **路径穿越**：`model_id` 与清单内 `model`/`texture`/`extra_textures`/`animation` 路径此前零校验，
  `sanitize` 甚至放行 `.` 与 `/`，第三方模型包可穿越到包外任意文件（读 + 写）。现在
  `YSMMeshLibrary.sanitize` 按 `/` 分段丢弃空段并把 `..`/`.` 段中和为 `_`，新增
  `resolveInside(root, relative)` 词法围栏（拒绝绝对路径/盘符/UNC/反斜杠/NUL/空段/`.`/`..`
  并按 normalize 复核），并在全部 5 个读入口与 1 个写出口落地。
- **Molang 函数实参个数**：`Env.callFunction` 增加 `argCount`。求值器复用每线程参数缓冲，
  少参调用此前会读到上一次调用残留的值，脚本求值不确定（例如 `math.min(9)` 读到旧操作数）。
- **同步/异步求值竞争**：渲染线程求值此前不走异步 worker 持有的 `evalPending` 互斥，
  两者会写同一双缓冲槽与同一批 HashMap。新增 `evaluateSync()`（CAS 抢不到则跳过本帧），
  并把相机/帧时间等渲染线程状态改为渲染线程预捕获的不可变 `EvalInputs`。
- **`YSM_EF_Compat` 兼容守卫实际上从未生效**：`YsmAnimationTransitionGuardMixin` 既不在任何 mixin
  配置的列表里，配置也没有 `plugin` 键——两个类编译进 jar 却完全是死的。现移入独立子包并新增
  `ysm_geo_compat.ysm.mixins.json`（`required:false` + `YsmGeoMixinPlugin`），装了 YSMEF 时自动让位。
- **GLES 上 GPU 路径必崩**：`glGetProgramResourceIndex`/`glShaderStorageBlockBinding` 是桌面专属入口，
  在 ES 上下文调用会失败并被 `disableIfOwned()` 永久关掉 GPU 路径、静默改掉用户配置。现包进 `if (!es)`。
- **清扫时钟跨实体比较**：动画器清扫用各实体的 `tickCount` 互相比较，导致每 15 秒误删"年轻"实体
  （刚生成/刚重生的女仆与玩家）的活跃动画器。现改用世界 `gameTime` + 无 Level 时的单调兜底计数器。
- **GL 状态非异常安全**：两条直接路径的 GL 状态还原在直线代码上，绘制中途抛异常即泄漏
  cull/blend/depth/program/VAO/SSBO 并让 light layer 常开。现改为 `try/catch/finally`，
  finally 内逐项守护，并补 `getTexture()` 为 null 的检查。
- **TLM 几何父链环无限递归**：`buildBone` 在递归之后才写 memo，`A.parent=B, B.parent=A` 会一直递归。
  现加深度守卫，环/超深链改为受控异常（跳过该模型而不是 `StackOverflowError`）。
- **EFTLM 注入缺 `require = 0`**：可选依赖签名漂移时会变成注入错误。已恢复。

### P1（正确性与稳定性）

- GPU 雾距公式改回 vanilla `|T + x|`（原式随相机旋转漂移最多一个模型半径）。
- 半透明第二遍补 `depthMask(false)`（不再写深度遮挡身后实体）。
- CPU 路径共享动态 VBO 每帧上传前 orphaning + `GL_STREAM_DRAW`（同一模型多只女仆不再互相覆写顶点）。
- CPU 蒙皮新增整部件刚性快速路径（`tryPrecomputePartMatrix` + `skinVertexRigid`）。
- `YSMMesh.draw` 补 `poses` 裁剪：`EntitySnapshot` 数组长于当前 armature 时 Epic Fight compute 路径
  会 `searchJointById(i)` 越界崩溃（EFTLM 按手持物品换 armature 时命中）。
- compute setup 反射改按实例缓存，`findComputeSetupField` 改 catch `Throwable`（原先静态初始化可能失败）。
- `"loop": {"time": N}` 与 `"loop": "true"` 形式不再抛异常丢弃整批动画。
- 补写 `query.is_alive`；补 `hold_offhand:` 副手叠加分支；关键帧插值 alpha 夹到 [0,1]；
  载具动画按当前载具重解析。
- 异步求值失败策略：一次失败永久禁用 → 连续 3 次失败禁用 + 10 分钟无新失败自动恢复。
- Molang 解析深度守卫（`MAX_PARSE_DEPTH=256`）、Bedrock 三元简写 `a ? b`、裸字符串字面量，
  以及可插拔的编译失败告警（此前失败完全静默，变体"突然不出现"无从排查）。
- 运行时模型加载失败不再缓存 `null`（原先一次失败即永久不再加载），改 10 秒退避重试。
- 默认（战斗模式）求值环境实现 `math.*`（原先所有函数返回 0，任何 math 驱动的 scale 通道会塌缩）。
- `F3+T` 后纹理真正失效（原先 `UPLOADED_TEXTURES` 仍命中，改过的贴图要重启才生效）；
  `TEXTURE_DATA` 改并发容器并在上传后释放已编码字节（原先所有纹理 PNG 常驻堆）。
- 网格选择器改每 UUID 缓存（原先每帧拼 `uuid|model|texture` 字符串，集合无界）。
- 骨骼名归一化统一为 `YSMJointMapper.normalizeBoneName`（三份实现里有一份漏了 `_default` 剥离，
  导致腕部枢轴回退到肘部、手持武器浮空）。
- 骨骼递归深度守卫（`YSMGeoModel.buildBone` / `EFMeshJsonWriter.walkBone`）+ 重名骨骼拒绝。
- `generateAll` 改为"构建到局部 map 再整体交换"，失败复位懒生成守卫。

### P2（架构、性能、清理）

- **打破 `model ↔ gpu/cpu` 包环**：新增 `RenderBridgeRegistry`（绘制分派）与 `MeshReleaser`（资源释放），
  两条渲染路径静态自注册；`model` 包对 `gpu`/`cpu` 的引用归零。新增 `RenderPaths.init()`
  在启动期触发自注册并校验（注册不完整会报 ERROR，不再静默退化成"直接路径永不生效"）。
- 20 关节表收敛为 `model/JointTable` 单一数据源（原先关节映射表与绑定骨架各一份）。
- `generateAll` 增加渲染线程断言（EF `Meshes.ACCESSORS` 非线程安全）与 `Semaphore(2)` 并发上限。
- 性能：Iris 光影包探测去重（删除 CPU 路径里逐字重复的实现与独立 TTL）、
  `isYsmPreviewMode` 加 250ms TTL（原先每网格每帧反射）、CPU 能力探测缓存
  （原先每次候选绘制 `glGetString`）、diag 开关改常量、默认形态 part→bone 索引缓存、
  光影包下的 GUI 预览免除拦截、`packNormal` 与 GL 状态快照收敛到 `renderer/GlRenderState`。
- 启动期预编译两个蒙皮着色器（移出实体渲染 pass；某些驱动在 pass 中懒编译着色器会硬崩）。
- 清理：删除轮盘姿势矫正死代码 151 行；诊断 identity map 随网格释放；
  空字节不再被当成 0×0 贴图；`texture_width/height` 夹取（声明 0 会让 UV 变 NaN）；
  姿势缓存满时改 LRU 单条淘汰（原先全清会让其它实体该帧丢失姿势矫正）；
  `memAlloc` 提到 `glGen*` 之前；5 处"丢弃顶点"改为退化为零面积三角形（不再让后续三角形错位）；
  模型包扫描的静默 `catch` 全部补 WARN；每模型一行的缩放 INFO 改为只输出首条；
  移除不可能的 `if (pack != null)` 分支与魔法数字。

### 里程碑 D（生命周期、贴图入包、枢轴回退、查询 id 化）

- **贴图写入生成资源包**（`YSMMeshLibrary.writePackTexture`）：PNG/JPEG 原样复制，
  WebP/AVIF 经 YSM 的 ImageStream 解码、raw RGBA 经 `readRawRgba`，两者重编码为 PNG 后落盘
  （路径经 `resolveInside` 围栏，会话内按内容哈希去重）。按资源位置取贴图的消费者
  （原版 model layer、Epic Fight 自身贴图解析、其他模组）现在真的能取到文件，而不只是
  `DynamicTexture` 里的一份内存贴图。
- **修掉既有缺陷：生成贴图路径出现双扩展名**。TLM 清单给的路径已带 `.png`，旧代码又追加一次，
  资源位置变成 `…/singyoku3.png.png`。现在先剥离尾部 `.png`；并新增
  `deleteStalePackTextures()`，每次生成后清理不再被任何模型引用的生成贴图
  （实测自动清掉 255 个历史 `.png.png` 残留）。
- **客户端 tick 生命周期**（新增 `YSMGeoClientTickHandler`，FORGE 总线 END 相位）：
  - 分帧预热 `TlmModelLibrary.prewarmMeshes()`：8 ms/tick 预算 + 上限感知，首次绘制不再付网格解析成本；
  - 贴图异步：解码在后台池、GL 上传在渲染线程以 10 ms/帧预算排空（失败路径 `close()` 未接管的
    `NativeImage`，避免离堆泄漏）；
  - 延迟释放：淘汰的网格与贴图等 **5 tick** 再释放，避免本帧已录制的绘制引用已释放的 GL 对象；
  - LRU 淘汰：新配置 `lazyModelCacheSize`（默认 64，范围 8–512），淘汰时经反射从 Epic Fight 私有
    `Meshes.MESHES` 取出实例；**取不到即整体禁用淘汰**（不能出现"我方删了、EF 还继续发放"的状态），
    失败路径不释放贴图。淘汰后的模型在下一次绘制时由 EF 的 `MeshAccessor.get()`
    （check-then-load）从生成的网格 JSON **自动重建**，无需重转换；贴图则从生成包文件重读。
- **`collectGeometry` 两级回退 + 枢轴排除名单**：直连映射骨骼进首选层、其余进回退层，某关节首选层
  为空时才用回退层——修掉"骨骼命名不被识别 → 全部枢轴为空 → 整套骨架退回 Steve 比例"。
  新增 `PIVOT_EXCLUDED_BONE_NAMES`、`WEAPON_NAME_PARTS`/`isWeaponBone`、
  `YSMRuntimeModel.defaultHiddenBoneNames()`（默认形态被缩放到 0 的隐藏骨骼不参与枢轴）。
  `isWeaponBone` 显式排除含 `elbow` 的名字（`contains("bow")` 会误伤 `LeftElbow`）。
  保留 GEO 原有的"编号骨骼两趟判定"，未被主项目的简化版覆盖。
- **Molang 查询 id 化**：62 个查询名提升为 `Q_*` 的 `static final int`，`setQuery(int,double)`，
  String 键调用点归零（模型可见时每帧约 55 次 `ConcurrentHashMap` 查询消失）。
  驻留表**有意不清空**：id 会烘焙进已编译表达式，清表会让新一轮发号与存活表达式冲突；
  其规模上界为已加载脚本中不同路径的数目（与帧数、实体数无关），已写入代码注释。

### 工程化

- 新增 `.gitignore` 并停止跟踪 `build/`、`.gradle/`、`.idea/`（跟踪文件数 174 → 57）。
- 接入 JUnit 5（`./gradlew test`），新增 23 个单元测试：molang 求值器（含实参个数、
  陈旧槽位、深度守卫、三元简写、字符串字面量）、路径围栏（穿越/绝对路径/盘符/UNC/NUL/
  写读命名一致性）、关节表与骨名归一化。
- Epic Fight 依赖区间**最终保持 `[20.14,)`**（审查中曾收紧为 `[20.14.17,20.15)`，随后按实际发布形态
  放宽）：本模组以 jarJar 内置进 EpicFight_TouhouLittleMaid（`libs/YSM_GEO_Compat.jar`），若此处比
  EFTLM 自身的 `[20.14,)` 更窄，能正常加载 EFTLM 的玩家（如 EF 20.14.5）会撞上**嵌套模组的强制依赖
  报错**，错误信息指向内置模组、极难排查。区间之外的兼容性由运行时的失败容忍查找兜底（mixin 目标、
  反射的 `SkinnedMesh` 字段、`ComputeShaderSetup` API 失败即回退到 EF 自带绘制路径）；EF 20.15 出现时
  需重新校验并与 EFTLM 同步放开。
- `gradle.properties` 移除 `-Dnet.minecraftforge.gradle.check.certs=false`（关闭构件证书校验
  属供应链风险；本地变通应放用户级 `~/.gradle/gradle.properties`）。
- README 全面修正：补全架构清单，删除并不存在的 `debugLogConversion` 配置项，
  修正产物版本号与"强制计算着色器"的过时描述，补上真实的系统属性表。

---

## 1.0.2 — 2026-08-17（高面数模型与 CPU、GPU 蒙皮）

- 加入 CPU 蒙皮和 GPU 骨骼蒙皮路径，修复高面数模型加载问题。
- 区分世界绘制与 GUI 预览，校验相机和模型变换，减少预览异常与模型拉伸。
- 扩展贴图解码。WebP 和 AVIF 需要运行环境提供对应的 ImageStream 解码器。
- [相对 1.0.0 发布包对应提交的改动](https://github.com/HSZK2017/ysm_geo_compat/compare/c3a68be...325b61a)

## 1.0.0 — 2026-08-10（独立的女仆 GEO 转换）

- 从主模组拆出女仆 GEO 转换，读取 `tlm_custom_pack` 目录和模组内置的女仆清单，支持额外贴图和 Gecko 模型。
- 优先保留 EFTLM 已适配的网格，将使用 YSM 模型的女仆交给 YSM_EpicFight_Compat，减少同一实体被多次接管的问题。
- 发布包移除了玩家渲染和 YSM 二进制包解析等代码。

## 早期标签与开发版本

- [`V1.0.0`](https://github.com/HSZK2017/ysm_geo_compat/releases/tag/V1.0.0) 的标签指向 [`a1f6591`](https://github.com/HSZK2017/ysm_geo_compat/commit/a1f6591e7696eb13a51987460f0f5311b2f259b5)。发布页的 1.0.0 JAR 与 [`c3a68be`](https://github.com/HSZK2017/ysm_geo_compat/commit/c3a68bea930548120f0020d1a7cc8356eb2902c9) 中存放的同名文件 SHA-256 完全相同。查阅该发布包的源码请参考后者，GitHub 自动提供的源码压缩包对应前者。
- `V1.10`（[`84dba45`](https://github.com/HSZK2017/ysm_geo_compat/commit/84dba45ba2c8ae3f38757724c010cf962fd01b98)）和 `v1.1.1`（[`c3a68be`](https://github.com/HSZK2017/ysm_geo_compat/commit/c3a68bea930548120f0020d1a7cc8356eb2902c9)）是早期标签，两处的 `mod_version` 均为 `1.0.0`。正式 1.1.1 对应无前缀标签 [`1.1.1`](https://github.com/HSZK2017/ysm_geo_compat/releases/tag/1.1.1)。
- 1.0.1（[`0630fab`](https://github.com/HSZK2017/ysm_geo_compat/commit/0630fab82830d49e778964d98727f4a0b7cd8fd6)，CPU 与 GPU 蒙皮）和 1.0.3（[`07e4dcf`](https://github.com/HSZK2017/ysm_geo_compat/commit/07e4dcf0904a93f80624ace9daff3689f593a642)，坐标一致性修复）在 Git 历史中有构建记录，未单独发布 GitHub Release。相关改动分别随 1.0.2 和 1.1.0 发布。
