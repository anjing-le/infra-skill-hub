# infra-skill-hub

> 类型：AI infra | 定位：AI 能力注册、发现与调度中心

`infra-skill-hub` 是 Anjing 开源体系里的 Skill 基础设施项目。

它负责统一管理 AI Skill 的元信息、版本、调用协议和治理策略，让 Agent、业务应用或外部系统可以按需发现并调用能力，而不用关心每个 Skill 的具体实现方式。

本项目从 `infra-dev-scaffolding` 初始化，继承了可启动的前后端骨架、统一响应/异常/权限基础、Cursor Rules 和 Prompts。后续迭代会围绕 Skill 注册中心、发现搜索、调度协议、调用治理和 MCP 接入展开。

## 技术栈

- Vue 3.5 + TypeScript + Vite 7（前端）
- Spring Boot 3.4.5 + MySQL（后端）
- Redis / Redisson（可选缓存、限流和分布式锁）

## 项目目标

- Skill 注册：管理 Skill 元信息、版本、输入输出 Schema、标签和可见范围。
- Skill 发现：支持按名称、标签、能力类型、协议和状态搜索。
- Skill 调度：提供统一调用协议，屏蔽 Skill 实现差异。
- 调用治理：支持权限、配额、审计、调用量统计和错误追踪。
- 协议接入：优先兼容 HTTP API，后续支持 MCP 等标准协议。

## 当前状态

工程骨架已从 `infra-dev-scaffolding` 接入，项目名、后端 artifact、Spring application name、数据库名和前端包名已切换为 `infra-skill-hub`。

当前已落地第一组 `SkillRegistry` 领域模块，包含后端 CRUD、前端 API、列表页、搜索组件、新增/编辑弹窗和路由。

H2 已补齐面向调用方的 `SkillDiscoveryController`，提供 Skill 发现列表、按编码详情、统一调用入口和基础调用统计。

H3 已开始抽象 `SkillProtocolAdapter` 调度层，HTTP Skill 会通过 `HttpSkillProtocolAdapter` 向注册的 `endpoint` 发起 JSON POST 调用；MCP Skill 会通过 `McpSkillProtocolAdapter` 向注册的 `endpoint` 发起 JSON-RPC `tools/call` 调用；INTERNAL Skill 会通过 `InternalSkillProtocolAdapter` 分发给 Spring 内部 `InternalSkillHandler`。三类协议都会把成功、失败、耗时和错误信息写入调用日志。

HTTP/MCP 协议调用已接入 `SkillProtocolProperties` 和 `SkillProtocolMetadataResolver`。全局默认值通过 `app.skill-protocol` 配置，Skill 注册时可在 `protocolConfig` 中配置默认 `timeoutMs` / `requestTimeoutMs`、`retryTimes`、`credentialRef`、`authorization`、`headers` 和 MCP `toolName`，单次调用 `metadata` 可继续覆盖注册级配置。生产凭据优先通过 `app.skill-credentials` 托管，调用方只传 `credentialRef`，治理侧通过 `/api/skill-governance/credentials` 返回脱敏凭据引用列表，Skill 注册弹窗可直接选择凭据引用并写入 `protocolConfig`。

调用治理第一版也已落地：`SkillGovernancePolicy` 支持启停、调用方白名单、每日配额和失败熔断，调用入口会在真实 dispatch 前执行策略检查。调用方身份支持请求体 `callerId`，也支持从 `X-Skill-Caller-Id`、`X-User-Id`、`X-User-Name` 和 `X-User-Roles` 请求头补齐；白名单可写普通 callerId，也可写 `caller:service-a`、`user:1`、`userName:admin`、`role:R_ADMIN` 这类权限 token。治理侧新增 `/api/skill-governance/policies`、`/api/skill-governance/policies/default-template`、`/api/skill-governance/policies/batch/enabled` 和 `/api/skill-governance/policies/batch/default-template`，前端 `SkillPolicyDrawer` 支持策略批量管理、批量启停和应用默认策略模板。

调用审计与失败追踪也提供后端入口：`/api/skill-governance/invocations` 支持按 Skill、协议、调用方、请求标识、状态和时间范围检索调用日志，详情可通过 `/api/skill-governance/invocations/{id}` 查看。治理指标入口 `/api/skill-governance/metrics` 提供窗口期调用量、成功率、平均耗时、协议分布、高频 Skill 和最近失败。前端已新增调用治理页面，用于查看治理指标、凭据引用、调用日志、日志详情和维护 Skill 治理策略。

## 端口

| 模块 | 默认端口 | 说明 |
|------|----------|------|
| frontend | `13006` | Vite dev server |
| backend | `18080` | Spring Boot API |

## 快速开始

### 前端

```bash
cd frontend
pnpm install
pnpm dev
```

打开 `http://localhost:13006`，点击“游客访问”进入工作台。

### 后端

```bash
cd backend
mvn spring-boot:run
```

后端默认连接 `infra_skill_hub` 数据库。复制或参考 `backend/.env.example` 配置本地数据库、Druid 和 Redis 参数。

## 验证

```bash
./scripts/check-template.sh
```

```bash
./scripts/smoke-copy.sh
```

```bash
cd frontend
pnpm build
```

```bash
cd backend
mvn -q -DskipTests package
```

## 项目文档

- [项目路线图](./project_document/ROADMAP.md)
- [当前状态](./project_document/STATUS.md)
- [发布检查清单](./project_document/RELEASE_CHECKLIST.md)
- [复制为新项目指南](./project_document/COPY_GUIDE.md)
- [模板边界说明](./project_document/TEMPLATE_BOUNDARIES.md)
- [AI 资产清单](./project_document/AI_ASSETS.md)
- [教学资料](./docs/teaching/README.md)
- [贡献说明](./CONTRIBUTING.md)

## License

MIT. 前端工程基于 Art Design Pro 定制，保留 `frontend/LICENSE` 中的上游许可说明。
