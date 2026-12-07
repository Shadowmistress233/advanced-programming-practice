# Campus Loop · 校园闲置互助流转平台

> **中南大学 · 计算机科学与技术专业 · 高级程序设计实践（第 11 小组）**  
> 基于 **Java SSM**（Spring 6.2.11 + SpringMVC + MyBatis 3.5.19）的校内可信闲置流转与互助 Web 平台。

---

## 一、项目简介与业务边界

Campus Loop 面向校内学生、认证公益社团与平台管理员，提供四条并行流转通道：

- **以物易物（主通道）**：双向需求置换，支持事务内成对锁单与超时自动解锁；
- **低价寄售（辅助通道）**：校内明码低价预约锁单，线下自提点当面交割结清；
- **技能交换**：发布“我能提供 / 我需要”技能标签，支持互补匹配与邀约；
- **闲置快捐**：一键捐赠给校内公益社团，审核入库后生成带唯一编号与二维码的电子捐赠凭证。

**明确边界**：不介入线上资金交易、不提供校外物流配送、不直连学校真实内网生产库；以校内身份核验和线下面交核销为主。

---

## 二、技术栈基线

| 层次 | 选型与锁定版本 |
| --- | --- |
| 后端框架 | Spring `6.2.11` + SpringMVC + MyBatis `3.5.19`（不使用 Spring Boot / Lombok） |
| 运行环境 | JDK `17`、Tomcat `10.1.61`（Jakarta EE 10 / Servlet `6.0`）、Maven `3.9+` |
| 数据与缓存 | MySQL `5.7.17`（`utf8mb4` / InnoDB）、Redis `5.0`（支持故障平滑降级） |
| 前端视图 | Vue 3 + Vite + ECharts（深靛蓝 `#303E82` + 暖米纸感画布 `#F8F7F3`） |
| 核心工具 | Druid `1.2.23`、PageHelper `5.3.3`、jBCrypt `0.4`、Thumbnailator `0.4.20`、iTextPDF `5.5.13`、ZXing `3.5.3`、Apache POI `5.2.5` |

经指导教师同意，前端视图层由 JSP + Bootstrap 5 切换为 Vue 3 + Vite + ECharts，部署方案为单 WAR 同源内嵌。全部 50 个 `/api/**` 接口契约与 15 张表保持不变。

---

## 三、仓库目录结构

```text
.
├── AGENTS.md                 # 全组协作规范、12/18 阶段分工与 AI 必读指引
├── README.md                 # 项目说明（本文件）
├── 产出物清单.md              # 课程全流程产出物编号与验收标准
├── backend/                  # Java SSM 后端与 WAR 构建工程
│   ├── AGENTS.md             # 后端 Java 编码守则
│   ├── pom.xml               # 锁定全部依赖与构建插件版本
│   ├── docker-compose.yml    # 一键本地联调环境（MySQL 5.7 + Redis 5.0 + Tomcat 10.1）
│   ├── sql/                  # 数据库建表脚本 schema.sql 与幂等初始化脚本 data.sql（15 张表）
│   └── src/                  # Java 源码、MyBatis XML、Web 配置与单元测试
├── frontend/                 # Vue 3 前端源码，Vite 构建产物位于 dist/
└── docs-md/                  # 各阶段 Markdown 工程文档
    ├── 01-立项/              # 已归档锁定（01-01 ~ 01-06）
    ├── 03-设计/              # 已定稿真源（概要设计 V1.1、详细设计 V1.0）
    └── 04-实现/              # Harness 开发提示词手册（04-01）与实现文档
```

---

## 四、快速启动指南

### 方式 A：Docker Compose 一键启动（推荐 macOS / 免配环境成员）

在仓库根目录运行以下命令。需安装 Node.js（20.19+ 或 22.12+）、npm、JDK 17、Maven 与 Docker / OrbStack。

```sh
cd frontend
npm ci
npm run build
cd ../backend
mvn clean package && docker compose up -d
```

单 WAR 集成后的登录地址为 `http://localhost:8080/campus-loop/#/login`。后端健康探针为 `http://localhost:8080/campus-loop/api/health`，返回 `{"code":0,"msg":"ok","data":"up"}`。

> 只要先执行 `cd frontend && npm run build` 生成 `frontend/dist/index.html`，`backend/pom.xml` 的 `embed-vue` Profile 就会自动将 Vue 构建产物打入 `campus-loop.war` 根目录实现单 WAR 同源部署（旧 JSP 与页面控制器已移除）。日常修改前端热更新时，保持后端运行并在 `frontend/` 下执行 `npm run dev`，通过 `http://localhost:5173/#/login` 联调；Vite 默认将 API 与静态资源代理至 `http://127.0.0.1:8080/campus-loop`，可用 `CAMPUS_BACKEND_URL` 覆盖。

