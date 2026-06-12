#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

fail() {
  echo "check-template: $*" >&2
  exit 1
}

require_file() {
  local file="$1"
  [[ -f "$file" ]] || fail "missing required file: $file"
}

require_file README.md
require_file LICENSE
require_file CONTRIBUTING.md
require_file project_document/ROADMAP.md
require_file project_document/STATUS.md
require_file project_document/RELEASE_CHECKLIST.md
require_file project_document/COPY_GUIDE.md
require_file project_document/TEMPLATE_BOUNDARIES.md
require_file project_document/AI_ASSETS.md
require_file docs/teaching/04-notice-module-demo.md
require_file backend/.env.example
require_file backend/src/main/resources/application.yml
require_file frontend/package.json
require_file frontend/LICENSE
require_file frontend/.env
require_file frontend/.env.development
require_file frontend/.env.production

status_doc='project_document/STATUS.md'
for token in \
  '2026-06-05' \
  'H0 骨架接入' \
  'H1 Skill 注册中心 | Ready' \
  'H2 Skill 发现与调度 | Ready' \
  'H3 MCP 与调用治理 | In progress' \
  'infra-dev-scaffolding' \
  'SkillRegistry' \
  'SkillDiscoveryController' \
  'SkillInvocationLog' \
  'SkillInvokeRequest' \
  'SkillInvokeCallerContext' \
  'SkillInvokeResponse' \
  'SkillInvocationStatsVO' \
  'SkillProtocolDispatcher' \
  'SkillProtocolAdapter' \
  'SkillProtocolProperties' \
  'SkillCredentialProperties' \
  'SkillGovernanceProperties' \
  'SkillCredentialResolver' \
  'SkillProtocolMetadataResolver' \
  'SkillProtocolOptions' \
  'HttpSkillProtocolAdapter' \
  'McpSkillProtocolAdapter' \
  'InternalSkillProtocolAdapter' \
  'InternalSkillHandler' \
  'SkillHubEchoInternalSkillHandler' \
  'skill-hub.echo' \
  'SkillGovernancePolicy' \
  'SkillGovernancePolicyApplyDefaultRequest' \
  'SkillGovernancePolicyBatchRequest' \
  'SkillGovernanceService' \
  'SkillGovernancePolicyTemplateVO' \
  'SkillGovernanceMetricsVO' \
  'SkillCredentialSummaryVO' \
  'SkillInvocationLogPageVO' \
  'SkillGovernance' \
  'SkillGovernanceMetricsPanel' \
  'SkillCredentialDrawer' \
  'SkillPolicyDialog' \
  'SkillPolicyDrawer' \
  'SkillInvocationDetailDialog' \
  '/api/skill-governance' \
  '/api/skill-governance/policies/default-template' \
  '/api/skill-governance/policies/batch/default-template' \
  '/api/skill-governance/policies/batch/enabled' \
  '/api/skill-governance/credentials' \
  '/api/skill-governance/metrics' \
  '/api/skill-governance/invocations' \
  '/skills/governance' \
  '/api/skill-discovery' \
  'app.skill-protocol' \
  'app.skill-credentials' \
  'protocolConfig' \
  'credentialRef' \
  'X-User-Roles' \
  'role:R_ADMIN' \
  '策略批量管理' \
  '默认策略模板' \
  'requestTimeoutMs' \
  'retryTimes' \
  'authorization' \
  't_skill_invocation_log' \
  't_skill_governance_policy' \
  './scripts/check-template.sh' \
  './scripts/smoke-copy.sh' \
  'mvn -q -DskipTests package' \
  'pnpm build' \
  'pnpm -s clean:dev' \
  'records' \
  'request.del' \
  'infra-skill-hub'
do
  rg -q --fixed-strings "$token" "$status_doc" \
    || fail "status document is missing required token: $token"
done

