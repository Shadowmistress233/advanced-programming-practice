# 项目协作约定（AI 代理必读）

## 一、项目概览与当前阶段

- **项目名称**：校园闲置互助流转平台（Campus Loop，Java SSM + MySQL 5.7 + Redis 5.0，详参 `README.md`）。
- **前端部署约定**：经指导教师同意，前端视图层由 JSP + Bootstrap 5 切换为 Vue 3 + Vite + ECharts，采用单 WAR 同源内嵌部署。全部 50 个 `/api/**` 接口契约与 15 张表保持不变。
- **专业名称**统一使用“**计算机科学与技术专业**”。
- **项目边界**：不介入线上资金交易、不提供物流配送、不直连学校真实内网生产库；以校内身份核验和线下面交核销为主。
- **当前阶段（12/05—12/18 编码实现）**：基于 `backend/` 完成核心模块联调跑通，交付源码、`backend/sql/` 建库脚本与 `docs/04-实现/` 项目说明。

## 二、真源路标与目录边界

- **只读锁定基线（严禁改动）**：
  - `docs-md/01-立项/`（立项基线）；
  - `docs-md/03-设计/03-01 需求开发概要设计_V1.1.md` 与 `03-05 需求详细设计_V1.0.md`（编码阶段唯一设计真源，未经组长确认严禁改动）；
  - `杂项/`（课程参考资料、Pandoc 导出配置与模板，不入库）。
- **实现期必读**：仓库 `AGENTS.md` → `backend/AGENTS.md`（Java/SQL/安全编码守则，不在此重复）→ `03-01`/`03-05` 对应章节 → `docs-md/04-实现/04-01 校园闲置互助流转平台_Harness开发提示词手册.md`。
- **目录约束**：日常 Markdown 文档一律改 `docs-md/`；`docs/` 仅放阶段交付导出件；禁止在 `docs-md/`、`docs/` 中放临时脚本、日志、预览图或备份。
- **文档与交付格式**：表格内换行用 `<br>`，不编造调研数据、工时或验收结果；阶段统一交付时由组长用 `杂项/` 下的 Pandoc 配置与模板导出 Word。

## 三、团队分工与修改权限

| 成员 | 核心模块与任务 | 允许新增/修改的文件范围 |
| --- | --- | --- |
| A 蒋岳霖（组长） | 公共骨架、底座（10/14/07）、模块 01/02、Docker 环境与全组统筹 | `backend/` 公共骨架、`sql/`、`Auth*`/`Item*`/`Notify*`/`OperLog*`/`Credit*` 及跨文件统筹 |
| B 陈春贤 | 模块 03（双模式流转）、04（技能交换），后续 05 | `ExchangeOrder*`、`Skill*`、对应 Mapper XML 与 Vue 页面 |
| C 邓屠政阳 | 模块 06（闲置快捐通道与 PDF/脱敏验真），后续 07/15 | `Donation*`、凭证生成类、对应 Mapper XML 与 Vue 页面 |
| D 易宸钰 | 模块 08/09/11（检索、推荐、数据看板）及对应 Vue 页面联调 | `frontend/` 中对应 Vue 页面及 `ItemSearch*` 等模块后端 |
| E 黄子贤 | 模块 12（后台审核与违规处置）、完善 10/14、项目说明文档 | `Admin*`、`Audit*`、`Report*`、`Notify`/`OperLog` 扩展、`docs-md/04-实现/` 说明文档 |

- **权限规则**：AI 开工前若未知使用者身份先简短确认；B/C/D/E 的 AI **只能修改自己归属的文件**，他人文件只读参考；仅组长（A）可跨文件统筹对齐。

## 四、编码与提交流程约束

- 写新函数、新业务规则前，先搜项目里有没有现成的（如 `DictConfigHolder`、`PermissionUtil`、`CreditService`、`NotifyService`、`PageQuery`），同一条规则只放一处。
- 提交被文件大小钩子（`.githooks/pre-commit`，5,000 token / 20 KB 上限）拒绝时，照报错把文件按功能拆开再提交；首次拉库后执行 `git config core.hooksPath .githooks` 启用钩子。
- **强制提交前验证**：改完代码先跑 `mvn test`（含架构守卫与全量 Mapper 绑定校验），再调用**只读子代理**做独立 Code Review（核对 `03-01` 接口与错误码、`#{}`、`BigDecimal`、`@Transactional(rollbackFor = Exception.class)`、鉴权与文件边界），修完 P0/P1 并复跑测试通过后再提交。

## 五、Git 无感化协作规范（由 AI 自动代劳）

1. **全员统一在 `main` 分支协作**，严守个人文件边界避免冲突。
2. **开工前先同步**：读取或修改文件前，先执行 `git status` 和 `git pull --rebase origin main`。
3. **精准提交，严禁 `git add .` / `git add -A`**：只暂存当前成员负责的具体文件路径，例如：
   ```sh
   git pull --rebase origin main
   git add "backend/src/main/java/com/csu/campusloop/service/DonationService.java"
   git commit -m "feat(06): 实现闲置快捐申请与审核 [邓屠政阳]"
   git push origin main
   ```
4. **安全红线**：严禁 `git push --force`、`git reset --hard` 或覆盖他人提交；遇 rebase 冲突立即停手保留本地修改并联系组长（蒋岳霖）。
