# 11 组后端 Java 编码约定（backend/AGENTS.md）

> 本文件仅约束 `backend/` 目录内的 Java SSM 代码实现，与仓库根目录 `AGENTS.md`（团队文档与 Git 协作规范）互补且不得冲突。

## 1. 包结构与基础类型契约

- 根包固定为 `com.csu.campusloop`，按 `controller` / `service` / `mapper` / `entity` / `vo` / `dto` / `config` / `util` / `interceptor` / `aspect` / `task` 分层组织。
- 所有主键与业务 ID 统一使用 `Integer`（对应 MySQL `INT`）。
- 所有金额字段统一使用 `BigDecimal`（对应 MySQL `decimal(10,2)`），严禁使用 `double` 或 `float`。
- 不引入 Spring Boot 与 Lombok，Entity/VO/DTO 统一手写 getter/setter/toString；禁止引入任何 `javax.servlet` 坐标。

## 2. 分层职责边界

- `Controller` 只负责参数校验、登录态/角色提取与响应封装，严禁编写业务规则或直接操作数据库。
- 全部业务规则、状态机流转、权限归属校验与并发控制一律下沉至 `Service`。
- 数据访问统一收口在 `Mapper` 接口与 XML 中，禁止在 Service 层拼接 SQL。

## 3. 统一返回、错误码与文件流约定

- 所有 JSON 接口，以及文件流接口在响应提交前的业务失败，统一返回 **HTTP 200** + `Result<T>{code, msg, data}`。
- 成功固定返回 `code=0, msg="ok"`；失败采用 4 位分域错误码 `1001–5002`，由 `@RestControllerAdvice` 全局异常处理器统一转换。
- 核销二维码 PNG、电子捐赠凭证 PDF、看板/台账 Excel 三个文件流接口成功时直接输出对应二进制流；若响应流已提交后发生异常，立即终止输出并记录错误日志，不再追加 JSON。

## 4. MyBatis 与 SQL 安全规范

- MyBatis XML 所有参数一律使用 `#{}` 占位符，严禁使用 `${}`。
- 动态排序字段（`orderBy`）必须经服务端白名单映射，并在 XML 中配合 `<choose>`/`<when>` 输出固定列名。
- 禁止使用 `select *`，查询必须显式列出字段并使用 `<resultMap>` 映射。

## 5. 事务与一致性红线

- 跨表写操作以及“以物易物”成对锁单/成对解锁，必须标注 `@Transactional(rollbackFor = Exception.class)`。
- 活动名额扣减以 MySQL 事务为唯一真源（Redis 仅前置预筛）；电子捐赠凭证目录 `certificate/` 严禁配置静态资源映射，仅允许鉴权流式下载。

## 6. 密码与敏感信息保护

- 用户密码全程使用 BCrypt（`jbcrypt`）不可逆哈希存储与校验，严禁明文存储或比对。
- 日志文件、控制台输出与接口响应中严禁出现密码字段、数据库口令或未脱敏隐私信息。

## 7. 修改前必读清单

- 修改任何业务模块前，必须先读取对应的 `Entity`、`Mapper XML`、`Service` 以及 `docs-md/03-设计/03-01 需求开发概要设计_V1.1.md` 接口清单与 `03-05 需求详细设计_V1.0.md` 对应章节。
- 仅修改自己认领模块的文件，完成后按根目录 `AGENTS.md` 精准 `git add` 提交，严禁 `git add .`。
