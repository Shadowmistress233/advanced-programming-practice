::: {custom-style="Cover Eyebrow"}
中南大学 · 计算机科学与技术专业 · 高级程序设计实践
:::

::: {custom-style="Title"}
11组校园闲置互助流转平台
:::

::: {custom-style="Subtitle"}
Harness 开发提示词手册（Java SSM 框架版）
:::

::: {custom-style="Cover English"}
Campus Loop · Harness Development Prompt Handbook (Group 11)
:::

::: {custom-style="Cover Version"}
文档编号：04-01 ｜ 版本号：V1.0 ｜ 编制日期：2026 年 11 月 29 日
:::

| 项目 | 内容 |
| --- | --- |
| 文档名称 | 11组校园闲置互助流转平台_Harness开发提示词手册 |
| 项目名称 | 校园闲置互助流转平台（Campus Loop） |
| 所属小组 | 第 11 小组（蒋岳霖、陈春贤、邓屠政阳、易宸钰、黄子贤） |
| 专业与课程 | 计算机科学与技术专业 · 高级程序设计实践 |
| 配套文档 | 《03-01 需求开发概要设计说明书（V1.1）》《03-05 需求详细设计文档（V1.0）》 |
| 适用工具 | DeepSeek Harness（桌面版 / Web GUI / CLI，兼容 Windows 与 macOS） |
| 提示词数量 | 共 25 组（第 0 阶段 3 组 + 公共基础 4 组 + 15 个业务模块 + 联调交付 3 组） |
| 使用方式 | 一个模块一个会话：@引用设计文档 → 复制提示词 → 按清单验收 → 精准提交 |
| 编制日期 | 2026 年 11 月 29 日 |

::: {custom-style="Page Break"}
:::

# 一、使用说明

本手册由第 11 小组结合已定稿的《03-01 需求开发概要设计说明书（V1.1）》《03-05 需求详细设计文档（V1.0）》及课程参考模板编写，将 15 个业务模块、50 个 RESTful 接口、15 张数据表与 7 项核心安全/一致性约束转化为可直接发给 DeepSeek Harness 的标准化提示词，供全组 5 名成员按分工并行开发与验收。

## （一）这套提示词解决什么问题

如果直接向 AI 发送“帮我做一个校园闲置互助流转平台”，AI 往往会一次性生成大量未经约束的代码，出现包名不统一、接口路径跑偏、表字段对不上、跳过安全校验等问题。

本手册将实现过程拆分为 25 组按依赖顺序排列的原子任务：第 0 阶段搭好 `backend/` 工程骨架与 `backend/AGENTS.md` 编码守则，公共基础阶段冻结 15 张表、统一返回、4 位错误码与目录隔离，随后按第 11 小组模块依赖关系（DAG，推荐先稳定横切底座 10/14，再推进 01 → 02 → 03/07，最后接 05/06/12 等调用方）逐模块实现并按验收清单逐条核验。

## （二）怎么用：一轮对话，一个模块

1、新开一个会话只做当前认领的一个模块，避免超长对话导致 AI 遗忘前期约束。

2、发送提示词前，先显式 `@` 引用根目录 `AGENTS.md`、`backend/AGENTS.md`、`docs-md/03-设计/03-01 需求开发概要设计_V1.1.md`、对应章节的 `docs-md/03-设计/03-05 需求详细设计_V1.0.md` 及已生成的对应 Entity、Mapper、Controller。

3、先要求 Harness 用 5～8 行复述需求、允许修改的文件范围与边界，确认没有偏差再允许改代码。

4、对照本手册的“验收清单”逐条实测，全部通过后才算完成。

5、每个模块完成后让 Harness 输出三行小结（改动文件、新增接口、剩余事项）；待成员确认保存上传后，再按根目录 `AGENTS.md` 规范精准 `git add` 自己负责的文件并提交，严禁使用 `git add .`。

## （三）四条通用规则

1、说清“在哪做”：后端代码统一位于仓库根目录下的 `backend/`（与现有 `frontend/` 并列），使用相对路径，兼容 Windows 与 macOS 成员。

2、说清“别动什么”：不擅自新增依赖、不覆盖根目录团队协作 `AGENTS.md`、不修改他人认领模块的文件与已冻结的接口/表结构。

3、说清“怎么算做完”：给出明确的编译命令、接口返回码、数据库状态或页面操作验收条件。

4、小步提交：每通过一个模块的验收清单、待成员确认保存上传后再按根目录 `AGENTS.md` 规范精准 `git commit`，出现问题可一键回退。

## （四）提示词的四段结构

| 段落  | 作用               | 写法示例                                                               |
| --- | ---------------- | ------------------------------------------------------------------ |
| 上下文 | 说明工作目录、现状与依赖表    | 在 `backend/` 中，`item` 与 `item_image` 表已建好，根包为 `com.csu.campusloop` |
| 任务  | 将模块拆成 4～6 条可执行要求 | 1、`POST /api/items` 发布与编辑；2、图片校验与压缩；3、状态机；4、逻辑删除                   |
| 约束  | 划定边界，落实技术契约与安全红线 | 金额用 `BigDecimal`；状态只走 `changeStatus()`；禁止在 Controller 直接 update    |
| 验收  | 明确可观测的通过标准       | 发布后 `status=0`；审核通过后可见；逻辑删除后列表消失但数据库 `is_deleted=1`                |

## （五）11 组口径对齐说明（相对通用模板的核心修订）

为确保 Harness 生成的代码与本组已提交的设计文档 100% 一致，本手册相对课程通用模板明确锁定以下 7 项口径：

| 对齐项        | 通用模板原口径                                   | 11 组本手册锁定口径                                                                        |
| ---------- | ----------------------------------------- | ---------------------------------------------------------------------------------- |
| 工程目录与规范    | `D:\work\campus-loop` + 根目录新建 `AGENTS.md` | 相对路径 `backend/` + 编写 `backend/AGENTS.md`（不覆盖根目录团队协作 `AGENTS.md`）                   |
| Java 根包与类型 | `com.csu.loop`，未强调主键类型                    | 根包 `com.csu.campusloop`，主键统一 `INT` / `Integer`，金额统一 `decimal(10,2)` / `BigDecimal` |
| 数据表规模      | 12 张基础表                                   | 15 张表（12 张基础表 + `stat_daily`、`activity`、`activity_join`），仅保留 2 条物理外键               |
| 接口与错误码     | 非 RESTful 路径，`code=0/非0`                  | 50 个 `/api/...` RESTful 接口，成功 `code=0, msg="ok"`，失败采用 4 位分域错误码 `1001–5002`         |
| 密码与会话安全    | 密码暂用明文，未拦截停用旧会话                           | 密码全程 **BCrypt** 不可逆哈希；拦截器实时复核 `user.status`，停用账号旧会话即时失效（`1005`）                    |
| 核销、凭证与申诉   | 双方均可核销、模板未明确目录隔离与公开脱敏验真、未落申诉表             | 所有者出码/发起方核销角色隔离；`certificate/` 非静态流式下载 + 公开脱敏验真；积分申诉复用 `report` 表                  |
| 活动名额与模块序   | Redis Lua 为主，模块 05～09 顺序不同                | 活动名额以 MySQL 事务为唯一真源（Redis 仅前置预筛）；严格按立项书 01～15 编号与 5 人分工排序                          |

# 二、第 0 阶段：项目启动

本阶段只搭建 `backend/` 后端工程毛坯、确立 Java 编码守则并锁定依赖版本，不编写任何业务代码。

## （一）初始化工程骨架

**负责人：**蒋岳霖（A）统筹，陈春贤（B）协助核验。

**提示词**

> 在当前仓库的 `backend/` 目录下新建一个 Maven 项目（打包方式 `war`，`artifactId` 为 `campus-loop`），作为 11 组校园闲置互助流转平台的后端骨架。
>
> 要求：
>
> 1、技术栈固定为 Spring 6.2.11 + SpringMVC + MyBatis 3.5.19 + MySQL 5.7 + Redis 5.0，JDK 17，Tomcat 10.1.61；
>
> 2、根包 `com.csu.campusloop` 下建立 `controller` / `service` / `mapper` / `entity` / `vo` / `dto` / `config` / `util` / `interceptor` / `aspect` / `task` 目录；
>
> 3、生成 `web.xml`、`spring-context.xml`、`springmvc.xml`、`mybatis-config.xml`、`jdbc.properties`、`redis.properties`，所有配置写中文注释说明用途；
>
> 4、仅保留一个工程探针接口 `GET /api/health`（独立于 50 个业务接口清单之外），返回 `{"code":0,"msg":"ok","data":"up"}`，不写业务类；
>
> 5、统一约定 Tomcat 部署 Context Path 为 `/campus-loop`（在 JSP、二维码验真链接与自测脚本中保持一致），并在回复中给出 Windows 与 macOS 通用的构建、部署与启动验证步骤。
>
> 约束：不使用 Spring Boot；不修改仓库根目录已有文件与 `frontend/`；配置中的路径与密码采用占位符并在注释中说明。
>
> 验收：`mvn clean package` 成功生成 WAR 包，部署至 Tomcat 10.1.61 后访问 `GET /api/health` 返回 `{"code":0,"msg":"ok","data":"up"}`。

