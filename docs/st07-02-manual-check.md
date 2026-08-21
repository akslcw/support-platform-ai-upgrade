# ST07-02 联调记录

> 状态：通过

- Python health：通过，返回 `{"status":"ok","service":"ai-capability-service","stage":"stage06"}`
- Python 演示接口：通过，返回 `message`、`reply`、`service` 三个预期字段
- Java -> Python 成功调用：通过，Java 返回 200，且 `reply` 与 Python 返回一致
- Python 停止后的 Java 响应：通过，返回 502 和 `AI_SERVICE_UNAVAILABLE`
- Python 恢复后的 Java 再调用：通过，Java 无需重启，返回 200

## 本次实现

- Python 新增 `POST /api/v1/ai/demo/echo`，空白 `message` 返回 422；
- Java 新增 `POST /api/ai/demo/echo`，空白 `message` 返回 400；
- Java 使用复用的 `HttpClient` 调用 Python，并设置 2 秒连接超时、5 秒请求超时；
- Java 将 Python 的非 2xx、连接失败、超时和坏 JSON 转成受控 `AiServiceException`；
- Java 对外将 AI 上游失败映射为 502，超时映射为 504。

## 已执行验证

- Python：`pytest tests\\test_demo.py -q`，结果为 `2 passed`；
- Java：`mvnw.cmd -Dtest=AiDemoClientTest test`，结果为 `1 passed`；
- Python 真实服务：启动 Uvicorn 后，`GET /health` 与 `POST /api/v1/ai/demo/echo` 均返回 200；
- Java 全服务：通过本地 `dev` Profile 启动；阶段 05 MySQL 通过临时 Docker 端口代理暴露为 `localhost:3307`。

## 真实联调结果

### Java -> Python 成功

```text
POST /api/ai/demo/echo -> 200
reply: 已收到：请为这条工单生成演示回复
service: python-ai-service
```

### Python 停止

```text
POST /api/ai/demo/echo -> 502
code: AI_SERVICE_UNAVAILABLE
message: AI 服务连接失败
```

### Python 恢复

```text
POST /api/ai/demo/echo -> 200
reply: 已收到：验证服务恢复
service: python-ai-service
```

## 联调中发现并修复的问题

1. `AiDemoClient` 有生产构造器和测试构造器，Spring 无法自动选择：为生产构造器增加 `@Autowired`。
2. JDK 客户端在本地明文请求时尝试 HTTP/2 升级，Uvicorn 演示服务返回 400：固定 `HttpClient` 使用 HTTP/1.1。