for file in \
  backend/src/main/java/com/anjing/entity/SkillRegistry.java \
  backend/src/main/java/com/anjing/repository/SkillRegistryRepository.java \
  backend/src/main/java/com/anjing/repository/SkillInvocationLogRepository.java \
  backend/src/main/java/com/anjing/repository/SkillGovernancePolicyRepository.java \
  backend/src/main/java/com/anjing/config/properties/SkillProtocolProperties.java \
  backend/src/main/java/com/anjing/config/properties/SkillCredentialProperties.java \
  backend/src/main/java/com/anjing/config/properties/SkillGovernanceProperties.java \
  backend/src/main/java/com/anjing/service/SkillRegistryService.java \
  backend/src/main/java/com/anjing/controller/SkillRegistryController.java \
  backend/src/main/java/com/anjing/controller/SkillDiscoveryController.java \
  backend/src/main/java/com/anjing/controller/SkillGovernanceController.java \
  backend/src/main/java/com/anjing/model/request/SkillRegistryRequest.java \
  backend/src/main/java/com/anjing/model/request/SkillRegistrySearchRequest.java \
  backend/src/main/java/com/anjing/model/request/SkillInvokeRequest.java \
  backend/src/main/java/com/anjing/model/request/SkillInvokeCallerContext.java \
  backend/src/main/java/com/anjing/model/request/SkillGovernancePolicyRequest.java \
  backend/src/main/java/com/anjing/model/request/SkillGovernancePolicyApplyDefaultRequest.java \
  backend/src/main/java/com/anjing/model/request/SkillGovernancePolicyBatchRequest.java \
  backend/src/main/java/com/anjing/model/request/SkillInvocationLogSearchRequest.java \
  backend/src/main/java/com/anjing/model/response/SkillRegistryVO.java \
  backend/src/main/java/com/anjing/model/response/SkillRegistryPageVO.java \
  backend/src/main/java/com/anjing/model/response/SkillInvokeResponse.java \
  backend/src/main/java/com/anjing/model/response/SkillInvocationStatsVO.java \
  backend/src/main/java/com/anjing/model/response/SkillCredentialSummaryVO.java \
  backend/src/main/java/com/anjing/model/response/SkillGovernanceMetricsVO.java \
  backend/src/main/java/com/anjing/model/response/SkillGovernancePolicyVO.java \
  backend/src/main/java/com/anjing/model/response/SkillGovernancePolicyTemplateVO.java \
  backend/src/main/java/com/anjing/model/response/SkillInvocationLogVO.java \
  backend/src/main/java/com/anjing/model/response/SkillInvocationLogPageVO.java \
  backend/src/main/java/com/anjing/model/errorcode/SkillRegistryErrorCode.java \
  backend/src/main/java/com/anjing/entity/SkillGovernancePolicy.java \
  backend/src/main/java/com/anjing/skill/SkillDispatchContext.java \
  backend/src/main/java/com/anjing/skill/SkillDispatchResult.java \
  backend/src/main/java/com/anjing/skill/SkillProtocolOptions.java \
  backend/src/main/java/com/anjing/skill/SkillCredentialResolver.java \
  backend/src/main/java/com/anjing/skill/SkillProtocolMetadataResolver.java \
  backend/src/main/java/com/anjing/skill/SkillProtocolAdapter.java \
  backend/src/main/java/com/anjing/skill/SkillProtocolDispatcher.java \
  backend/src/main/java/com/anjing/skill/HttpSkillProtocolAdapter.java \
  backend/src/main/java/com/anjing/skill/McpSkillProtocolAdapter.java \
  backend/src/main/java/com/anjing/skill/InternalSkillProtocolAdapter.java \
  backend/src/main/java/com/anjing/skill/internal/InternalSkillHandler.java \
  backend/src/main/java/com/anjing/skill/internal/SkillHubEchoInternalSkillHandler.java \
  backend/src/main/java/com/anjing/skill/governance/SkillGovernanceDecision.java \
  backend/src/main/java/com/anjing/skill/governance/SkillGovernanceService.java \
  frontend/src/api/skill-registry.ts \
  frontend/src/api/model/skillRegistryModel.ts \
  frontend/src/api/skill-governance.ts \
  frontend/src/api/model/skillGovernanceModel.ts \
  frontend/src/router/modules/skill-registry.ts \
  frontend/src/views/skill-registry/index.vue \
  frontend/src/views/skill-registry/components/SkillRegistryDialog.vue \
  frontend/src/views/skill-registry/modules/skill-registry-search.vue \
  frontend/src/views/skill-governance/index.vue \
  frontend/src/views/skill-governance/components/SkillGovernanceMetricsPanel.vue \
  frontend/src/views/skill-governance/components/SkillCredentialDrawer.vue \
  frontend/src/views/skill-governance/components/SkillPolicyDialog.vue \
  frontend/src/views/skill-governance/components/SkillPolicyDrawer.vue \
  frontend/src/views/skill-governance/components/SkillInvocationDetailDialog.vue \
  frontend/src/views/skill-governance/modules/skill-invocation-search.vue