## （二）编写后端编码约定（backend/AGENTS.md）

仓库根目录已有团队文档与 Git 协作规范 `AGENTS.md`，为避免冲突，Java 代码层的编码守则单独写在 `backend/AGENTS.md` 中，供进入 `backend/` 开发时由 Harness 自动读取。

**提示词**

> 在 `backend/` 目录下创建 `backend/AGENTS.md`（60 行以内），写清 11 组后端 Java 编码约定，不要修改仓库根目录现有的 `AGENTS.md`。
>
> 需要包含：
>
> 1、根包 `com.csu.campusloop`，主键与业务 ID 统一 `Integer`，金额统一 `BigDecimal`（禁用 `double`/`float`）；
>
> 2、Controller 只做参数校验、鉴权提取与结果封装，业务逻辑全部写在 Service；
>
> 3、JSON 接口以及文件流接口在响应提交前的业务失败统一返回 HTTP 200 + `Result<T>{code,msg,data}`（成功 `code=0,msg="ok"`，失败采用 4 位分域错误码 `1001–5002`，由 `@RestControllerAdvice` 统一处理）；核销二维码 PNG、凭证 PDF、看板 Excel 三个文件流接口成功时直接输出对应二进制流，流已提交后出错则终止输出并记录日志；
>
> 4、MyBatis XML 参数一律使用 `#{}`，禁止 `${}`，动态排序字段必须经过服务端白名单映射，禁止 `select *`；
>
> 5、跨表写操作与成对锁单/解锁必须加 `@Transactional(rollbackFor = Exception.class)`；
>
> 6、密码统一使用 BCrypt，日志与接口响应严禁输出密码字段；
>
> 7、修改任何模块前必须先读取对应的 Entity、Mapper XML、Service 与《03-01 需求开发概要设计_V1.1.md》接口表。
>
> 验收：`backend/AGENTS.md` 行数不超过 60 行，且与根目录 `AGENTS.md` 契约无冲突。

## （三）锁定依赖版本

**提示词**

> 在 `backend/pom.xml` 中补齐并锁定 11 组全部依赖版本，每个依赖加一行注释说明用途。
>
> 需要的依赖：
>
> 1、Spring 框架：`spring-context` / `spring-webmvc` / `spring-jdbc` / `spring-aspects` `6.2.11`；
>
> 2、Servlet 与 JSP：`jakarta.servlet-api` `6.0.0`（`provided`）、`jakarta.servlet.jsp.jstl-api` `3.0.0`、`glassfish` JSTL 实现 `3.0.1`；
>
> 3、持久层与连接池：`mybatis` `3.5.19`、`mybatis-spring` `3.0.6`、`mysql-connector-j` `8.0.33`、`druid` `1.2.23`、`pagehelper` `5.3.3`；
>
> 4、JSON、安全与校验：`jackson-databind` `2.17.3`、`jbcrypt` `0.4`（BCrypt 哈希，不引入完整 Spring Security）、`jakarta.validation-api` `3.0.2` + `hibernate-validator` `8.0.1.Final`；
>
> 5、业务工具与缓存：`jedis` `5.2.0`、`thumbnailator` `0.4.20`、`poi-ooxml` `5.2.5`、`itextpdf` `5.5.13` + `itext-asian` `5.2.0`、`zxing` (`core` + `javase` `3.5.3`)；
>
> 6、日志、测试与构建插件：`slf4j-api` `2.0.16` + `logback-classic` `1.5.12`、`junit` `4.13.2`，并在 `<build>` 中锁定 `maven-compiler-plugin` `3.13.0`（JDK 17 / UTF-8）与 `maven-war-plugin` `3.4.0`。
>
> 约束：不引入 Lombok（手写 getter/setter 便于排错与答辩讲解）；不引入 Spring Boot starter；JDK 17 编译无报错。
>
> 验收：`mvn dependency:tree` 无严重冲突，`mvn test-compile` 通过。

# 三、公共基础模块

这四组提示词负责打好 15 张表、公共组件、受保护目录与统一界面骨架。地基定型后，全组 5 人即可按模块分工并行推进。

## （一）建库建表与初始化数据

**负责人：**陈春贤（B）。

**提示词**

> 在 `backend/sql/` 下编写 MySQL 5.7 建表脚本 `schema.sql` 与初始化脚本 `data.sql`，严格对照 `@docs-md/03-设计/03-01 需求开发概要设计_V1.1.md` 第五章与 `@docs-md/03-设计/03-05 需求详细设计_V1.0.md` 第五章 DDL，创建数据库 `campus_loop`（`utf8mb4`、InnoDB）及全部 15 张表：
>
> `user`、`category`、`item`、`item_image`、`skill`、`exchange_order`、`donation`、`credit_log`、`review`、`notify`、`report`、`oper_log`、`stat_daily`、`activity`、`activity_join`。
>
> 要求：
>
> 1、全部主键使用 `int NOT NULL AUTO_INCREMENT`，金额使用 `decimal(10,2)`，状态字段使用 `tinyint` 并在注释中列全取值，`item` 与 `activity` 含 `is_deleted` 逻辑删除字段；
>
> 2、索引严格对齐 DDD 第五章 DDL：包含 7 个唯一索引（`uk_username`、`uk_order_no`、`uk_certificate_no`、`uk_order_from`、`uk_date_campus`、`uk_activity_user`、`uk_join_no`）、5 个组合索引（`idx_cate_status`、`idx_campus_status`、`idx_item_status`、`idx_notify_user`、`idx_activity_time`）以及全部 13 个普通索引（`idx_role`、`idx_parent`、`idx_owner`、`idx_item`、`idx_skill_user`、`idx_skill_name`、`idx_from_user`、`idx_to_user`、`idx_donation_item`、`idx_donation_club`、`idx_credit_user`、`idx_review_to`、`idx_report_status`）与 `idx_log_time`；
>
> 3、物理外键仅保留 `fk_item_owner` 与 `fk_image_item`（`ON DELETE CASCADE`），其余表使用逻辑关联；
>
> 4、`data.sql` 对 `user`、`category` 及预置测试记录显式指定稳定主键 ID 并使用 `INSERT ... ON DUPLICATE KEY UPDATE` 保证重跑幂等（不插重复分类），初始化 3 类预置已认证账号（`admin`、`club01`、`club02`、`student01`、`student02`，密码统一为 `123456` 的真实 BCrypt 哈希密文）与 6 个一级物品分类；校内自提点（4 个）与积分规则（6 条）不在数据库另建第 16 张表，而是写入应用默认配置（并支持容器外覆盖文件持久化，见模块 12）。
>
> 约束：严格兼容 MySQL 5.7.17 语法（不使用 MySQL 8 专属特性）；`data.sql` 中严禁出现明文密码。
>
> 验收：重复执行两遍 `schema.sql` 与 `data.sql` 不报错且记录数不翻倍；逐表比对 `SHOW CREATE TABLE` 确认 15 张表、字段默认值、全部索引与 2 条外键与 DDD 第五章完全一致，`user.password` 均以 `$2a$` 开头。

## （二）实体、Mapper、统一返回与错误码

**负责人：**陈春贤（B）+ 蒋岳霖（A）。

**提示词**

> 在 `backend/` 中为全部 15 张表生成 Entity、Mapper 接口与 MyBatis XML 映射，并实现统一响应、4 位分域错误码与全局异常处理。
>
> 要求：
>
> 1、Entity 位于 `com.csu.campusloop.entity`，主键与外键 ID 统一 `Integer`，金额统一 `BigDecimal`，时间统一 `LocalDateTime`（或 `Date` 统一格式化 `yyyy-MM-dd HH:mm:ss`），手写 getter/setter/toString；
>
> 2、Mapper XML 显式声明 `<resultMap>`，所有查询列出明确字段，禁止 `select *`，参数统一用 `#{}`；
>
> 3、实现 `Result<T>{code, msg, data}` 与 `ErrorCode` 枚举，完整收录 **24 个标准响应码**（1 个成功码 `0` + 23 个失败码：`1001–1005` 认证鉴权、`2001–2004` 物品、`2101–2104` 流转核销、`2201–2203` 技能捐赠、`2301–2303` 信用密码、`2401–2402` 活动、`5001–5002` 系统与依赖）；
>
> 4、实现 `BusinessException` 与 `@RestControllerAdvice` 全局异常处理器，区分参数校验异常（`1001`）、业务异常与系统兜底异常（`5001`）；
>
> 5、封装分页参数提取（默认 `page=1`、`pageSize=12`，最大 `50`），集成 PageHelper 返回 `PageInfo<T>`。
>
> 约束：Entity 不包含业务逻辑；错误码号段严格与《03-01 需求开发概要设计_V1.1.md》第四章一致；异常验证端点放在 `src/test/` 测试源码中，不留在正式 WAR 路由里。
>
> 验收：在测试源码中验证成功（`0`）、参数错误（`1001`）、业务异常（`2101`）与未知异常（`5001`），HTTP 状态码均为 200 且 JSON 结构一致。

