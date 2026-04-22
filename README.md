# john-job

轻量分布式任务调度：**调度中心（john-job-admin）** 与 **执行器（业务应用 + john-job-executor-spring-boot-starter）** 分离，默认可对接 Spring Cloud + Nacos；亦支持静态执行器地址便于本地联调。

详细设计见 [docs/john-job-design.md](docs/john-job-design.md)。

## 模块

| 模块 | 说明 |
|------|------|
| `john-job-api` | 公共契约（DTO、路径常量、SPI 接口） |
| `john-job-admin` | 调度中心：任务 CRUD、Cron/手动触发、多实例 ShedLock、同步/异步结果、回调 |
| `john-job-executor-spring-boot-starter` | 执行器端：注册 `JobHandler`、暴露 HTTP 执行接口、异步时回调调度中心 |

构建需 **JDK 17+**（推荐 17 或 21）。若默认 `java -version` 为 8，请先 `export JAVA_HOME` 指向较新 JDK 再执行 Maven。

## 本地编译与安装

在仓库根目录：

```bash
mvn -DskipTests install
```

## 启动调度中心

```bash
cd john-job-admin
mvn spring-boot:run
```

## 本地联调思路

1. **调度中心**：默认 H2 内存库、端口 `8080`，Nacos 关闭；通过 `john.job.executor.static-uris` 指向执行器（默认 `http://127.0.0.1:8081`）。
2. **执行器示例应用**（需自行新建最小 Spring Boot 工程）：依赖 `john-job-executor-spring-boot-starter`，实现 `JobHandler`，`spring.application.name` 与任务定义里的 `executorServiceId` 一致；配置 `john.job.executor.admin-base-url`（异步必选）与 `john.job.executor.callback-token`（与中心 `john.job.admin.callback-token` 一致）。

创建任务示例（需先启动执行器）：

```http
POST http://localhost:8080/api/v1/jobs
Content-Type: application/json

{
  "name": "demo",
  "handlerName": "demoHandler",
  "executorServiceId": "demo-executor",
  "cronExpr": "0 */1 * * * *",
  "invocationMode": "SYNC",
  "enabled": true
}
```

手动触发：

```http
POST http://localhost:8080/api/v1/jobs/1/trigger
```

## 生产建议

- 数据源使用 MySQL，打开 Nacos 发现，去掉或留空 `static-uris`，为回调与 OpenAPI 增加鉴权与 TLS。
- 修改默认 `john.job.admin.callback-token`。