do
  require_file "$file"
done

for token in \
  'records' \
  'current' \
  'size' \
  'total'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/model/response/SkillRegistryPageVO.java \
    || fail "SkillRegistryPageVO is missing required pagination token: $token"
done
for token in \
  'protocolConfig' \
  'setProtocolConfig' \
  'getProtocolConfig'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/entity/SkillRegistry.java backend/src/main/java/com/anjing/model/request/SkillRegistryRequest.java backend/src/main/java/com/anjing/model/response/SkillRegistryVO.java backend/src/main/java/com/anjing/service/SkillRegistryService.java \
    || fail "Skill registry protocolConfig chain is missing required token: $token"
done

rg -q --fixed-strings 'request.del' frontend/src/api/skill-registry.ts \
  || fail "SkillRegistry API must use request.del for delete"
rg -q --fixed-strings 'skillRegistryRoutes' frontend/src/router/modules/index.ts \
  || fail "SkillRegistry route module must be registered"
for token in \
  'SkillGovernance' \
  '/skill-governance/index' \
  '调用治理'
do
  rg -q --fixed-strings "$token" frontend/src/router/modules/skill-registry.ts \
    || fail "Skill governance route is missing required token: $token"
done
for token in \
  '/api/skill-discovery' \
  '/invoke' \
  '/stats' \
  'SkillInvokeCallerContext' \
  'X-Skill-Caller-Id' \
  'X-User-Id' \
  'X-User-Roles'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/controller/SkillDiscoveryController.java \
    || fail "SkillDiscoveryController is missing required token: $token"
done
for token in \
  'SkillInvocationLog' \
  'SkillInvokeResponse' \
  'SkillInvocationStatsVO' \
  'discover' \
  'invoke' \
  'resolveCallerId' \
  'SkillInvokeCallerContext'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/service/SkillRegistryService.java \
    || fail "SkillRegistryService is missing H2 token: $token"
done
for token in \
  'identityTokens' \
  'caller:' \
  'user:' \
  'userName:' \
  'role:'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/model/request/SkillInvokeCallerContext.java \
    || fail "SkillInvokeCallerContext is missing identity token: $token"
done
for token in \
  'countBySkillCode' \
  'countBySkillCodeAndStatus' \
  'findFirstBySkillCodeOrderByCreateTimeDesc' \
  'countDistinctSkillCodeSince' \
  'countDistinctCallerIdSince' \
  'summarizeByProtocolSince' \
  'summarizeTopSkillsSince' \
  'findRecentFailures'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/repository/SkillInvocationLogRepository.java \
    || fail "SkillInvocationLogRepository is missing stats token: $token"
done
for token in \
  'skillProtocolDispatcher.dispatch' \
  'skillGovernanceService.inspectBeforeInvoke' \
  'skillGovernanceService.recordFailure' \
  'skillGovernanceService.recordSuccess' \
  'noRollbackFor = BizException.class'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/service/SkillRegistryService.java \
    || fail "SkillRegistryService is missing H3 dispatch token: $token"