## （三）文件上传与受保护凭证存储

**负责人：**蒋岳霖（A）+ 邓屠政阳（C）。

**提示词**

> 在 `backend/` 中实现通用图片上传与受保护凭证文件存储工具，严格落实应用外部目录隔离规范。
>
> 要求：
>
> 1、提供图片上传工具类 `FileStorageUtil`：仅允许 `jpg`、`jpeg`、`png`、`webp`（同时校验扩展名与文件魔数/MIME），单张 ≤ 2MB，超限或格式不符抛 `2001`；
>
> 2、使用 Thumbnailator 将图片等比压缩至宽 ≤ 1200px，并生成宽 300px 缩略图，保存至外部配置的 `upload/{yyyyMM}/{uuid}.jpg`（仅 `upload/` 目录配置 Tomcat 静态只读映射）；
>
> 3、批量上传任一张失败时，立即回滚清理本次已落盘文件，避免产生孤儿图片；
>
> 4、单独配置非静态暴露目录 `certificate/` 用于存放电子捐赠凭证 PDF，严禁映射到 Web 静态路径；凭证文件名须按正则校验 `certificateNo` 格式，路径归一化（`Path.normalize()`）后严格核对仍位于 `certificate/` 根目录内，生成时先写临时文件再原子替换。
>
> 约束：上传目录与凭证目录均通过配置文件注入，兼容 Windows 与 macOS 路径分隔符；均禁用脚本执行权限；需用真实 WebP 样本实测解码与压缩可用性。
>
> 验收：上传 3MB 图片或伪装 `.exe` 被拦截返回 `2001`；上传 1.2MB PNG 成功生成原图与缩略图；直接通过静态 URL 访问 `certificate/` 下文件返回 404。

## （四）前端页面骨架

**负责人：**易宸钰（D）。

**提示词**

> 在 `backend/src/main/webapp/` 下搭建 JSP + Bootstrap 5 + ECharts 公共页面骨架，严格对齐 11 组 20 页 UI 设计规范（`[UI-01]`～`[UI-20]`）。
>
> 要求：
>
> 1、视觉基线：学院风深靛蓝主色（`#303E82`）、暖米纸感画布（`#F8F7F3`）、`MiSans` 字体、1440×900 桌面主视口（内容区 1240px，兼容 1366×768），配置 6 类语义色 CSS 变量（循环绿 `#0F8A6A`、寄售蓝 `#3B82F6`、公益紫 `#7C3AED`、琥珀 `#F59E0B`、危险红 `#EF4444`、正文墨 `#111827`）；
>
> 2、抽离 `WEB-INF/views/common/header.jsp`（5 入口导航、信用分徽章、未读消息红点、头像下拉）、`footer.jsp` 与通用弹窗/Toast 组件；
>
> 3、按 Session 中的 `role` 动态隐藏不属于当前角色的导航入口（学生不可见审核台与社团捐赠台）；
>
> 4、封装统一 `api.js`（Ajax 请求器）：自动识别 `code === 1002` 或 `1005` 时提示并跳转登录页，统一处理加载态、空态、失败重试与写操作二次确认弹窗。
>
> 约束：所有列表数据通过 `/api/**` 异步拉取 JSON 渲染，不整页刷新；JSP 输出文本统一做 HTML 转义防 XSS。
>
> 验收：打开任意两个业务页，顶部导航、主题色与字体一致；模拟接口返回 `1002` 或 `1005` 时前端能自动弹提示并跳转登录页。

# 四、核心业务模块

以下 15 组提示词严格按照 11 组《01-01 项目立项书（V1.1）》与《03-01 需求开发概要设计说明书（V1.1）》的 **01～15 编号顺序**及 **5 人认领分工**组织，每组均包含目标、提示词、验收清单与常见坑。其中模块 11（数据看板）与模块 15（换物集市）属于立项书 Plan B 可优先暂缓模块，建议先打通其余 13 个核心模块后再推进。

## （一）用户登录与权限控制（模块 01 · 蒋岳霖）

**目标：**三角色 BCrypt 登录、会话保持、停用账号旧会话即时失效、按角色与认证状态拦截。

**提示词**

> 在 `backend/` 中实现模块 01（用户登录与权限控制）。
>
> 涉及表：`user`（`id`、`username`、`password`、`real_name`、`role`、`campus`、`credit_score`、`auth_status`、`status`）。
>
> 要求：
>
> 1、`POST /api/auth/login`：校验参数长度（`username` 3～30 位、`password` 6～20 位，参数不合规返 `1001`）并做登录失败次数限流（基于 Redis 失败计数，降级不阻断）；按 DDD 顺序先校验账号存在、BCrypt 密码及（若传入 `role` 时）角色一致性（任一不符统一返 `1004`），再校验 `user.status == 0` 返 `1005`（账号已停用）；登录成功后轮换 Session ID（防会话固定），写入 `userId`、`username`、`role`、`campus`、`authStatus` 并返回角色对应 `redirect`（`admin -> /admin/audit`、`club -> /club/donations`、`student -> /index`）；
>
> 2、`POST /api/auth/logout`：销毁当前 HttpSession 并返回 `code=0`（未认证账号亦允许正常退出）；
>
> 3、新增 `LoginInterceptor` 按精确的“HTTP 方法 + 路由模板”放行公开路径：`GET /api/health`、`POST /api/auth/login`、`GET /api/items`、`GET /api/items/{id}`、`GET /api/categories/tree`、`GET /api/recommendations`、`GET /api/skills`、`GET /api/reviews`、`GET /api/activities`、`GET /api/activities/{id}`、`GET /api/donations/verify`、`/static/**`、`/upload/**`；其余 `/api/**` 与受保护页面一律拦截；
>
> 4、**停用账号旧会话即时失效**：拦截器对受保护请求除校验 Session 外，按主键实时查询 `user.status`，若为 `0` 则立即 `session.invalidate()` 并返回 `1005`；
>
> 5、**校园认证、角色与同源校验**：未认证用户（`auth_status != 1`）允许执行退出、消息标已读、修改个人资料与修改密码四项自服务操作，但发起业务写操作（发帖/交易/技能/快捐/评价/申诉/举报/活动报名）由各 Service 入口统一返回 `1003`；支持 `@RequireRole` 校验 `admin` / `club` / `student`（越权返 `1003`）；对会话型 `POST` 写操作校验 `Origin`/`Referer` 同源防 CSRF。
>
> 约束：不引入完整 Spring Security 框架；响应 JSON 与日志中严禁出现 `password` 字段；登录与退出加 `@OperLog` 注解。
>
> 验收：三类预置账号登录跳转正确且 Session ID 已刷新；匿名可访问 `GET /api/activities/{id}` 但匿名写请求返 `1002`；跨源写请求被拒；管理员停用已登录学生账号后，该学生下一次请求立即返 `1005` 且旧会话销毁。

**验收清单**

1、`admin`、`club01`、`student01` 登录均通过 BCrypt 校验并跳至各自首页

2、管理员将 `student01` 置为 `status=0` 后，不退出直接调用 `/api/users/me` 立即返回 `1005`

3、Ajax 请求未登录时返回 JSON `{code:1002}` 而非 302 跳转 HTML

**常见坑：**只在登录时校验 `user.status`，未在拦截器实时复核，导致被封账号持旧 Cookie 继续发帖。

## （二）闲置物品发布与管理（模块 02 · 蒋岳霖）

**目标：**多图发布/编辑、价格与信用分校验、严格状态机流转、逻辑删除与详情展示。

**提示词**

> 在 `backend/` 中实现模块 02（闲置物品发布与管理）。
>
> 涉及表：`item`、`item_image`、`category`、`user`。
>
> 要求：
>
> 1、`POST /api/items`（支持发布与编辑，`itemId` 为空即发布，非空即编辑本人非锁定物品）：接收标题（4～40 字）、分类、成色、流转方式（`exchange`/`consign`）、期望物品/价格、校区、面交点、描述（≤500 字）与 1～5 张图片；
>
> 2、业务校验：标题与描述敏感词过滤；`consign` 模式价格 `BigDecimal > 0` 且 ≤ 同分类在售均价 3 倍（无样本时上限 50,000 元，超限返 `2002`）；同一账号待审+在售总数（`status IN (0, 1) AND is_deleted = 0`）上限 10 件（超限返 `2003`）；信用分 `< 40` 在 7 天观察期内禁止发布、`40～59` 限制待审+在售最多 3 件（受限返 `2004`）；
>
> 3、状态机统一收口到 `ItemService.changeStatus(itemId, expectedStatus, targetStatus)`：`0` 待审核 → `1` 在售 → `2` 锁定 → `3` 已完成，`0`/`1` 可下架为 `4`，`4` 编辑重提回 `0`；非法流转或编辑/删除 `status=2` 锁定物品返回 `2102`；
>
> 4、`POST /api/items/{id}/state`：仅本人可操作，`action=offShelf` 置 `4`，`action=delete` 执行逻辑删除 `is_deleted=1`；
>
> 5、`GET /api/items/mine`（分页 12 条，支持按状态筛选）与 `GET /api/items/{id}`（返回详情、多图与卖家信用，异步累加 `view_count`）。
>
> 约束：价格全程 `BigDecimal`；图片调用公共 `FileStorageUtil`；写操作加 `@Transactional` 与 `@OperLog`。
>
> 验收：发布后 `status=0` 不出现在首页；超过 5 张图返 `2001`、价格异常返 `2002`；锁定态物品编辑/删除返 `2102`；逻辑删除后列表不可见但库中 `is_deleted=1`。

