# Contributing

感谢你改进 `infra-skill-hub`。

这个仓库是 Anjing 开源体系中的 AI Skill 基础设施项目。贡献时请优先保持 Skill 注册、发现、调度和治理边界清晰，同时遵守从 `infra-dev-scaffolding` 继承的工程契约。

## 贡献原则

- 优先沉淀 Skill Hub 的领域能力，而不是加入具体 Agent 业务流程。
- 具体 Skill 示例应放在教学资料或演示数据中，不长期变成核心领域模型。
- 前后端生成契约要同步更新 Cursor Rules / Prompts、项目文档和自检脚本。
- 不提交真实密钥、个人机器路径、本地日志、上传文件或构建产物。

## 提交前检查

```bash
./scripts/check-template.sh
./scripts/smoke-copy.sh
```

```bash
cd backend
mvn -q -DskipTests package
```

```bash
cd frontend
pnpm build
pnpm -s clean:dev
```

## 文档同步

如果你修改了模板边界、复制流程、AI 资产或发布要求，请同步检查：

- `project_document/ROADMAP.md`
- `project_document/STATUS.md`
- `project_document/RELEASE_CHECKLIST.md`
- `project_document/COPY_GUIDE.md`
- `project_document/TEMPLATE_BOUNDARIES.md`
- `project_document/AI_ASSETS.md`
- `docs/teaching/`

## 上游说明

前端工程基于 Art Design Pro 定制，保留 `frontend/LICENSE` 中的上游 MIT License。修改前端基础能力时，请继续保留上游许可和必要归属说明。