done
for token in \
  'HttpClient' \
  'POST' \
  'X-Skill-Hub-Request-Id' \
  'SkillDispatchResult.failure' \
  'SkillProtocolMetadataResolver' \
  'readMergedMetadata' \
  'sendWithRetry' \
  'Authorization'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/skill/HttpSkillProtocolAdapter.java \
    || fail "HttpSkillProtocolAdapter is missing required token: $token"
done
for token in \
  'METHOD_TOOLS_CALL = "tools/call"' \
  '"jsonrpc", "2.0"' \
  'metadataNode.hasNonNull("toolName")' \
  'SkillProtocolMetadataResolver' \
  'readMergedMetadata' \
  'sendWithRetry' \
  'Authorization' \
  'MCP tools/call 返回错误'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/skill/McpSkillProtocolAdapter.java \
    || fail "McpSkillProtocolAdapter is missing required token: $token"
done
for token in \
  'connectTimeoutMs' \
  'requestTimeoutMs' \
  'retryTimes'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/config/properties/SkillProtocolProperties.java \
    || fail "SkillProtocolProperties is missing required token: $token"
done
for token in \
  'items' \
  'authorization' \
  'headers'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/config/properties/SkillCredentialProperties.java \
    || fail "SkillCredentialProperties is missing required token: $token"
done
for token in \
  'credentialRef' \
  'readMergedMetadata' \
  'mergeObject' \
  'requestTimeoutMs' \
  'timeoutMs' \
  'retryTimes' \
  'authorization' \
  'headers' \
  'MAX_RETRY_TIMES'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/skill/SkillProtocolMetadataResolver.java \
    || fail "SkillProtocolMetadataResolver is missing required token: $token"
done
for token in \
  'applyCredentialRef' \
  'listSummaries' \
  'SkillCredentialSummaryVO' \
  'Skill credentialRef 未配置' \
  'Skill credentialRef 已停用'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/skill/SkillCredentialResolver.java \
    || fail "SkillCredentialResolver is missing required token: $token"
done
for token in \
  'app:' \
  'skill-protocol:' \
  'skill-credentials:' \
  'SKILL_CREDENTIAL_DEFAULT_HTTP_AUTHORIZATION' \
  'SKILL_CREDENTIAL_DEFAULT_HTTP_API_KEY' \
  'SKILL_HTTP_REQUEST_TIMEOUT_MS' \
  'SKILL_HTTP_RETRY_TIMES' \
  'SKILL_MCP_REQUEST_TIMEOUT_MS' \
  'SKILL_MCP_RETRY_TIMES'
do
  rg -q --fixed-strings "$token" backend/src/main/resources/application.yml \
    || fail "application.yml is missing skill protocol config token: $token"
done
for token in \
  'PROTOCOL = "INTERNAL"' \
  'internalSkillHandlers' \
  'InternalSkillHandler' \
  'INTERNAL Skill handler 未找到'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/skill/InternalSkillProtocolAdapter.java \
    || fail "InternalSkillProtocolAdapter is missing required token: $token"
done
for token in \
  'skill-hub.echo' \
  'SkillDispatchResult.success' \
  'ECHOED'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/skill/internal/SkillHubEchoInternalSkillHandler.java \
    || fail "SkillHubEchoInternalSkillHandler is missing required token: $token"
done
for token in \
  'SkillProtocolAdapter' \
  'orElseGet' \
  'Skill 协议暂未接入真实适配器'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/skill/SkillProtocolDispatcher.java \
    || fail "SkillProtocolDispatcher is missing required token: $token"
done
for token in \
  '/api/skill-governance' \
  '/policies/default-template' \
  '/policies/batch/default-template' \
  '/policies' \
  '/policies/batch/enabled' \
  '/policies/{skillCode}' \
  'SkillGovernancePolicyApplyDefaultRequest' \
  'SkillGovernancePolicyRequest' \
  'SkillGovernancePolicyBatchRequest' \
  '/credentials' \
  'SkillCredentialSummaryVO' \
  '/metrics' \
  'SkillGovernanceMetricsVO' \
  '/invocations' \
  '/invocations/{id}' \
  'SkillInvocationLogSearchRequest' \
  'SkillInvocationLogPageVO'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/controller/SkillGovernanceController.java \
    || fail "SkillGovernanceController is missing required token: $token"