**验收清单**

1、上传 6 张图返回 `2001`，上传 1～5 张合规图首图自动设为 `cover_url`

2、寄售价格为 0 或高于同类均价 3 倍返回 `2002`

3、锁定态（`status=2`）物品执行下架或删除均返回 `2102`

**常见坑：**直接 `UPDATE item SET status = ?` 绕过状态机，或未校验归属导致他人可下架别人的物品。

## （三）双模式流转（模块 03 · 陈春贤）

**目标：**统一流转单承载以物易物与低价寄售、防超卖条件锁单、成对解锁与三段超时防锁死。

**提示词**

> 在 `backend/` 中实现模块 03（双模式流转：物品交换 + 低价寄售）。
>
> 涉及表：`exchange_order`、`item`。
>
> 要求：
>
> 1、`POST /api/orders`：禁止向本人下单（返 `2102`）；寄售模式仅锁目标物品，交换模式必须传入 `offerItemId`（须属于发起人且 `status=1`）并按物品 ID 升序依次执行 `UPDATE item SET status = 2 WHERE id = ? AND status = 1` 防死锁，任一影响行数为 0 立即回滚返回 `2101`；
>
> 2、订单号格式 `CL + yyyyMMdd + 6 位流水/随机`，由唯一索引 `uk_order_no` 兜底；
>
> 3、`POST /api/orders/{id}/confirm`（仅目标物品所有者 `to_user_id` 可调用）：`order_status` 由 `0` 置 `1` 并写入 `confirm_time`；
>
> 4、`POST /api/orders/{id}/cancel`（双方均可调用，`closeReason` 必填）：仅 `0`/`1`/`2` 状态可取消，置 `4` 已取消并在同一事务内成对解锁双方物品回 `1`；
>
> 5、`GET /api/orders/mine`（按 `roleType` 与 `orderStatus` 分页）与 `GET /api/orders/{id}`（仅双方可见，越权返 `1003`）；
>
> 6、三段超时巡检定时任务（本模块实现前两段，第三段由模块 05 承接）：`0` 待确认超 `create_time + 24h` 未接单、`1` 已确认超 `confirm_time + 48h` 未预约，均在同一事务内通过带状态与时间条件的 `UPDATE` 置 `4` 已取消，仅条件更新胜出者（影响行数=1）执行无责成对解锁物品回 `1`，事务提交后发站内通知（单笔失败不影响其他订单，下次巡检自动重试）。
>
> 约束：锁定、确认、取消必须带状态前置条件更新，禁止在 Controller 写状态变更；不接入任何线上支付逻辑。
>
> 验收：20 线程并发抢同一物品仅 1 单成功、其余返回 `2101`；交换模式取消或超时后两件物品同步恢复 `status=1`。

**验收清单**

1、并发下单同一物品无重复流转单生成

2、交换模式取消后，目标物品与 `offerItemId` 两件物品同时解锁回 `1`

3、把 `create_time` 调到 25 小时前（`status=0`）或 `confirm_time` 调到 49 小时前（`status=1`），跑定时任务后自动关单且不扣分

**常见坑：**交换模式锁定两件物品时不按 ID 排序，并发互相交换时触发 MySQL 死锁；或取消时漏解锁 `offer_item_id`。

## （四）技能交换板块（模块 04 · 陈春贤）

**目标：**两类技能发布、同类上限控制、标签归一化互补匹配与线下互换邀约。

**提示词**

> 在 `backend/` 中实现模块 04（技能交换板块）。
>
> 涉及表：`skill`、`user`。
>
> 要求：
>
> 1、`POST /api/skills`：支持发布、编辑与关闭（`status=0`）；`skill_type` 区分 `1` 我能提供、`2` 我需要；同一用户同类有效记录（`status=1`）最多 3 条，超限返回 `2201`；
>
> 2、`GET /api/skills`：支持按 `keyword`、`skillType`、`level` 筛选并分页（12 条/页），仅查有效记录；
>
> 3、`GET /api/skills/{id}`：展示技能详情与发布人信用；已关闭技能被邀约返回 `2102`；比对当前登录用户与发布者的双向技能名（先去空格、全角转半角、忽略大小写），若对方“能提供”命中我“需要”或反向命中，标记 `highlyComplementary=true`；
>
> 4、`POST /api/skills/{id}/invites`：禁止邀约本人（返 `2202`），校验技能有效后调用模块 10 通知服务向对方发送互换邀约消息，返回 `inviteSent=true`。
>
> 约束：严格遵守 V1.1 边界——技能交换仅做线上撮合与通知，双方线下沟通完成互换，**不生成物品流转单，不进入线上核销与积分体系**。
>
> 验收：同一用户发第 4 条同类有效技能返回 `2201`；A 提供“Java 辅导”/需要“吉他”，B 提供“吉他”/需要“java辅导”，详情页准确标记“高度互补”；发起邀约后对方收到站内通知。

**验收清单**

1、同类技能达到 3 条后再发布返回 `2201`，关闭 1 条后可继续发布

2、邀约本人技能返回 `2202`，邀约已关闭技能返回 `2102`

3、技能名带空格或全角字符仍能准确命中“高度互补”

**常见坑：**误将技能交换接入 `exchange_order` 或自动加积分，违背 11 组概要设计边界。

## （五）预约面交与扫码核销（模块 05 · 陈春贤）

**目标：**校内自提点预约、角色隔离的一次性二维码核销、幂等完成与超时违约定时任务。

**提示词**

> 在 `backend/` 中实现模块 05（预约面交与扫码核销）。
>
> 涉及表：`exchange_order`、`item`。
>
> 要求：
>
> 1、`POST /api/orders/{id}/appointment`（双方均可调用，要求 `order_status=1`）：校验 `appointTime` 位于未来且在 09:00–21:00 半小时档内、`appointPlace` 属于预设校内自提点；更新 `order_status=2` 并生成绑定该订单与指定核销人（`from_user_id`）的 **8 位一次性核销码 `verify_code`**（格式对齐 DDD，避免与 UUID 混用）；**接口响应严禁明文返回 `verify_code`**；
>
> 2、`GET /api/orders/{id}/qrcode`（**仅限物品所有者 `to_user_id`**，发起方或他人调用返回 `1003`）：校验 `order_status=2` 且未超预约时间 24 小时（已超时按 DDD 返回 `2104`），校验通过后用 ZXing 直接输出 `image/png` 二维码流（不包 `Result<T>`）；
>
> 3、`POST /api/orders/{id}/verify`（**仅限流转发起方 `from_user_id`**，物品所有者调用返回 `1003`）：按 DDD 顺序先校验时效（已超 `appoint_time + 24h` 优先返 `2104`），再校验待面交态下 `verifyCode` 一致性（码无效返 `2103`），随后在同一事务内执行带时间边界的条件更新 `UPDATE exchange_order SET order_status = 3, finish_time = NOW() WHERE id = ? AND order_status = 2 AND NOW() <= DATE_ADD(appoint_time, INTERVAL 24 HOUR)`；影响行数为 0 时重查订单区分超时（`2104`）与重复/非法状态（`2102`）；仅成功迁移者在同一事务内将关联物品（交换模式两件）置 `3` 已完成、单向调用模块 07 为双方各加 `+5` 分，事务提交后调用模块 10 发评价提醒；
>
> 4、超时违约定时任务（每小时扫描一次）：扫描 `order_status=2` 且 `NOW() > DATE_ADD(appoint_time, INTERVAL 24 HOUR)` 的订单，单笔独立事务内通过条件更新 `WHERE id = ? AND order_status = 2 AND NOW() > DATE_ADD(appoint_time, INTERVAL 24 HOUR)` 置 `5` 已违约；仅条件更新胜出者（影响行数=1）在同一事务内成对解锁物品回 `1` 并单向调用模块 07 默认扣发起方 `-10` 分（`reason_type='timeout'`，说明支持单次申诉），事务提交后发送通知，异常失败可由下次巡检幂等重试。
>
> 约束：严格隔离“所有者出码 / 发起方核销”权限，杜绝任一方独自核销；核销截止边界必须落在 SQL 条件中防止与巡检任务并发竞态；核销加 `@OperLog`。
>
> 验收：所有者调 `verify` 返 `1003`，发起方调 `qrcode` 返 `1003`；恰满 24h 与超时 1 分钟边界、核销与超时巡检并发均无脏状态；正常核销后重复提交返 `2102` 且只加一次分；超时任务跑两遍仅扣一次分。

**验收清单**

1、预约响应体中不包含 `verifyCode` 明文

2、角色隔离越权测试（所有者核销、发起方取码）均返回 `1003`

