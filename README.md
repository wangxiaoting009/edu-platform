# 在线教育平台（edu-platform）

基于 Spring Boot + MyBatis-Plus + Vue 3 的多模块在线教育平台，包含用户认证、课程管理、选课学习、教师工作台和管理后台。

## 功能概览

- **认证**：JWT 登录/注册、BCrypt 密码、角色（STUDENT / TEACHER / ADMIN）、登录失败锁定、token 主动失效
- **课程**：分类筛选、搜索、分页、详情、章节课时
- **学习**：报名/取消报名、我的课程、视频播放、断点续播、进度自动上报、课时解锁
- **交易**：付费课程下单、模拟支付、我的订单、订单取消；管理端订单查询
- **教师端**：数据看板、课程 CRUD、章节/课时管理、提交审核、讲师主页与资料、课时数与总时长自动统计
- **管理端**：平台数据看板、课程审核（通过/驳回）、用户分页搜索、角色调整、启用/禁用、重置密码
- **通知**：课程审核结果站内通知，顶部消息中心与未读角标

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Java 26、Spring Boot 4.2.0-M1、Spring Security、MyBatis-Plus 3.5.17、JJWT |
| 数据库 | MySQL 8+（本地为 MySQL 9）、Flyway 迁移 |
| 前端 | Vue 3、Vite 6、Ant Design Vue 4、Pinia、Vue Router、Axios |
| 构建 | Maven Wrapper、npm |

## 目录结构

```
edu-platform/
├── edu-common      # R 响应、异常、MyBatis-Plus 配置
├── edu-system      # 用户、认证、JWT、管理端用户接口
├── edu-course      # 课程、分类、章节、课时、报名、学习进度
├── edu-admin       # 启动类、application.yml、Flyway 迁移
├── edu-web         # Vue 3 前端
├── sql/            # 手工初始化/迁移脚本（Flyway 已接管新环境）
├── docker-compose.yml
└── pom.xml
```

## 环境要求

- JDK 26（`java -version` 能输出 26.x）
- Node.js 20+ / npm 10+
- MySQL 8+，或使用 Docker
- 首次构建需要联网下载 Maven 依赖

### Windows：安装 Docker Desktop

Docker Desktop 需要 WSL2：

1. 在 BIOS/UEFI 中确认已开启 CPU 虚拟化
2. **以管理员身份**打开 PowerShell，执行：

   ```powershell
   wsl --install --no-distribution
   ```

   完成后重启电脑。
3. 安装 Docker Desktop（任选一种）：

   ```powershell
   winget install -e --id Docker.DockerDesktop
   ```

   或从官网下载安装包。
4. 启动 Docker Desktop，等待左下角状态变为 **Engine running**，然后验证：

   ```powershell
   docker version
   docker compose version
   ```

> 首次启动 Docker Desktop 需要初始化 WSL2，可能再重启一次。

## 快速开始

### 1. 启动数据库

方式 A：Docker（推荐）

```bash
cd edu-platform
docker compose up -d mysql
```

> 只启动 MySQL 用于本地开发；完整前后端容器部署见下方“Docker 全栈部署”。

方式 B：使用本机 MySQL，创建数据库并按需修改 `edu-admin/src/main/resources/application.yml`：

