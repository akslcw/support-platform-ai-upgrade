# Compose 多服务部署说明

## 服务关系

Compose 中包含 `mysql`、`python-ai-service` 和 `java-service`。宿主机只映射 Java 的 8080 端口；Java 在内部网络中通过 `mysql:3306` 连接数据库，通过 `http://python-ai-service:8000` 调用 AI。容器内不能使用 `localhost` 代替其他服务名。

Java 使用阶段 05 的 Spring Boot 项目和 `docker` profile；MySQL 初始化脚本来自 Java 项目的 `sql/schema.sql`、`sql/seed.sql`。Java 镜像运行阶段只复制已由 Maven 验证的 JAR。Python 使用阶段 06 的 FastAPI 项目，入口是 `python -m uvicorn app.main:app --host 0.0.0.0 --port 8000`，健康地址是 `/health`。

## 启动

```powershell
Copy-Item .env.example .env
# 按本机情况修改 .env，MODEL_API_KEY 只给 Python 使用
mvnw.cmd -q -DskipTests package   # 先生成 Java target JAR
docker compose config
docker compose up -d --build
docker compose ps
```

首次启动会创建 `mysql_data` named volume 并执行初始化 SQL。Java 健康检查地址为 `http://localhost:8080/actuator/health`。Python 和 MySQL 不需要映射宿主机端口。

## 停止、日志与持久化

```powershell
docker compose logs --tail=150 mysql
docker compose logs --tail=150 python-ai-service
docker compose logs --tail=150 java-service
docker compose down       # 保留 mysql_data
docker compose up -d      # 普通重启后数据仍在
```

不要用 `docker compose down -v` 做普通停止；它会删除数据库 volume。volume 不是备份，生产环境仍需独立备份策略。

## 密钥边界

`.env.example` 只能放安全示例，`.env` 已被 `.gitignore` 和 `.dockerignore` 忽略。`MODEL_API_KEY` 只注入 `python-ai-service`，Java 容器不会读取它。日志、Compose 配置和镜像构建上下文中不得出现真实 Key。

## 常见问题

- Java 连接 `localhost`：检查 `DB_HOST=mysql` 和 `AI_SERVICE_BASE_URL=http://python-ai-service:8000`。
- Java 未启动：先看 `docker compose ps`，再看 MySQL/Python health 日志；`depends_on` 只等待 health，不替代迁移和端到端测试。
- Python 无法被 Java 访问：确认 uvicorn 监听 `0.0.0.0`，且只依赖 service name，不需要发布 Python 端口。
- healthcheck 命令不存在：检查镜像内工具；Java 运行镜像已安装 `curl`，Python 使用标准库 `urllib`。
- AI 失败：Java 应返回受控 502/504，传统工单 CRUD、正式评论和知识库原有流程仍应可用。