3、超时 25 小时的订单执行两次定时任务，状态为 `5`、双方物品回 `1`、积分仅扣一次 `-10`

**常见坑：**核销未校验 `from_user_id` 导致卖家独自扫自己的码完成交易；或定时任务无 `WHERE order_status = 2` 导致重复扣分。

## （六）闲置快捐通道（模块 06 · 邓屠政阳）

**目标：**快捐申请、社团数据隔离审核、非静态受保护 PDF 凭证流式下载与公开脱敏验真。

**提示词**

> 在 `backend/` 中实现模块 06（闲置快捐通道）。
>
> 涉及表：`donation`、`item`、`user`。
>
> 要求：
>
> 1、`POST /api/donations`（学生）：校验目标物品归属本人且 `status=1`（否则返 `2203`），校验 `clubId` 为有效社团账号；条件更新物品为 `status=2` 锁定（失败返 `2101`），写入 `donation`（`audit_status=0`）并通知社团；
>
> 2、`GET /api/donations`：社团账号仅允许查询 `club_id = session.userId` 的记录（传其他 `clubId` 返回 `1003`），学生仅查本人捐赠，管理员可查全部，分页 12 条；
>
> 3、`POST /api/donations/{id}/audit`（仅接收本社团，越权返 `1003`）：以条件更新 `WHERE id = ? AND audit_status = 0` 保证幂等（影响行数为 0 返 `2102`）；通过时仅赢家将物品置 `3` 已完成、生成唯一 `certificate_no`（`CLD + yyyyMM + 8位随机`）并调用模块 07 加分 `+5`（`donation`），**事务提交后再渲染**带中文字体与公开验真 URL 二维码（指向 `GET /api/donations/verify?certificateNo=...`）的 PDF，通过临时文件原子落盘至非静态目录 `certificate/`；驳回时 `auditRemark` 必填（为空返 `1001`），置 `audit_status=2` 并解锁物品回 `1`；
>
> 4、`GET /api/donations/{id}/certificate`（**仅捐赠人本人与接收社团**，无会话返 `1002`，第三方/跨社团返 `1003`）：先校验已通过并确保文件就绪（若尚未生成则即时补生成，失败在写响应头前返回 HTTP 200 + `Result(5002)`，不回滚已通过的审核记录），就绪后再写入 `Content-Type: application/pdf` 并从 `certificate/` 流式输出；
>
> 5、`GET /api/donations/verify`（**公开免登录**）：仅查询 `audit_status = 1` 的通过记录，无效返回 `2102`，有效仅返回最小脱敏字段（`certificateNo`、`itemTitle`、`clubName`、`donorMasked` 如“林**”、`auditTime`、`valid=true`），不暴露学号、完整姓名与本地路径。
>
> 约束：iText 必须注册中文字体（`STSong-Light` + `UniGB-UCS2-H` 或内嵌 TTF）；PDF 渲染异常不得回滚审核事务；审核加 `@OperLog`。
>
> 验收：社团 A 查/审社团 B 数据返回 `1003`；审核通过后下载 PDF 中文与二维码正常；扫码调用公开验真接口仅见脱敏信息。

**验收清单**

1、社团数据隔离：跨社团查询、审核、下载凭证均返回 `1003`

2、PDF 凭证无中文乱码/方框，且无法通过静态 URL 直接访问

3、模拟 PDF 生成失败时，捐赠审核状态仍正常落库，重试下载可补生成

**常见坑：**把 PDF 放在 `webapp/` 静态目录下导致任何人猜文件名即可下载；或 PDF 生成报错把整个审核事务回滚。

## （七）诚信积分与履约评价（模块 07 · 邓屠政阳）

**目标：**配置化原子加减分、四档等级约束、7 天防重互评与复用 `report` 表的积分申诉。

**提示词**

> 在 `backend/` 中实现模块 07（诚信积分与履约评价）。
>
> 涉及表：`credit_log`、`review`、`user`、`exchange_order`、`report`。
>
> 要求：
>
> 1、提供公共服务 `CreditService.adjustCredit(userId, reasonType, refId, remark)`：从规则字典读取分值（`publish +2`、`finish +5`、`good_review +3`、`donation +5`、`no_show/timeout -10`、`report_valid -15`、`appeal_refund` 按原扣分回补）；
>
> 2、在同一事务内对 `user` 行加 `SELECT ... FOR UPDATE` 锁后计算本次实际增减分（扣分最低托底 0 分并计算**实际扣减分值**），再执行更新并同步插入 `credit_log`（确保扣分流水与实际扣分严格一致；严禁无锁先查后算）；
>
> 3、信用等级计算：`≥ 90` 优秀、`75～89` 良好、`60～74` 一般、`< 60` 受限（`40～59` 限制待审+在售最多 3 件；`< 40` 进入 7 天暂停发布观察期，按触发跌破 40 分的最近一条扣分流水时间起算）；
>
> 4、`GET /api/credits/logs`：分页返回本人积分流水，并匹配 `report` 表返回每条扣分记录对应的申诉状态（未申诉/待复核/已通过/已驳回）；
>
> 5、履约评价双接口：`POST /api/reviews`（仅限 `order_status=3` 且完成 7 天内的订单参与双方，超期返 `2302`，靠 `uk_order_from` 防重返 `2301`，好评 `score >= 4` 触发 `+3` 分但同对用户 **7 天内**高频互评不重复加分）；`GET /api/reviews`（公开接口，按 `userId` 分页查询收到的评价及标签统计 `tagStats`）；
>
> 6、`POST /api/credits/appeals`：在事务内先对目标 `credit_log` 行加 `SELECT ... FOR UPDATE` 锁，校验归属本人且实扣分 `< 0`、尚未存在对应申诉单（重复或并发申诉返 `2102`），按 DDD 固定前缀格式写入 `report` 表（`report_type='积分申诉'`、`item_id=NULL`、`report_content` 记录 `creditLogId` 与申诉理由）。
>
> 约束：模块 07 只读 `exchange_order`，不反向依赖模块 05；所有积分变动必须有 `credit_log` 可追溯。
>
> 验收：并发完成两单积分精准 `+10`；重复评价返 `2301`；验证“原有 3 分、规则扣 10、实扣 3、两次并发申诉只建一单且复核通过后仅回补 3 分”。

**验收清单**

1、并发触发两次 `+5` 分变动，最终增加 `+10` 且有两条独立 `credit_log`

2、同一订单重复评价被 `uk_order_from` 拦截返回 `2301`，超 7 天返回 `2302`

3、每条扣分记录仅允许申诉一次，写入 `report` 表且无第 16 张表新增

**常见坑：**用 Java 读出 `creditScore` 加减后再 `update` 导致并发丢更新；或忘了给 `credit_score` 做最低 0 分托底。

## （八）物品检索与筛选（模块 08 · 易宸钰）

**目标：**多条件组合筛选、白名单排序、组合索引命中、热门词记录与空结果兜底。

**提示词**

> 在 `backend/` 中实现模块 08（物品检索与筛选）。
>
> 涉及表：`item`、`category`。
>
> 要求：
>
> 1、`GET /api/items`：支持 `keyword`（标题/描述/分类名模糊）、`categoryId`（含子分类）、`conditionLevel`、`campus`、`tradeMode`、`minPrice`、`maxPrice` 任意组合筛选；固定过滤 `status = 1 AND is_deleted = 0`；
>
> 2、排序参数 `sort` 仅允许白名单映射：`latest`（`create_time DESC, id DESC`）、`hot`（`view_count DESC, id DESC`）、`price_asc`（`price ASC, id DESC`）、`price_desc`（`price DESC, id DESC`），非法值默认 `latest`；
>
> 3、使用 PageHelper 分页（默认每页 12 条，最大 50 条），排序加 `id DESC` 防止同值翻页重复；
>
> 4、非空 `keyword` 异步写入 Redis `cl:search:hot`（ZSet `ZINCRBY`，TTL 7 天，Redis 异常静默忽略）；检索结果为空时自动附带同分类（或全站）4 条在售热门物品作为 `fallbackList`；
>
> 5、`GET /api/categories/tree`：返回 `is_show = 1` 的二级分类树，按 `sort_no` 升序。
>
> 约束：所有筛选值必须用 `#{}` 绑定，严禁 `${}` 拼接用户输入；不在 Java 内存中做全表过滤；回复中贴出主查询 SQL 的 `EXPLAIN` 验证结果。
>
> 验收：5 条件同时筛选与翻页不重不漏；无结果时返回 `fallbackList`；`EXPLAIN` 显示命中 `idx_cate_status` 或 `idx_campus_status`。

**验收清单**

1、传入恶意 `sort` 参数（如 `1; DROP TABLE item`）自动回落至默认排序，无注入风险

2、空结果时返回 `fallbackList`，前端页面不出现空白

3、`EXPLAIN` 确认命中组合索引，无全表扫描

**常见坑：**只按 `create_time DESC` 排序未加 `id DESC`，同秒发布的多条记录在分页时出现重复或漏项。

## （九）智能标签推荐（模块 09 · 易宸钰）

**目标：**基于 Redis ZSet 的轻量兴趣标签推荐、可解释理由文案与 Redis 故障降级兜底。

