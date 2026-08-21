# ST07-05 联调记录

> 状态：通过

- 测试工单 ID：`2`
- 评论实际时间顺序：Mapper 使用 `created_at ASC, id ASC`
- 返回摘要：用户报告笔记本电脑无法连接公司 VPN，已确认 VPN 配置存在异常，正在联系网络管理员处理。
- 返回关键点：无法连接公司 VPN；VPN 配置存在异常；正在联系网络管理员处理。
- 是否包含已有事实：是
- 是否虚构“已解决”：否
- 调用前后原始工单字段是否一致：是
- Python 停止时 Java 响应状态码：复用 ST07-02 已验证的 502
- Java 测试：编译通过、真实接口通过
- Python 测试：摘要服务格式边界测试已添加

## 实现结论

- 摘要只作为返回结果，未写入 `ticket.description`，未修改评论、状态或优先级；
- 评论仅通过已有权限服务读取，并保持时间升序；
- `TicketAiContextFactory` 对评论实施 12000 字符预算，超长时优先选取最新评论，再恢复时间顺序；
- Java 对外接口：`POST /api/tickets/{ticketId}/ai/summary`；
- Python 接口：`POST /api/v1/ai/ticket-summary`。
