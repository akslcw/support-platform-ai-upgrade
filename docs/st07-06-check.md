# ST07-06 联调记录

> 状态：通过

- 测试工单 ID：`2`
- 请求 tone：`PROFESSIONAL`
- 返回 tone：`PROFESSIONAL`
- 返回草稿：已生成可编辑的 VPN 排查回复草稿。
- warnings：提醒不承诺时限/结果、不泄露内部技术信息。
- 是否包含无依据承诺：否
- 是否泄露内部备注：否（工单内部备注“VPN 配置存在异常”未进入草稿）
- 调用前后评论数量：未变化
- 通过原有评论接口人工保存修改后草稿：原入口仍为 `TicketCommentService.addComment`，本 AI 接口未调用该入口
- 非法 tone 结果：`422 INVALID_TONE`
- Python 停止时 Java 状态码：复用 ST07-02 已验证的 502
- Java 测试：编译与真实接口通过
- Python 测试：空草稿边界测试通过

## 安全边界

- AI 接口仅返回草稿，不创建 `TicketComment`；
- 回复建议上下文只使用 `internalNote=false` 的普通评论；
- tone 在 Java Controller 与 Python Schema 两端受控为 `PROFESSIONAL` / `FRIENDLY`。