**提示词**

> 在 `backend/` 中实现模块 09（智能标签推荐）。
>
> 涉及表：`item`、`category`；Redis 6 类基线键规范统一对齐 V1.1（`cl:tag:user:{userId}` ZSet 30 天、`cl:rank:hot:{campus}` ZSet 1 天、`cl:rec:cache:{userId}` JSON String 10 分钟、`cl:search:hot` ZSet 7 天、`cl:act:quota:{activityId}` Int String 活动结束后 24 小时、`cl:auth:code:{studentNo}` String 5 分钟[仅预留扩展]），另允许运行期细化键 `cl:fav:user:{userId}`（Set，TTL 30 天，Redis 故障时提示依赖不可用或静默降级）。
>
> 要求：
>
> 1、用户行为打标：浏览物品详情 `+1`、收藏 `+3`、发布物品 `+5`，均异步 `ZINCRBY` 至 `cl:tag:user:{userId}` 并续期 30 天；同时浏览详情异步更新校区热榜 `cl:rank:hot:{campus}`（TTL 1 天）；
>
> 2、`POST /api/items/{id}/favorite`（登录用户）：通过 `cl:fav:user:{userId}`（TTL 30 天）切换收藏状态，收藏成功后异步触发 `+3` 标签权重；
>
> 3、`GET /api/recommendations`：登录用户先读 `cl:rec:cache:{userId}`（缓存 10 分钟）；未命中则取 `cl:tag:user:{userId}` 权重 TOP 5 标签召回在售物品，结合权重与 `view_count` 排序返回 12 条，每条附带可解释推荐理由（如“因为你常看 教材教辅”）；
>
> 4、**冷启动与降级**：未登录、新用户无标签或 Redis 连接异常时，优先降级读取 `cl:rank:hot:{campus}` 热门榜（TTL 1 天），若 Redis 不可用则捕获异常直接降级查询 MySQL 同校区在售热门 12 条（理由标注“同校区热门”）。
>
> 约束：所有 Redis 操作统一使用 `cl:` 前缀并包裹 `try/catch`，Redis 宕机绝对不能导致首页 500。
>
> 验收：连续浏览 3 件同分类物品后，推荐流优先展示该类物品并带推荐理由；关闭 Redis 后 `GET /api/recommendations` 仍返回 200 及 12 条兜底物品。

**验收清单**

1、停掉本地 Redis 服务后，首页与推荐接口仍正常返回 200

2、新用户首次访问自动展示“同校区热门”，无空列表

3、所有 Redis 键均有 `cl:` 前缀及明确 TTL

**常见坑：**未对 Redis 抛出的连接异常做捕获，演示时若未启动 Redis 直接导致首页崩溃。

## （十）站内消息与通知（模块 10 · 黄子贤）

**目标：**横切模板化通知服务、四类消息筛选、已读管理与主事务解耦。

**提示词**

> 在 `backend/` 中实现模块 10（站内消息与通知），作为横切底座供其他模块单向调用。
>
> 涉及表：`notify`（组合索引 `idx_notify_user(user_id, is_read)`）。
>
> 要求：
>
> 1、提供公共方法 `NotifyService.sendNotify(Integer userId, String notifyType, String templateKey, Map<String, Object> params)`，支持 `order`、`audit`、`credit`、`system` 四类消息与 `{itemName}`、`{nickName}`、`{score}` 等占位符渲染；
>
> 2、在关键业务节点接入调用：流转下单/确认/取消/超时、物品审核通过/驳回、捐赠审核结果、积分变动与申诉复核、技能互换邀约；
>
> 3、`GET /api/messages`：按 `notifyType`、`isRead` 分页查询本人消息（12 条/页）；
>
> 4、`POST /api/messages/read`：支持单条已读（校验归属，越权返 `1003`）与 `all=true` 一键全部已读，返回最新 `unreadCount`；
>
> 5、`GET /api/messages/unread-count`：轻量查询本人未读数供前端顶部红点每 30 秒轮询。
>
> 约束：模块 10 不依赖任何其他业务模块；`sendNotify` 内部捕获所有异常仅记 `ERROR` 日志，绝不抛出异常导致调用方主事务回滚。
>
> 验收：发起流转或审核驳回后对方未读数 +1；模拟 `notify` 写入异常时，下单与审核主流程仍正常提交。

**验收清单**

1、通知写库失败时主业务不回滚

2、尝试标记他人消息已读返回 `1003`

3、点击“全部已读”后 `unreadCount` 归零，顶部红点消失

**常见坑：**`sendNotify` 直接参与调用方事务并抛出运行时异常，导致一条通知失败拖垮整笔交易。

## （十一）统计分析与数据看板（模块 11 · 易宸钰 · Plan B 可暂缓）

**目标：**日统计预聚合、六类运营指标、4 层转化漏斗与 Apache POI Excel 报表导出。

**提示词**

> 在 `backend/` 中实现模块 11（统计分析与数据看板，仅管理员可访问）。
>
> 涉及表：`stat_daily`（唯一索引 `uk_date_campus`）及只读聚合源表 `item`、`exchange_order`、`donation`。
>
> 要求：
>
> 1、编写定时任务（每日 01:00 执行，并提供可手动触发的补算方法）：按天、按校区（含全校 `ALL`）统计当日发布数、浏览量、发起流转数、成交数、交换单数、寄售单数、捐赠通过数、违约单数与活跃用户数，使用 `INSERT ... ON DUPLICATE KEY UPDATE` 幂等写入 `stat_daily`；
>
> 2、`GET /api/admin/dashboard`（`campus`、`startDate`、`endDate`，默认近 7 天）：读取 `stat_daily` 返回 KPI 卡片、发布/成交趋势折线数据、分类占比、双模式占比、违约率（违约单数 / 流转单总数，保留两位小数）与“发布 → 浏览 → 意向 → 成交”4 层转化漏斗；
>
> 3、`GET /api/admin/dashboard/export`：使用 Apache POI 生成 `.xlsx` 运营报表并流式输出下载，表头带中文列名与汇总行；
>
> 4、前端 `[UI-16]` 使用 ECharts 渲染 4 类图表，配色沿用 11 组主题色与 6 类语义色，空区间显示“暂无数据”。
>
> 约束：看板查询严禁每次实时全表 `COUNT(*)` 大表；管理员权限需拦截器与方法内双重校验（非管理员返 `1003`）。
>
> 验收：重跑同一天聚合任务不产生重复行；切换校区与 7 天/30 天区间图表联动刷新；导出的 `.xlsx` 可在 Excel/WPS 正常打开。

**验收清单**

1、学生或社团账号访问看板与导出接口均返回 `1003`

2、同一日期重跑预聚合任务，`stat_daily` 仅更新不重复插入

3、无数据日期区间页面正常显示空态，不报错、不白屏

**常见坑：**违约率计算未处理分母为 0 导致 `ArithmeticException` 或前端出现 `NaN`。

## （十二）后台审核与违规处置（模块 12 · 黄子贤）

**目标：**物品批量审核、统一处置违规举报与积分申诉、账号停用联动会话失效与字典维护。

**提示词**

> 在 `backend/` 中实现模块 12（后台审核与违规处置，除提交举报外其余均仅限管理员）。
>
> 涉及表：`item`、`report`、`user`、`category`、`credit_log`。
>
> 要求：
>
> 1、`GET /api/admin/items/pending`（支持 `campus`、`categoryId` 分页）与 `POST /api/admin/items/audit`：逐条执行带状态前置条件的迁移（仅 `status=0` 可审，避免重复审核加分）；通过置 `status=1` 并触发发布加分 `+2`；驳回 `reason` 必填（为空返 `1001`），置 `status=4`；事务提交后再发站内通知；
>
> 2、`POST /api/reports`（登录用户）：提交违规举报写入 `report`（`handle_status=0`），**强制拒绝保留类型 `reportType='积分申诉'`**（非法类型返 `1001`，申诉必须走 `POST /api/credits/appeals`）；
>
> 3、`GET /api/admin/reports`（支持按 `handleStatus` 与 `reportType` 筛选，同时承接违规举报与 `report_type='积分申诉'` 工单）；
>
> 4、`POST /api/admin/reports/{id}/handle`：在事务内以条件更新 `WHERE id = ? AND handle_status = 0` 保证幂等（影响行数为 0 返 `2102`）；违规核实支持下架物品、扣分（`-15`，`report_valid`）、限制发布或停用账号（`user.status=0`，由模块 01 拦截器令其旧会话即时失效）；若为积分申诉复核，对原 `credit_log` 加锁并校验尚未回补，通过则按原扣分流水的**实际扣分值**回补（`appeal_refund`），若归责确认为对方爽约可由管理员按原超时单据转扣违约方 `-10` 并写独立流水（驳回须填 `remark`）；无论通过或驳回均在事务提交后通知申请人；
>
> 5、`POST /api/admin/dicts/{dictType}`：在不新增第 16 张表的前提下严格按 DDD 落地——`category` 分类走数据库表维护（删除被引用分类返 `2102`），成色为只读白名单，自提点与积分规则由默认配置 + 容器外覆盖文件原子持久化并即时刷新内存。
>
> 约束：所有 `/api/admin/**` 接口必须做管理员角色二次校验；全部审核与处置动作加 `@OperLog` 审计留痕。
>
> 验收：批量审核 5 件待审物品状态、积分与通知全部正确；管理员处置积分申诉通过后，学生积分成功回补；停用违规账号后其旧会话下次请求即返回 `1005`。