```sql
CREATE DATABASE IF NOT EXISTS edu_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

默认连接：`localhost:3306/edu_platform`，`root / 111111`。

### 2. 启动后端

```powershell
cd edu-platform
.\mvnw.cmd spring-boot:run -pl edu-admin -am
```

macOS / Linux 使用 `./mvnw`。

启动后：

- API：<http://localhost:8080>
- 接口文档（Knife4j）：<http://localhost:8080/doc.html>
- 健康检查：<http://localhost:8080/actuator/health>（返回 `{"status":"UP"}` 即正常，Docker 部署用它做容器探活）

### 3. 启动前端

```powershell
cd edu-platform/edu-web
npm install
npm run dev
```

打开 <http://localhost:3000>。

### 4. 默认账号

| 账号 | 密码 | 角色 |
|---|---|---|
| `admin` | `admin123` | 管理员 |
| `teacher` | `teacher123` | 教师 |

新注册账号默认为 `STUDENT`；管理员可在“管理后台 → 用户管理”中把账号改为 `TEACHER`。**角色变更后需要重新登录**（角色写在 JWT 中）。

> 教师账号 `teacher` 名下已有 4 门已上架课程和 1 门草稿课程（Go 微服务实战），可直接体验「提交审核 → 管理员审核 → 站内通知」流程。

## Docker 全栈部署

`docker-compose.yml` 包含三个服务：

| 服务 | 说明 | 端口 |
|---|---|---|
| `mysql` | MySQL 8.4，自动创建 `edu_platform`，Flyway 负责建表 | 3306（可用 `MYSQL_PORT` 覆盖） |
| `backend` | Spring Boot（prod profile），启动时执行 Flyway | 8080 |
| `web` | 前端构建产物 + Nginx，反代 `/api` | 8088 |

步骤：

```bash
cd edu-platform
cp .env.example .env
# 编辑 .env，至少修改 MYSQL_ROOT_PASSWORD、EDU_DB_PASSWORD 和 JWT_SECRET
docker compose up -d --build
```

> MySQL 首次初始化数据卷时会执行 `docker/mysql/init/01-create-app-user.sh`，创建只拥有 `edu_platform` 库权限的 `edu_app` 账号，后端不再用 root 连库。已有数据卷不会重复执行初始化脚本，按下文“已有数据卷”手动创建一次。

访问：

- 前端：<http://localhost:8088>
- 后端接口文档：<http://localhost:8080/doc.html>

生产配置在 `edu-admin/src/main/resources/application-prod.yml`，支持以下环境变量：

| 变量 | 说明 |
|---|---|
| `SPRING_DATASOURCE_URL` | JDBC 地址 |
| `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` | 数据库账号 |
| `JWT_SECRET` | JWT 密钥，生产环境必须覆盖 |
| `JWT_EXPIRATION` | token 有效期（毫秒） |
| `KNIFE4J_ENABLE` | 是否开启接口文档 |

> 如果本机 3306 已被其他 MySQL 占用，在 `.env` 中设置 `MYSQL_PORT=3307` 即可；容器内后端仍通过 `mysql:3306` 连接。

停止 / 清理：

```bash
docker compose down          # 停止容器，保留数据卷
docker compose down -v       # 同时删除数据库数据卷（谨慎）
```

### 已有数据卷：手动创建应用账号

初始化脚本只在空数据卷上执行。如果数据库已经跑过一段时间，需要手动补一次：

```bash
set -a; source .env; set +a
docker exec -i edu-platform-mysql mysql -uroot -p"$MYSQL_ROOT_PASSWORD" <<SQL
CREATE USER IF NOT EXISTS 'edu_app'@'%' IDENTIFIED BY '$EDU_DB_PASSWORD';
GRANT ALL PRIVILEGES ON edu_platform.* TO 'edu_app'@'%';
FLUSH PRIVILEGES;
SQL
```

然后 `docker compose up -d --build` 让后端改用 `edu_app` 连接。

## 数据库与 Flyway

- 迁移脚本：`edu-admin/src/main/resources/db/migration`
  - `V1__init_schema.sql`：基础表
  - `V2__initial_data.sql`：管理员、分类、示例课程
  - `V3__enrollment_and_progress.sql`：报名与学习进度
  - `V4` ~ `V7`：更多分类课程、收藏与评价、时间字段回填、课程封面
  - `V8__assign_sample_video.sql`：课时挂载示例视频
  - `V9__course_audit_and_notifications.sql`：课程审核字段、站内通知表、教师演示账号与草稿课程
  - `V10__course_order.sql`：课程订单表（模拟支付）
  - `V11__login_security.sql`：登录失败计数、账号锁定、Token 版本号
  - `V12__performance_indexes.sql`：高频查询复合索引
  - `V12__performance_indexes.sql`：课程列表、教师课程、评价、报名趋势的复合索引
- 启动时自动执行；`spring.flyway.baseline-on-migrate=true` 兼容已有数据库
  - 空库：依次执行全部迁移
  - 已有库：从上次版本继续执行（脚本均为幂等写法）
- `sql/init`、`sql/migration` 保留为手工执行参考，新环境不需要手动导入

新增表结构时，请新增 `V12__xxx.sql`，不要修改已执行过的迁移文件（否则校验和会不一致）。

## 测试与构建

```powershell
cd edu-platform