### 方式 B：Windows 本机直装启动

按 `docs-md/01-立项/01-05 开发环境清单_V1.1.md` 配置本机 JDK 17、MySQL 5.7、Redis 5.0 与 Tomcat 10.1：
1. 在 MySQL 5.7 中依次执行 `backend/sql/schema.sql` 与 `backend/sql/data.sql`；
2. 核对 `backend/src/main/resources/jdbc.properties` 与 `redis.properties`（默认直连 `127.0.0.1:3306 / 6379`）；
3. 先在 `frontend/` 下执行 `npm ci` 和 `npm run build`，再进入 `backend/` 执行 `mvn clean package`，将 `backend/target/campus-loop.war` 部署至 Tomcat 10.1 的 `webapps/` 目录。Vue 联调入口同上。

### 预置演示账号（密码统一为 `123456`，库内存储 BCrypt 哈希）

| 角色 | 账号 | 说明 |
| --- | --- | --- |
| 学生 | `student01` / `student02` | 已完成校园认证，可发布与管理闲置 |
| 公益社团 | `club01` / `club02` | 绿源公益社 / 中南读书协会 |
| 管理员 | `admin` | 系统管理员 |

---

## 五、当前开发进度

> 项目处于**编码实现阶段（12/18 核心闭环节点）**，进度随提交持续更新：

| 阶段 / 模块 | 状态 | 负责人 | 说明 |
| --- | --- | --- | --- |
| 第 0 阶段：SSM 工程骨架与依赖锁定 | ✅ 已完成 | 蒋岳霖（A） | Maven WAR 骨架、`backend/AGENTS.md`、`/api/health` |
| 公共基础 4 块 + 横切最小底座 | ✅ 已完成 | 蒋岳霖（A） | 15 表 SQL/Entity/Mapper、24 响应码、文件与凭证目录隔离、消息/审计/积分底座 |
| 模块 01：用户登录与权限控制 | ✅ 已完成 | 蒋岳霖（A） | BCrypt 校验、防爆破、Session 轮换、停用账号实时拦截（`1005`）、同源 CSRF |
| 模块 02：闲置物品发布与管理 | ✅ 已完成 | 蒋岳霖（A） | 发布/编辑合一、多图魔数校验压缩、状态机、逻辑删除与对应 Vue 页面 |
| 模块 03 / 04：双模式流转 & 技能交换 | ✅ 已完成 | 陈春贤（B） | 双模式流转单状态机、成对锁单/解锁与技能交换匹配（`430536b`） |
| 模块 06：闲置快捐通道与电子凭证 | ✅ 已完成 | 邓屠政阳（C） | 快捐申请、社团隔离审核、PDF+二维码凭证生成与公开脱敏验真 |
| 模块 08 / 09 / 11：检索、推荐与数据看板 | 🚧 联调中 | 易宸钰（D） | 负责对应 Vue 页面联调 |
| 模块 10 / 12 / 14：消息、后台审核、审计与项目说明 | ✅ 已完成 | 黄子贤（E） | 站内消息、待审物品审核上架、审计日志查询与项目说明文档（`88fbde1`） |
| 模块 13：个人资料底座 | ✅ 已完成 | 黄子贤（E） / 蒋岳霖（A） | `/api/users/me` 资料查询、校区/学院修改与 BCrypt 改密 |
| 前端视图层 | ✅ 已切换 Vue 3 | 全组 | 已接入真实 API，单 WAR 同源内嵌部署并验证通过（未实现接口 404 降级兜底） |
| 模块 05 / 07 / 15 | 📋 后续迭代 | 全组 | 按立项书排期在后续联调阶段补齐 |

---

## 六、团队成员与协作规范

| 代号 | 成员 | 角色 | 认领模块 |
| --- | --- | --- | --- |
| A | 蒋岳霖 | 项目负责人 | 工程骨架统筹、模块 01、02 |
| B | 陈春贤 | 开发负责人 | 架构与数据库、模块 03、04、05 |
| C | 邓屠政阳 | 需求负责人 | 需求与公益信用、模块 06、07、15 |
| D | 易宸钰 | 前端负责人 | UI 规范与前端、模块 08、09、11 |
| E | 黄子贤 | 测试与文档负责人 | 后台支撑与测试归档、模块 10、12、13、14 |

> 组员及 AI 协作开发前请先阅读根目录 [`AGENTS.md`](AGENTS.md) 与 [`backend/AGENTS.md`](backend/AGENTS.md)，严守模块文件边界，提交前完成独立只读 Code Review 并精准 `git add` 自己负责的文件。