**验收清单**

1、学生账号直接请求 `/api/admin/**` 返回 `1003`

2、对已处置工单重复提交处置返回 `2102`

3、删除仍有物品关联的分类被拦截返回 `2102`

**常见坑：**处置违规举报与复核积分申诉两条分支未区分 `report_type`，导致申诉通过时误执行扣分。

## （十三）个人中心与信用档案（模块 13 · 黄子贤）

**目标：**个人资料维护、敏感字段只读保护、四类业务记录聚合与 BCrypt 安全改密。

**提示词**

> 在 `backend/` 中实现模块 13（个人中心与信用档案）。
>
> 涉及表：`user`、`item`、`exchange_order`、`donation`、`skill`、`credit_log`、`review`。
>
> 要求：
>
> 1、`GET /api/users/me`：返回当前用户资料（`userId`、`username`、`realName`、`studentNo`、`college`、`campus`、`role`、`authStatus`、`creditScore`、信用等级与高频评价标签），严禁返回 `password`；
>
> 2、`POST /api/users/me/profile`：仅允许更新 `campus` 与 `college` 等非敏感字段，服务端强制忽略前端可能伪造传入的 `studentNo`、`realName`、`role`、`authStatus`、`creditScore`、`status`；
>
> 3、`POST /api/users/me/password`：校验 `oldPassword`、`newPassword`（6～20 位）、`confirmPassword` 一致性（不一致返 `1001`）；用 BCrypt 核验原密码（错误返 `2303`），更新为新密码的 BCrypt 哈希并保持当前会话；
>
> 4、前端 `[UI-19]` 个人中心整合“我的发布 / 我的流转 / 我的捐赠 / 我的技能 / 资料编辑 / 安全设置”Tab，并直达 `[UI-14]` 信用档案。
>
> 约束：改密必须校验原密码并加 `@OperLog`（日志摘要严禁记录明文或密文密码）；使用专用 VO 隔离数据库实体。
>
> 验收：伪造请求试图修改 `creditScore` 或 `role` 不生效；原密码错误返 `2303`；改密后旧密码登录失败、新密码登录成功。

**验收清单**

1、`/api/users/me` 响应体中不存在 `password` 字段

2、改密时原密码错误返回 `2303`，两次新密码不一致返回 `1001`

3、修改资料接口传参夹带 `role=admin` 时数据库 `role` 字段未被篡改

**常见坑：**直接把请求 JSON 绑定到 `User` 实体执行全字段 `UPDATE`，造成越权篡改 `role` 或 `credit_score` 的高危漏洞。

## （十四）操作日志审计（模块 14 · 黄子贤）

**目标：**AOP 注解自动埋点、异步落库不阻塞主业务、敏感信息脱敏与只读审计查询。

**提示词**

> 在 `backend/` 中实现模块 14（操作日志审计），作为横切底座供全局使用。
>
> 涉及表：`oper_log`（索引 `idx_log_time`）。
>
> 要求：
>
> 1、定义自定义注解 `@OperLog(type = "...", desc = "...")` 与 Spring AOP 切面 `OperLogAspect`；
>
> 2、覆盖关键业务与管理入口：登录退出、物品发布/下架/删除、物品审核、流转状态变更、扫码核销、捐赠审核、积分调整/申诉复核、举报处置与账号封禁、修改密码、活动管理；
>
> 3、切面从当前 `HttpSession` 直接读取 `userId`、`username`、`role`（不额外查 `user` 表），提取客户端真实 IP，对参数摘要自动过滤 `password`、`verifyCode` 等敏感词后，提交至独立线程池异步写入 `oper_log`；写入失败仅记本地 `ERROR` 日志，绝不影响主流程；
>
> 4、`GET /api/admin/audit-logs`（仅管理员，越权返 `1003`）：支持按 `userName`、`operType`、`startTime`、`endTime` 分页查询，按 `oper_time DESC` 排序。
>
> 约束：严禁提供任何修改或删除操作日志的接口与按钮；切面内部不做同步数据库查询。
>
> 验收：依次执行登录、发布、审核、核销、改密后，`oper_log` 自动出现对应记录，IP 不为空，且不包含任何密码明文。

**验收清单**

1、操作日志表能完整追踪关键写操作的操作人、角色、类型、时间与 IP

2、改密与核销日志中无密码与核销码明文泄露

3、全系统不存在任何删除或篡改 `oper_log` 的接口

**常见坑：**在 AOP 切面内同步查库或直接把入参对象 `toString()` 落库，既拖慢接口又泄露密码。

## （十五）换物集市与主题活动（模块 15 · 邓屠政阳 · Plan B 可暂缓）

**目标：**主题活动全生命周期管理、MySQL 事务唯一真源防超卖报名与 Redis 前置预筛降级。

**提示词**

> 在 `backend/` 中实现模块 15（换物集市与主题活动）。
>
> 涉及表：`activity`、`activity_join`（唯一索引 `uk_activity_user`、`uk_join_no`）；Redis 键：`cl:act:quota:{activityId}`。
>
> 要求：
>
> 1、`POST /api/activities`（仅管理员/社团，越权返 `1003`）：支持发布、编辑与结束活动，状态机 `0` 草稿 → `1` 报名中 → `2` 进行中 → `3` 已结束；发布为报名中时同步预热 `cl:act:quota:{activityId}` 并设置 TTL 为**活动结束后 24 小时**；
>
> 2、`GET /api/activities`（按 `campus`、`status` 分页）与 `GET /api/activities/{id}`（返回活动详情、专区主题标签物品与当前用户是否已报名）；
>
> 3、`POST /api/activities/{id}/join`（学生）：校验活动未逻辑删除、处于 `status=1` 且未过 `end_time`（否则返 `2102`）；
>
> 4、**MySQL 事务唯一真源防超卖**：先快速查询当前用户是否已报名（已报名优先返 `2402`，避免满额后重复报名误报 `2401`）；Redis Lua 脚本仅作高并发前置预筛，若 Redis 归零按 DDD 5 秒防抖校准查询 MySQL `remain_quota` 真值防止假满额；**正式扣减在同一 MySQL 事务内按 DDD 顺序完成**：① 执行 `UPDATE activity SET remain_quota = remain_quota - 1 WHERE id = ? AND status = 1 AND is_deleted = 0 AND end_time > NOW() AND remain_quota > 0`（影响行数为 0 时重查活动表，区分非报名中/已结束/已删除返 `2102` 与真满额返 `2401`），② 生成唯一报名凭证号 `join_no` 并插入 `activity_join`（并发触发 `uk_activity_user` 唯一键冲突时回滚事务并返 `2402`）；
>
> 5、若前置预筛扣减了 Redis 计数但后续数据库事务因重复报名或异常回滚，必须在 `catch` 块中回补 Redis 计数；若 Redis 不可用，直接跳过前置预筛穿透至 MySQL 事务兜底，绝不产生双路径计数分裂。
>
> 约束：禁止以 Redis 作为唯一真源，禁止“先 GET 再减”的非原子写法；活动管理加 `@OperLog`。
>
> 验收：设置 20 个名额、100 并发报名，最终恰好 20 人成功且 `remain_quota = 0`；同一学生重复报名返 `2402`；模拟 Redis 计数为 0 但库内有余量时仍可校准并成功报名；停掉 Redis 后并发报名依然严格不超卖。

**验收清单**

1、并发压测下成功报名记录数与初始名额严格相等，`remain_quota` 精确为 0

2、重复报名返回 `2402`，且不会误扣 `remain_quota` 或污染 Redis 计数

3、关闭 Redis 服务后报名接口仍能通过 MySQL 事务正常完成且无超卖

**常见坑：**仅靠 Redis 扣减后异步写库，或事务回滚未回补 Redis，导致真实余量与缓存分裂。

# 五、联调、测试与交付

模块单独跑通不等于整机可交付，本阶段由测试与文档负责人黄子贤（E）牵头、全员配合完成主链路联调与答辩准备。

## （一）全链路自测脚本

**提示词**

> 在 `backend/scripts/`（或临时测试目录，不放入 `docs/`）编写两套基于 `curl` 的端到端自测脚本：
>
> 1、交易主闭环（使用学生 A、学生 B、管理员三份独立 Cookie 文件，预先准备两件审核通过在售物品）：学生登录 → 发布物品 → 管理员审核通过 → 另一学生发起交换锁单 → 确认接单 → 预约面交 → 物品所有者取二维码（断言 `Content-Type: image/png` 且图片可解码） → 发起方扫码核销 → 双方互评 → 验证积分流水与站内通知；
>
> 2、快捐主闭环（使用独立在售物品与学生/社团 Cookie）：学生提交快捐申请 → 社团审核通过 → 捐赠人鉴权下载 PDF 凭证（断言 `Content-Type: application/pdf` 且 PDF 可打开） → 公开脱敏扫码验真 → 验证公益积分 +5。
>
> 要求：JSON 接口断言 HTTP 200 与预期 `code`，文件流接口（PNG/PDF/Excel）按 `Content-Type` 与文件可读性断言；任一步失败立即中止并打印响应；最后输出“步骤 / 接口 / 期望结果 / 实际结果 / 耗时”汇总表。