# 后端单元测试
.\mvnw.cmd test

# 后端打包
.\mvnw.cmd -DskipTests package

# 前端生产构建
cd edu-web
npm run build
```

当前测试覆盖：报名/取消/重复报名、付费课程支付校验、订单创建/支付/取消、学习进度完成判定、课程审核通过/驳回、教师权限与课程统计、管理端角色/状态/重置密码。

### 一键构建（可选）

```powershell
.\scripts\build.ps1              # 后端测试 + 前端打包
.\scripts\build.ps1 -SkipTests   # 跳过测试，只打包
.\scripts\build.ps1 -BackendOnly # 只构建后端
.\scripts\build.ps1 -LocalRepo   # 遇到 .m2 写入被拒时使用
```

脚本会自动定位项目自带的 JDK 26，并把 `TMP`/`TEMP` 指到项目内 `.build-tmp`。

### 构建常见问题：AccessDeniedException

如果命令行构建报：

- 后端：`java.nio.file.AccessDeniedException: C:\Users\<你>\.m2\repository\...`
- 前端：`remove C:\Users\<你>\AppData\Local\Temp\esbuild-...: Access is denied`

说明当前终端的 Java / Node 进程被系统策略限制，只能写入项目目录。用下面的命令把 Maven 仓库也放到项目内即可：

```powershell
.\scripts\build.ps1 -LocalRepo
```

`.m2repo/`、`.mvn-settings-local.xml`、`.build-tmp/` 均已加入 `.gitignore`，不会污染仓库。

### 查看 SQL 日志

默认配置不打印 SQL（减少控制台噪音）。需要调试 SQL 时使用 `dev` profile：

```powershell
.\mvnw.cmd spring-boot:run -pl edu-admin -am "-Dspring-boot.run.profiles=dev"
```

## 权限模型

| 角色 | 能力 |
|---|---|
| 匿名 | 仅登录、注册、接口文档 |
| STUDENT | 浏览课程、报名、学习、我的课程 |
| TEACHER | 教师工作台、自己课程的章节/课时/发布 |
| ADMIN | 全部能力 + 管理后台用户管理 |

- 教师只能操作自己的课程，管理员可操作全部课程
- 课程内容为空时不能发布
- 管理员不能修改自己的角色或状态

## 安全机制

- 密码使用 BCrypt 哈希存储，接口不返回密码字段
- 登录连续失败 5 次锁定账号 10 分钟；登录失败统一提示“用户名或密码错误”，避免用户名枚举
- JWT 携带 `token_version`：修改密码、角色变更、禁用账号、主动退出后，此前签发的 token 立即失效
- 每个受保护请求都会校验用户状态与 token 版本，禁用账号无法继续使用旧 token
- CORS 白名单通过 `CORS_ALLOWED_ORIGINS` 配置，默认 `localhost:8088`、`localhost:5173`
- 课程介绍经 DOMPurify 过滤后再渲染

## 已知限制

- 订单支付为**模拟支付**：点击「模拟支付」直接把订单置为已支付，未接入支付宝/微信等真实渠道，也不会产生扣款
- 付费课程必须先下单并支付成功才能报名；免费课程仍可直接报名
- 订单支持待支付 / 已支付 / 已取消，暂不支持退款与发票
- 示例视频为 CC0 演示素材（`edu-web/public/videos/sample.mp4`，约 5 秒），用于验证播放、断点续播与自动完成；真实课程请替换为业务视频地址或对象存储/CDN
- 学习进度按“完成课时数 / 总课时数”计算，播放到视频 95% 自动标记完成
- 课程介绍使用 `v-html` 渲染，已通过 DOMPurify 过滤，接入富文本编辑器后仍需复核
- 登录锁定为账号级，恶意用户可能锁死他人账号；生产环境建议叠加 IP 限流与验证码
- 未实现 refresh token、多设备登录管理与登录审计日志
- Spring Boot 4.2.0-M1 为里程碑版本，生产使用前建议升级到正式版

## 后续计划

- 接入真实支付渠道、退款与发票；真实视频托管（对象存储/CDN）
- 登录 IP 限流、验证码与审计日志
- 生产部署（HTTPS、监控、备份）