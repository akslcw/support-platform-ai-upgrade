## ST07-13 Compose 联调记录

- `docker compose config`：通过
- `docker compose build`：Python 镜像通过；Java 运行镜像通过（使用本机已由 Maven 验证的 target JAR）
- mysql / python / java health：全部通过，三容器最终 `Up (healthy)`
- Java DB 地址（无密码）：`jdbc:mysql://mysql:3306/enterprise_support_platform`
- Java AI 地址：`http://python-ai-service:8000`
- 默认端口映射：仅 `java-service` 的 `8080:8080`；MySQL/Python 仅在 Compose 网络暴露
- Java -> MySQL：通过；`GET /api/tickets/3` 成功
- Java -> Python AI：通过；摘要接口返回成功
- Trace ID 两端一致：通过；`compose-smoke-001` 同时出现在 Java 与 Python 日志
- Python 停止后 AI 响应：HTTP 504，受控为 AI 超时
- Python 停止后传统业务：通过；工单查询仍返回 200
- Python 恢复后 AI：通过；`compose-recover-001` 摘要再次成功
- 普通 down/up 后 MySQL 数据存在：通过；ticket 3 在重启后仍可查询
- `.env` 被忽略、Java 无 `MODEL_API_KEY`、日志无 Key：通过；Key 只注入 Python 环境
- 不使用 `container_name`：通过；服务使用 Compose 自动命名
- 问题与原因：首次 smoke 使用了未重新 package 的旧 JAR，摘要路由不存在；重新执行 Maven package、重建 Java 镜像后通过。Docker 构建阶段 Maven Central 下载受网络限速影响，因此镜像构建阶段复制已验证 JAR，部署文档已写明先执行 Maven package。

脱敏 `docker compose ps`：

```text
java-service        Up (healthy)   0.0.0.0:8080->8080/tcp
mysql               Up (healthy)   3306/tcp, 33060/tcp
python-ai-service   Up (healthy)   8000/tcp
```

成功链路日志证据：

```text
Java    traceId=compose-smoke-001 ... feature=summary ... outcome=success upstreamStatus=200
Python  traceId=compose-smoke-001 ... feature=ticket-summary ... outcome=success
```
