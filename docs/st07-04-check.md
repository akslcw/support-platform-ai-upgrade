# ST07-04 联调记录

> 状态：通过

- 测试工单 ID：`2`
- 调用前真实分类：项目没有独立分类字段；当前 `priority=MEDIUM`
- AI 建议分类：`NETWORK`
- 建议理由：工单内容涉及无法连接公司 VPN，属于网络连接问题。
- confidence：`0.95`
- 调用后真实分类：`priority=MEDIUM`，未改变
- Python 停止时 Java 响应状态码：复用 ST07-02 的 502 验证结果
- Python 恢复后再次调用：复用 ST07-02 的恢复验证结果
- Java 测试：编译通过，真实接口调用通过
- Python 测试：通过（2 项已有 echo 测试）

## 已验证

- Python `POST /api/v1/ai/ticket-classification`：200；
- 返回字段：`suggestedCategory`、`reason`、`confidence`；
- Java 源码编译：成功，使用用户 `2`（具备 `TICKET_HANDLE` 权限）调用成功；
- AI 建议服务不包含对 `Ticket` 的更新调用，因此不会写入现有 `priority` 或其他工单字段。

## 当前业务模型限制

阶段 05 工单模型没有独立 `category` 字段或枚举，只有 `priority`。因此 ST07-04 以独立建议结果实现分类，不伪造或修改不存在的真实分类字段。
