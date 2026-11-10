# SQL 脚本说明

从本项目引入 Flyway 开始，**数据库结构的唯一来源是**：

```
edu-admin/src/main/resources/db/migration/
├── V1__init_schema.sql
├── V2__initial_data.sql
└── V3__enrollment_and_progress.sql
```

应用启动时会自动执行迁移，无需手动导入。

## 本目录文件的定位

| 目录 | 说明 |
|---|---|
| `init/01_schema.sql` | 旧版手工建库脚本，保留用于参考/临时排查 |
| `init/02_sample_data.sql` | 旧版示例数据，保留用于参考 |
| `migration/V202611092330__add_enrollment_and_progress.sql` | 引入 Flyway 前的单次迁移脚本，实际内容已并入 `V3` |

## 新增数据库变更

1. 在 `edu-admin/src/main/resources/db/migration/` 新建 `V4__xxx.sql`（递增版本号）。
2. 脚本头部写明：说明、影响表、回滚方式、是否可重复执行。
3. 不要修改已经执行过的迁移文件（Flyway 会校验 checksum）。
4. 同步更新 Java 实体 / DTO / 查询条件，并补充测试。
5. 本地启动应用，确认 Flyway 执行成功。

> 提示：已有数据库首次启动会以 `V1` 为基线（`baseline-on-migrate=true`），随后执行 V2/V3；空库会从 V1 开始完整执行。