## （二）测试用例与 7 项安全一致性专项验收

**提示词**

> 参照 `@docs-md/03-设计/03-01 需求开发概要设计_V1.1.md` 第六章与 `@docs-md/03-设计/03-05 需求详细设计_V1.0.md` 第十章，为 15 个模块生成测试用例表（每模块正常 2 条、边界 2 条、异常 1 条），并重点编写可执行的专项验收用例覆盖 11 组全部安全与一致性约束：
>
> 1、BCrypt 密码安全（预置账号与改密后均为 BCrypt 密文、接口响应与日志无密码字段）；
>
> 2、停用账号旧会话即时失效（`1005`）与写操作同源防 CSRF 校验；
>
> 3、核销角色严格隔离（所有者不能核销、发起方不能取码，均返 `1003`）及 24h 截止边界并发验证；
>
> 4、三段超时定时任务成对解锁与幂等不重复扣分；
>
> 5、捐赠凭证非静态目录隔离（静态 URL 404、无会话 `1002`、第三方 `1003`）+ 公开脱敏验真；
>
> 6、积分申诉复用 `report` 表闭环复核（含原分不足时按实际扣分回补与并发申诉防重）；
>
> 7、活动名额 MySQL 事务唯一真源 + Redis 归零校准与故障穿透压测；
>
> 8、并发锁单（`2101`）与重复评价（`2301`）防重。
>
> 验收：P0 核心用例 100% 实测通过并记录真实结果（严禁编造测试结论）；若启用 Plan B 暂缓模块 11 与 15，须在报告中显式注明该 6 个接口与对应 UI 的暂缓状态。

## （三）文档回溯核对与答辩材料准备

**提示词**

> 核对 `backend/` 中实际落地的 Controller 路径、15 张表字段、错误码与状态机取值，与 `@docs-md/03-设计/03-01 需求开发概要设计_V1.1.md` 逐项比对，列出任何实现偏差清单供团队决策修复或同步更新文档；并基于实际跑通的系统整理 10 分钟答辩演示脚本（含预置账号、两条主闭环演示顺序与降级演练话术）。
>
> 约束：不修改已归档锁定的 `docs-md/01-立项/` 目录；不编造未实测的数据或性能指标。

# 六、25 组提示词速查表

| 阶段 | 序号 / 模块（负责人） | 一句话触发目标 | 核心接口与关键约束 |
| --- | --- | --- | --- |
| 启动 | 0-1 工程骨架（蒋岳霖） | 在 `backend/` 搭 Maven WAR + SSM 骨架 | `com.csu.campusloop`，不用 Spring Boot，`/api/health` |
| 启动 | 0-2 编码约定（蒋岳霖） | 写 `backend/AGENTS.md`（≤60 行） | 不覆盖根目录 `AGENTS.md`，锁定 `Integer`/`BigDecimal` |
| 启动 | 0-3 依赖锁定（陈春贤） | 补齐 `backend/pom.xml` 全部依赖 | 含 `jbcrypt`/ZXing/POI/iText，不用 Lombok |
| 公共 | 公-1 建表初始化（陈春贤） | 建 `campus_loop` 15 表与幂等数据脚本 | MySQL 5.7，2 条物理外键，BCrypt 预置账号 |
| 公共 | 公-2 实体与返回（陈春贤） | 15 表 Entity/Mapper + 统一返回与异常 | 显式 `resultMap`，禁止 `select *`，4 位错误码 `1001–5002` |
| 公共 | 公-3 上传与凭证（蒋岳霖） | 图片压缩上传 + `certificate/` 隔离 | 单张 ≤2MB，失败回滚，`certificate/` 禁静态映射 |
| 公共 | 公-4 前端骨架（易宸钰） | JSP + Bootstrap 5 公共布局与 `api.js` | 对齐 `[UI-01]`~`[UI-20]`，`#303E82` 主色，自动处理 `1002`/`1005` |
| 业务 | 01 登录权限（蒋岳霖） | 三角色 BCrypt 登录与实时停用拦截 | `POST /api/auth/login`、`logout`，旧会话实时失效 `1005` |
| 业务 | 02 物品发布（蒋岳霖） | 发布编辑、合规校验、状态机与逻辑删 | `POST /api/items`、`state`，价格 `BigDecimal`，限 10 件 |
| 业务 | 03 双模式流转（陈春贤） | 交换/寄售锁单、成对解锁与超时释放 | `POST /api/orders`、`confirm`、`cancel`，条件更新防重 `2101` |
| 业务 | 04 技能交换（陈春贤） | 技能发布、归一化互补与邀约通知 | `POST /api/skills`、`invites`，同类限 3 条，线下闭环 |
| 业务 | 05 面交核销（陈春贤） | 预约自提、角色隔离扫码核销与超时违约 | `appointment`、`qrcode`（所有者）、`verify`（发起方） |
| 业务 | 06 闲置快捐（邓屠政阳） | 申请、社团隔离审核、流式 PDF 与验真 | `donations`、`audit`、`certificate`、`verify` 公开脱敏 |
| 业务 | 07 诚信积分（邓屠政阳） | 原子加减分、7 天互评与 `report` 申诉 | `credits/logs`、`reviews`、`appeals`，SQL 原子自增托底 0 |
| 业务 | 08 物品检索（易宸钰） | 多条件筛选、白名单排序与分类树 | `GET /api/items`、`categories/tree`，禁 `${}`，命组合索引 |
| 业务 | 09 标签推荐（易宸钰） | `cl:` Redis ZSet 权重推荐与降级 | `GET /api/recommendations`、`favorite`，Redis 挂了自动降级 |
| 业务 | 10 站内消息（黄子贤） | 横切模板通知、已读与未读轮询 | `GET /api/messages`、`read`、`unread-count`，失败不回滚主事务 |
| 业务 | 11 数据看板（易宸钰） | 日表预聚合、ECharts 与 Excel 导出 | `admin/dashboard`、`export`，`stat_daily` 幂等，Plan B |
| 业务 | 12 后台审核（黄子贤） | 批量审核、举报/申诉处置与字典维护 | `admin/items/audit`、`reports/{id}/handle`、`dicts` |
| 业务 | 13 个人中心（黄子贤） | 资料维护、四类记录与 BCrypt 改密 | `users/me`、`profile`、`password`，敏感字段只读不回传密码 |
| 业务 | 14 操作日志（黄子贤） | `@OperLog` AOP 异步审计与只读查询 | `GET /api/admin/audit-logs`，不额外查库，无删除入口 |
| 业务 | 15 换物集市（邓屠政阳） | 活动管理与 MySQL 唯一真源防超卖 | `activities`、`join`，MySQL 事务真源 + Redis 前置预筛，Plan B |
| 收尾 | 收-1 全链路自测（黄子贤） | 交易与快捐双主线端到端 `curl` 自测 | JSON 断言 `code`，PNG/PDF/Excel 按 `Content-Type` 断言 |
| 收尾 | 收-2 专项验收（黄子贤） | 15 模块用例 + 7 项安全一致性压测 | 覆盖并发、越权、降级与旧会话失效 |
| 收尾 | 收-3 文档答辩（蒋岳霖） | 代码与设计文档一致性复核与演示脚本 | 不动 `01-立项/`，不编造实测数据 |

# 七、常见问题与排障指南

## （一）AI 一次改了一大堆不相关文件

立即停止当前操作，发送：“列出本次会话修改过的每个文件及原因，只撤销能确认由本次会话引入的无关改动（不要覆盖我此前未提交的本地修改）。”恢复后重发提示词，并在约束里明确加上“本次只允许新增或修改 `X`、`Y` 文件，禁止触碰其他模块”。

## （二）AI 说“已完成”，但代码根本跑不起来

要求提供可验证的运行证据而非口头结论：“贴出 `mvn clean package` 最后 20 行输出、Tomcat 启动日志以及调用接口的实际 JSON 返回；如果失败，说明报错堆栈和根因。”

## （三）对话太长后开始忘掉约定（如又用了明文密码或 `${}`）

单个会话超过 25～30 轮或切换新模块时，务必重开新会话。开新会话第一句先 `@backend/AGENTS.md` 与对应 Entity/Mapper，说明“当前进行模块 X，已完成前置模块，请先复述约束再动手”。

## （四）接口路径、错误码或表字段与设计文档漂移

用三段式精确纠正：① 指出偏离处（例如“你写了 `/order/verify` 且返回 `code=1`，而 `03-01` 约定为 `POST /api/orders/{id}/verify` 与错误码 `2103`”）；② 贴出正确契约；③ 限定只修改对应 Controller/Service 后重跑自测。