done
for token in \
  'defaultPolicyTemplate' \
  'batchApplyDefaultPolicy' \
  'applyDefaultPolicy' \
  'listPolicies' \
  'batchUpdateEnabled' \
  'listInvocations' \
  'invocationDetail' \
  'buildInvocationSpecification' \
  'inspectBeforeInvoke' \
  'recordFailure' \
  'recordSuccess' \
  'credentials' \
  'metrics' \
  'summarizeByProtocolSince' \
  'summarizeTopSkillsSince' \
  'findRecentFailures' \
  'countBySkillCodeAndCreateTimeAfter' \
  'countBySkillCodeAndStatusAndCreateTimeAfter' \
  'countDistinctSkillCodeSince' \
  'identityTokens' \
  '调用方不在 Skill 白名单内' \
  'Skill 每日调用配额已用尽' \
  'Skill 熔断中'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/skill/governance/SkillGovernanceService.java \
    || fail "SkillGovernanceService is missing required governance token: $token"
done
for token in \
  'skill-governance:' \
  'default-policy' \
  'SKILL_GOVERNANCE_DEFAULT_ENABLED' \
  'SKILL_GOVERNANCE_DEFAULT_CIRCUIT_OPEN_MINUTES'
do
  rg -q --fixed-strings "$token" backend/src/main/resources/application.yml \
    || fail "application.yml is missing governance default template token: $token"
done
for token in \
  'defaultPolicy' \
  'allowedCallerIds' \
  'dailyQuota' \
  'failureThreshold' \
  'circuitOpenMinutes'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/config/properties/SkillGovernanceProperties.java \
    || fail "SkillGovernanceProperties is missing default template token: $token"
done
for token in \
  'SkillGovernancePolicyTemplateVO' \
  'DefaultPolicy' \
  'circuitOpenMinutes'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/model/response/SkillGovernancePolicyTemplateVO.java \
    || fail "SkillGovernancePolicyTemplateVO is missing token: $token"
done
for token in \
  'findBySkillCodeIn'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/repository/SkillGovernancePolicyRepository.java backend/src/main/java/com/anjing/repository/SkillRegistryRepository.java \
    || fail "Skill governance repositories are missing batch token: $token"
done
for token in \
  'skillName' \
  'protocol' \
  'skillStatus' \
  'configured' \
  'defaultFor(SkillRegistry'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/model/response/SkillGovernancePolicyVO.java \
    || fail "SkillGovernancePolicyVO is missing policy list token: $token"
done
for token in \
  'records' \
  'current' \
  'size' \
  'total'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/model/response/SkillInvocationLogPageVO.java \
    || fail "SkillInvocationLogPageVO is missing required pagination token: $token"
done
for token in \
  'credentialRef' \
  'hasAuthorization' \
  'headerNames'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/model/response/SkillCredentialSummaryVO.java \
    || fail "SkillCredentialSummaryVO is missing required token: $token"
done
for token in \
  'totalCalls' \
  'todayCalls' \
  'successRate' \
  'averageDurationMs' \
  'protocolStats' \
  'topSkills' \
  'recentFailures'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/model/response/SkillGovernanceMetricsVO.java \
    || fail "SkillGovernanceMetricsVO is missing required metrics token: $token"
done
for token in \
  'SKILL_GOVERNANCE_REJECTED' \
  '2204' \
  'SKILL_INVOCATION_LOG_NOT_FOUND' \
  '2205'
do
  rg -q --fixed-strings "$token" backend/src/main/java/com/anjing/model/errorcode/SkillRegistryErrorCode.java \
    || fail "SkillRegistryErrorCode is missing governance token: $token"
