# Status

更新时间：2026-06-05

本文记录 `infra-skill-hub` 作为 `infra-dev-scaffolding` 下游复用项目的当前状态和验证证据。

## 阶段状态

| 阶段 | 状态 | 证据 |
|------|------|------|
| H0 骨架接入 | Ready | 已从 `infra-dev-scaffolding` 复制骨架，并通过自检、复制烟测、后端打包、前端构建和 clean dry-run |
| H1 Skill 注册中心 | Ready | `SkillRegistry` 后端 CRUD、前端列表、搜索、弹窗和路由已落地，并通过后端打包和前端构建 |
| H2 Skill 发现与调度 | Ready | `SkillDiscoveryController`、`SkillInvokeRequest`、`SkillInvokeResponse`、`SkillInvocationLog` 和 `SkillInvocationStatsVO` 已落地，提供发现、详情、统一调用入口和基础统计 |
| H3 MCP 与调用治理 | In progress | `SkillProtocolDispatcher`、`HttpSkillProtocolAdapter`、`McpSkillProtocolAdapter`、`InternalSkillProtocolAdapter`、`SkillProtocolProperties`、`SkillCredentialProperties`、`SkillCredentialResolver`、`SkillProtocolMetadataResolver`、`SkillProtocolOptions`、`SkillInvokeCallerContext`、`SkillGovernanceProperties`、`SkillGovernancePolicyApplyDefaultRequest`、`SkillGovernancePolicyBatchRequest`、`SkillGovernancePolicyTemplateVO`、`SkillGovernanceService`、`SkillGovernanceMetricsVO`、`SkillInvocationLogPageVO` 和前端 `SkillGovernance` 页面已落地，HTTP/MCP/INTERNAL Skill 支持真实调用，HTTP/MCP 支持全局默认、注册级 `protocolConfig` 和调用级 metadata 配置，调用前支持启停、白名单、日配额、失败熔断和请求身份头匹配，调用后支持审计、失败追踪、治理指标查询、策略批量管理和默认策略模板 |

## 当前证据链

本项目继承母版验证命令：

```bash
./scripts/check-template.sh
./scripts/smoke-copy.sh
(cd backend && mvn -q -DskipTests package)
(cd frontend && pnpm build)
(cd frontend && pnpm -s clean:dev)
```

继承自母版的关键契约：

- 前端包名、后端 `artifactId`、`spring.application.name` 必须一致。
- 后端列表响应字段使用 `records`、`current`、`size`、`total`。
- 前端删除请求使用项目 HTTP 工具的 `request.del`。
- 后端示例代码使用 `@ScaffoldSample` 标记，真实业务代码不要放入 `example` 包。
- H2 调用方入口统一放在 `/api/skill-discovery` 下，管理端 CRUD 继续保留在 `/api/skills`。
- H3 调度层使用 `SkillProtocolAdapter` 扩展协议适配器。
- Skill 注册模型新增 `protocolConfig`，用于保存注册级协议默认配置。
- HTTP Skill 通过 `HttpSkillProtocolAdapter` 向注册的 `endpoint` 发起 JSON POST，并记录 `t_skill_invocation_log`。
- MCP Skill 通过 `McpSkillProtocolAdapter` 向注册的 `endpoint` 发起 JSON-RPC `tools/call`，默认 tool 名使用 `skillCode`，可通过 `metadata.toolName` 覆盖。
- INTERNAL Skill 通过 `InternalSkillProtocolAdapter` 分发到 Spring 内部 `InternalSkillHandler`，`endpoint` 使用 handler 标识；内置诊断 handler 为 `SkillHubEchoInternalSkillHandler`，标识是 `skill-hub.echo`。
- HTTP/MCP 协议默认配置放在 `app.skill-protocol`，由 `SkillProtocolProperties` 承载；注册级 `protocolConfig` 作为默认 metadata，单次调用 metadata 通过 `SkillProtocolMetadataResolver` 覆盖注册级配置，支持 `timeoutMs` / `requestTimeoutMs`、`retryTimes`、`credentialRef`、`authorization`、`headers` 和 MCP `toolName`。
- HTTP/MCP 生产凭据放在 `app.skill-credentials`，由 `SkillCredentialProperties` 和 `SkillCredentialResolver` 承载；调用 metadata 可传 `credentialRef` 引用后端托管凭据。
- H3 治理策略统一放在 `/api/skill-governance/policies/{skillCode}`，调用前由 `SkillGovernanceService` 执行策略检查，策略数据落在 `t_skill_governance_policy`。
- `SkillGovernancePolicy` 支持启停、调用方白名单、每日配额、失败阈值和熔断打开时长。
- 调用方身份由 `SkillInvokeCallerContext` 承载，调用入口支持请求体 `callerId`，也支持从 `X-Skill-Caller-Id`、`X-User-Id`、`X-User-Name` 和 `X-User-Roles` 请求头补齐；白名单支持普通 callerId、`caller:service-a`、`user:1`、`userName:admin`、`role:R_ADMIN`。
- 策略批量管理放在 `/api/skill-governance/policies` 和 `/api/skill-governance/policies/batch/enabled`，由 `SkillGovernancePolicyBatchRequest` 承载批量启停请求，前端 `SkillPolicyDrawer` 可查看所有 Skill 的策略配置状态并批量启用或停用。
- 默认策略模板放在 `app.skill-governance.default-policy`，由 `SkillGovernanceProperties` 承载；后端通过 `/api/skill-governance/policies/default-template` 查看模板，通过 `/api/skill-governance/policies/batch/default-template` 批量应用模板，前端 `SkillPolicyDrawer` 可对选中的 Skill 应用默认策略模板。
- 调用审计与失败追踪统一放在 `/api/skill-governance/invocations`，响应继续使用 `records`、`current`、`size`、`total`。
- 调用日志详情放在 `/api/skill-governance/invocations/{id}`，不存在时返回 `SKILL_INVOCATION_LOG_NOT_FOUND`。
- 凭据引用脱敏查询放在 `/api/skill-governance/credentials`，由 `SkillCredentialSummaryVO` 只返回 `credentialRef`、启停、描述、是否配置 Authorization 和 Header 名称；Skill 注册弹窗可通过 `fetchGetSkillCredentials` 选择启用的凭据引用，并自动写入 `protocolConfig.credentialRef`。
- 治理指标统一放在 `/api/skill-governance/metrics`，由 `SkillGovernanceMetricsVO` 返回窗口期调用量、成功率、平均耗时、协议分布、高频 Skill 和最近失败。
- 前端调用治理页面挂载在 `/skills/governance`，通过 `SkillGovernanceMetricsPanel` 查看治理指标，通过 `SkillCredentialDrawer` 查看凭据引用，通过 `SkillPolicyDrawer` 批量管理策略和应用默认策略模板，通过 `SkillPolicyDialog` 维护单个治理策略，通过 `SkillInvocationDetailDialog` 查看调用详情。

## 当前发布判断

当前状态适合作为 `infra-skill-hub` 的工程骨架和 Skill Hub 早期领域能力起点。H0 / H1 / H2 已完成，H3 已开始。

还不适合作为完整 Skill Hub 发布，因为认证中心 / API Gateway 级权限校验和凭据生命周期管理仍需继续收口。

## 下一步

1. 梳理认证中心、API Gateway 与 Skill Hub 治理策略的职责边界。
2. 增加凭据生命周期管理。
3. 跑通 `./scripts/check-template.sh`、`mvn -q -DskipTests package` 和 `pnpm build`。
4. 记录需要回流到 `infra-dev-scaffolding` 的共性契约问题。
