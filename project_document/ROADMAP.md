# Roadmap

## 定位

`infra-skill-hub` 是 Anjing 开源体系中的 AI Skill 基础设施项目。

它不直接实现某个具体 Agent，而是为后续 Agent 和业务系统提供 Skill 注册、发现、调度和治理能力。项目从 `infra-dev-scaffolding` 派生，继承工程骨架和 AI 协作资产，再逐步沉淀 Skill Hub 的领域模块。

## 目标

1. Skill 注册：维护 Skill 元信息、版本、输入输出 Schema、标签、状态和可见范围。
2. Skill 发现：提供面向应用和 Agent 的搜索、筛选、分类和推荐入口。
3. Skill 调度：定义统一调用协议，屏蔽 HTTP、MCP 或内部服务的实现差异。
4. 调用治理：支持权限、配额、审计、调用统计、错误追踪和熔断策略。
5. 可复用工程：将从 `infra-dev-scaffolding` 继承的前后端骨架、Rules 和 Prompts 保持可验证。

## 非目标

- 不在本项目里实现所有具体 Skill。
- 不替代认证中心、API 网关或 LLM 网关。
- 不把 Agent 的业务流程、知识库检索或客服会话逻辑塞进 Skill Hub。
- 不牺牲注册、发现和调度边界去追求功能堆叠。

## 阶段规划

### H0: 骨架接入

目标：从 `infra-dev-scaffolding` 初始化出可构建、可自检的 Skill Hub 工程。

验收：
- 前端包名、后端 `artifactId`、`spring.application.name` 都是 `infra-skill-hub`。
- 默认数据库名是 `infra_skill_hub`。
- `./scripts/check-template.sh` 通过。
- `frontend` 通过 `pnpm build`。
- `backend` 通过 `mvn -q -DskipTests package`。

### H1: Skill 注册中心

目标：落地第一组 Skill 元信息管理能力。

验收：
- 后端生成 `SkillRegistry` CRUD 模块。
- 前端生成 Skill 列表、搜索、新增/编辑弹窗。
- Skill 字段包含名称、编码、描述、协议、入口地址、版本、标签、状态和可见范围。
- 列表响应继续使用 `records`、`current`、`size`、`total`。

### H2: Skill 发现与调度

目标：让应用和 Agent 可以发现并调用 Skill。

验收：
- 提供 Skill 查询和详情 API。
- 提供统一调用入口。
- 定义调用请求、响应和错误码规范。
- 记录调用日志和基础统计。

### H3: MCP 与调用治理

目标：接入标准协议和治理能力。

验收：
- 梳理 MCP 接入边界。
- 支持权限、配额、调用审计和失败追踪。
- 明确哪些能力留在 Skill Hub，哪些能力应交给 API Gateway、Auth 或 LLM Gateway。

## 当前优先级

当前阶段状态见 `project_document/STATUS.md`。

1. 保持 H0 / H1 / H2 验证链路稳定：自检、复制烟测、后端打包、前端构建。
2. 推进 H3：HTTP 调用适配器、MCP JSON-RPC `tools/call` 适配器、INTERNAL Handler 适配器、生产协议 timeout/retry/auth 配置、注册级 `protocolConfig`、credentialRef 凭据托管与选择体验、请求身份头权限联动、第一版治理策略、策略批量管理、默认策略模板、调用审计查询、治理指标看板和前端治理页面已落地，下一步梳理认证中心 / API Gateway 职责边界和凭据生命周期。
3. 将复用过程中发现的共性类型、路由、环境变量和 Prompt 契约问题回流到 `infra-dev-scaffolding`。

## 成功标准

当一个 Agent 或业务应用需要调用 AI 能力时，开发者应该能够：

1. 在 Skill Hub 中注册 Skill。
2. 通过搜索或筛选发现合适的 Skill。
3. 通过统一协议发起调用。
4. 在治理页查看调用质量、失败追踪和高频 Skill。
5. 使用 `credentialRef` 引用后端托管凭据，避免调用请求携带明文密钥。
6. 在 Skill 注册时沉淀默认协议配置，只在单次调用时覆盖必要参数。
7. 通过 `X-User-Roles` 等请求身份头与 `role:R_ADMIN` 这类治理白名单 token 进行权限联动。
8. 在治理页批量查看和启停 Skill 治理策略。
9. 通过默认策略模板批量初始化或重置 Skill 治理策略。
10. 查看调用结果、失败原因、配额和审计记录。