done
for token in \
  'fetchGetSkillGovernancePolicyTemplate' \
  'fetchGetSkillGovernancePolicies' \
  'fetchGetSkillGovernancePolicy' \
  'fetchSaveSkillGovernancePolicy' \
  'fetchBatchUpdateSkillGovernancePolicies' \
  'fetchApplyDefaultSkillGovernancePolicies' \
  'fetchGetSkillCredentials' \
  'fetchGetSkillGovernanceMetrics' \
  'fetchGetSkillInvocationLogs' \
  'fetchGetSkillInvocationLogDetail'
do
  rg -q --fixed-strings "$token" frontend/src/api/skill-governance.ts \
    || fail "Skill governance API is missing token: $token"
done
for token in \
  'SkillInvocationLogList' \
  'SkillInvocationLogSearchParams' \
  'SkillCredentialSummary' \
  'SkillGovernancePolicy' \
  'SkillGovernancePolicyBatchUpdateParams' \
  'SkillGovernancePolicyTemplate' \
  'SkillGovernancePolicyApplyDefaultParams' \
  'configured' \
  'SkillGovernanceMetrics'
do
  rg -q --fixed-strings "$token" frontend/src/api/model/skillGovernanceModel.ts \
    || fail "Skill governance model is missing token: $token"
done
for token in \
  'protocolConfig' \
  'CreateSkillRegistryParams'
do
  rg -q --fixed-strings "$token" frontend/src/api/model/skillRegistryModel.ts \
    || fail "Skill registry model is missing token: $token"
done
for token in \
  '协议配置' \
  'protocolConfig' \
  'credentialRef' \
  'fetchGetSkillCredentials' \
  'selectedCredentialRef' \
  'readCredentialRefFromProtocolConfig'
do
  rg -q --fixed-strings "$token" frontend/src/views/skill-registry/components/SkillRegistryDialog.vue \
    || fail "Skill registry dialog is missing protocolConfig token: $token"
done
for token in \
  'X-User-Id' \
  'X-User-Name' \
  'X-User-Roles'
do
  rg -q --fixed-strings "$token" frontend/src/utils/http/index.ts \
    || fail "HTTP request identity headers are missing token: $token"
done
for token in \
  'SkillInvocationSearch' \
  'SkillGovernanceMetricsPanel' \
  'SkillCredentialDrawer' \
  'SkillPolicyDialog' \
  'SkillPolicyDrawer' \
  'SkillInvocationDetailDialog' \
  'fetchGetSkillGovernanceMetrics' \
  'fetchGetSkillInvocationLogs'
do
  rg -q --fixed-strings "$token" frontend/src/views/skill-governance/index.vue \
    || fail "Skill governance page is missing token: $token"
done
for token in \
  'fetchGetSkillGovernancePolicies' \
  'fetchBatchUpdateSkillGovernancePolicies' \
  'fetchGetSkillGovernancePolicyTemplate' \
  'fetchApplyDefaultSkillGovernancePolicies' \
  '应用默认模板' \
  'templateSummary' \
  '批量启用' \
  '批量停用' \
  'configured' \
  'defineExpose'
do
  rg -q --fixed-strings "$token" frontend/src/views/skill-governance/components/SkillPolicyDrawer.vue \
    || fail "Skill policy drawer is missing token: $token"
done
for token in \
  'fetchGetSkillCredentials' \
  'credentialRef' \
  'hasAuthorization' \
  'headerNames'
do
  rg -q --fixed-strings "$token" frontend/src/views/skill-governance/components/SkillCredentialDrawer.vue \
    || fail "Skill credential drawer is missing token: $token"
done
for token in \
  'metricCards' \
  'protocolStats' \
  'topSkills' \
  'recentFailures' \
  'ElRadioGroup'
do
  rg -q --fixed-strings "$token" frontend/src/views/skill-governance/components/SkillGovernanceMetricsPanel.vue \
    || fail "Skill governance metrics panel is missing token: $token"
done
for token in \
  'fetchGetSkillGovernancePolicy' \
  'fetchSaveSkillGovernancePolicy'
do
  rg -q --fixed-strings "$token" frontend/src/views/skill-governance/components/SkillPolicyDialog.vue \
    || fail "Skill policy dialog is missing token: $token"
