# Agent 模块规则

- 以父仓库 `AGENTS.md` 和 `docs/architecture/layering.md` 为准。
- interface、application、domain、infrastructure、core 的跨层入参与返回值必须使用接收/调用方自己的值对象；只有单个标量、ID 或枚举例外。
- 所有 DTO、PO、VO、Command、Query、Result、Row、Record、Criteria、领域模型和枚举统一放入各层 `model.<capability>` 子包，Service/Repository 包只保留行为和适配代码。
- 单个值对象只承载一个业务能力，禁止聚合多个不同能力的领域实体、聚合根或无关输入；跨能力只组合各能力的只读结果。
- application 只编排用例、事务、Port、domain 和 core；domain 实现原子业务规则，不调用本模块 application/interface。
- application 不直接依赖 infrastructure 配置、Spring AI、Mapper 或数据库实现；技术能力通过 application Port。
- domain 不包含 MyBatis 注解；持久化 Row/Criteria/Record 归 infrastructure，domain/infrastructure 之间使用 MapStruct assembler。
- `core.engine`、`core.model`、`core.context`、`core.prompt`、`core.spi` 不依赖外层；只有 `core.assembler` 可以依赖 application。
- 自定义 tools、MCP、子代理和工具循环扩展暂缓。