done
for token in \
  'caller:service-a' \
  'user:1' \
  'userName:admin' \
  'role:R_ADMIN'
do
  rg -q --fixed-strings "$token" frontend/src/views/skill-governance/components/SkillPolicyDialog.vue \
    || fail "Skill policy dialog is missing identity hint: $token"
done
if rg -n '@ScaffoldSample' \
  backend/src/main/java/com/anjing/entity/SkillRegistry.java \
  backend/src/main/java/com/anjing/entity/SkillInvocationLog.java \
  backend/src/main/java/com/anjing/entity/SkillGovernancePolicy.java \
  backend/src/main/java/com/anjing/repository/SkillRegistryRepository.java \
  backend/src/main/java/com/anjing/repository/SkillInvocationLogRepository.java \
  backend/src/main/java/com/anjing/repository/SkillGovernancePolicyRepository.java \
  backend/src/main/java/com/anjing/service/SkillRegistryService.java \
  backend/src/main/java/com/anjing/controller/SkillRegistryController.java \
  backend/src/main/java/com/anjing/controller/SkillDiscoveryController.java \
  backend/src/main/java/com/anjing/controller/SkillGovernanceController.java \
  backend/src/main/java/com/anjing/skill
then
  fail "SkillRegistry business code must not be marked with @ScaffoldSample"
fi

for token in \
  'MIT License' \
  'Anjing Contributors'
do
  rg -q --fixed-strings "$token" LICENSE \
    || fail "root LICENSE is missing required token: $token"
done

for token in \
  './scripts/check-template.sh' \
  './scripts/smoke-copy.sh' \
  'project_document/STATUS.md' \
  'frontend/LICENSE' \
  'Art Design Pro'
do
  rg -q --fixed-strings "$token" CONTRIBUTING.md \
    || fail "CONTRIBUTING.md is missing required token: $token"
done

project_info="$(
  node -e '
    const fs = require("fs");
    const pkg = JSON.parse(fs.readFileSync("frontend/package.json", "utf8"));
    const pom = fs.readFileSync("backend/pom.xml", "utf8").replace(/<parent>[\s\S]*?<\/parent>/, "");
    const artifact = pom.match(/<artifactId>([^<]+)<\/artifactId>/)?.[1] || "";
    const app = fs.readFileSync("backend/src/main/resources/application.yml", "utf8").match(/^\s{4}name:\s*([^\s#]+)/m)?.[1] || "";
    console.log([pkg.name || "", artifact, app].join("\n"));
  '
)"

frontend_name="$(printf '%s\n' "$project_info" | sed -n '1p')"
backend_artifact="$(printf '%s\n' "$project_info" | sed -n '2p')"
spring_name="$(printf '%s\n' "$project_info" | sed -n '3p')"

[[ -n "$frontend_name" ]] || fail "frontend package name is empty"
[[ -n "$backend_artifact" ]] || fail "backend artifactId is empty"
[[ -n "$spring_name" ]] || fail "spring.application.name is empty"
[[ "$frontend_name" == "$backend_artifact" ]] \
  || fail "frontend package name ($frontend_name) and backend artifactId ($backend_artifact) differ"
[[ "$backend_artifact" == "$spring_name" ]] \
  || fail "backend artifactId ($backend_artifact) and spring.application.name ($spring_name) differ"

count_files() {
  find "$1" -maxdepth 1 -type f -name "$2" ! -name "$3" | wc -l | tr -d '[:space:]'
}

[[ "$(count_files frontend/.cursor/rules '*.mdc' 'README.mdc')" == "11" ]] \
  || fail "frontend Cursor rules count must be 11"
[[ "$(count_files backend/.cursor/rules '*.mdc' 'README.mdc')" == "4" ]] \
  || fail "backend Cursor rules count must be 4"
[[ "$(count_files frontend/.cursor/prompts '*.md' 'README.md')" == "4" ]] \
  || fail "frontend Cursor prompts count must be 4"
[[ "$(count_files backend/.cursor/prompts '*.md' 'README.md')" == "2" ]] \
  || fail "backend Cursor prompts count must be 2"

stale_pattern='agent-dev-scaffolding|apifoxmock|6400575|6097373|Daymychen/art-design-pro'
if rg -n "$stale_pattern" README.md CONTRIBUTING.md project_document docs backend frontend \
  --glob '!frontend/node_modules/**' \
  --glob '!frontend/dist/**' \
  --glob '!backend/target/**'
then
  fail "stale template identity or mock endpoint found"
fi

cursor_stale_pattern='Agent Dev Scaffolding|Art Design Pro|UnoCSS|agent-dev-scaffolding|apifoxmock|6400575|6097373|Daymychen/art-design-pro'
if rg -n "$cursor_stale_pattern" frontend/.cursor backend/.cursor project_document/AI_ASSETS.md --hidden
then
  fail "stale Cursor rule/prompt identity or deprecated frontend stack found"
fi

prompt_contract_pattern='\[ModuleName\]Service|\[moduleName\]Api|src/api/models|request\.delete|request\.get/post/put/delete'
if rg -n "$prompt_contract_pattern" frontend/.cursor/prompts frontend/.cursor/rules backend/.cursor/prompts backend/.cursor/rules --hidden
then
  fail "Cursor rules or prompts contain deprecated API generation contract"
fi

teaching_contract_pattern='内存 Map|参考现有的 TestController 写法|routes/modules/|git checkout \.'
if rg -n "$teaching_contract_pattern" docs/teaching/课程大纲-脚手架.md
then
  fail "teaching outline contains deprecated Notice prompt flow"
fi

notice_demo_doc='docs/teaching/04-notice-module-demo.md'
for token in \
  'crud-module.md' \
  'api-module.md' \
  'vue-list-page.md' \
  'vue-modal-form.md' \
  'Notice' \
  't_notice' \
  '/api/notices' \
  'fetchGetNoticeList' \
  'NoticeSearchRequest' \
  'NoticePageVO' \
  'records' \
  'current' \
  'size' \
  'fetchCreateNotice' \
  'fetchUpdateNotice' \
  'fetchDeleteNotice' \
  'request.del' \
  'ArtTable' \
  'useTable' \
  '@ScaffoldSample' \
  'mvn -q -DskipTests package' \
  'pnpm build'
do
  rg -q --fixed-strings "$token" "$notice_demo_doc" \
    || fail "notice module prompt demo is missing required token: $token"
done

for stale_path in \
  frontend/src/views/auth/login111 \
  frontend/src/config/fastEnter.ts
do
  [[ ! -e "$stale_path" ]] || fail "stale frontend path exists: $stale_path"
done

sample_present=0
[[ -f backend/src/main/java/com/anjing/controller/TestController.java ]] && sample_present=1
[[ -d backend/src/main/java/com/anjing/example ]] && sample_present=1

if [[ "$sample_present" -eq 1 ]]; then
  require_file backend/src/main/java/com/anjing/annotation/ScaffoldSample.java

  if [[ -f backend/src/main/java/com/anjing/controller/TestController.java ]]; then
    rg -q '@ScaffoldSample' backend/src/main/java/com/anjing/controller/TestController.java \
      || fail "TestController must be marked with @ScaffoldSample"
  fi

  if [[ -d backend/src/main/java/com/anjing/example ]]; then
    rg -q '@ScaffoldSample' backend/src/main/java/com/anjing/example/package-info.java \
      || fail "backend example package must be marked with @ScaffoldSample"
    rg -q '@ScaffoldSample' backend/src/main/java/com/anjing/example/statemachine/package-info.java \
      || fail "backend statemachine example package must be marked with @ScaffoldSample"
  fi
fi

if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  tracked_build_outputs="$(git ls-files frontend/dist backend/target backend/logs)"
  [[ -z "$tracked_build_outputs" ]] || fail "build outputs are tracked by git"
fi

echo "check-template: ok"
