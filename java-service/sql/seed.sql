-- 初始化角色
INSERT INTO roles (id, code, name, created_at) VALUES
(1, 'ADMIN', '系统管理员', NOW()),
(2, 'SUPPORT_AGENT', '支持人员', NOW()),
(3, 'EMPLOYEE', '普通员工', NOW()),
(4, 'KNOWLEDGE_MANAGER', '知识库管理员', NOW());

-- 初始化权限
INSERT INTO permissions (id, code, name, created_at) VALUES
(1, 'USER_MANAGE', '用户管理', NOW()),
(2, 'ROLE_MANAGE', '角色管理', NOW()),
(3, 'TICKET_CREATE', '创建工单', NOW()),
(4, 'TICKET_ASSIGN', '指派工单', NOW()),
(5, 'TICKET_HANDLE', '处理工单', NOW()),
(6, 'TICKET_CLOSE', '关闭工单', NOW()),
(7, 'KNOWLEDGE_MANAGE', '知识库管理', NOW()),
(8, 'AUDIT_VIEW', '查看审计日志', NOW());

-- 初始化用户
INSERT INTO users (id, username, display_name, enabled, created_at, updated_at) VALUES
(1, 'admin', '系统管理员', TRUE, NOW(), NOW()),
(2, 'agent', '支持人员', TRUE, NOW(), NOW()),
(3, 'employee', '普通员工', TRUE, NOW(), NOW()),
(4, 'knowledge_admin', '知识库管理员', TRUE, NOW(), NOW()),
(5, 'agent_two', '支持人员二', TRUE, NOW(), NOW()),
(6, 'disabled_agent', '禁用支持人员', FALSE, NOW(), NOW());

-- 给用户分配角色
INSERT INTO user_roles (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4),
(5, 2),
(6, 2);

-- 给 ADMIN 分配全部权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(1, 1),
(1, 2),
(1, 3),
(1, 4),
(1, 5),
(1, 6),
(1, 7),
(1, 8);

-- 给 SUPPORT_AGENT 分配工单处理相关权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(2, 3),
(2, 4),
(2, 5),
(2, 6);

-- 给 EMPLOYEE 分配创建工单权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(3, 3);

-- 给 KNOWLEDGE_MANAGER 分配知识库管理权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(4, 7);


INSERT INTO tickets (
    id, ticket_no, title, description, status, priority,
    creator_id, assignee_id, created_at, updated_at
) VALUES
(
    1,
    'TK-20260812-001',
    '无法登录内部系统',
    '输入账号密码后提示无权限。',
    'OPEN',
    'HIGH',
    3,
    NULL,
    NOW(),
    NOW()
),
(
    2,
    'TK-20260812-002',
    '笔记本电脑网络异常',
    '无法连接公司 VPN。',
    'PROCESSING',
    'MEDIUM',
    3,
    2,
    NOW(),
    NOW()
),
(
    3,
    'TK-20260812-003',
    '申请安装开发工具',
    '需要安装 IntelliJ IDEA。',
    'CLOSED',
    'LOW',
    3,
    2,
    NOW(),
    NOW()
);

INSERT INTO ticket_status_logs (
    ticket_id, from_status, to_status, action, operator_id, created_at
) VALUES
(1, 'DRAFT', 'OPEN', 'SUBMIT', 3, NOW()),
(2, 'DRAFT', 'OPEN', 'SUBMIT', 3, NOW()),
(2, 'OPEN', 'ASSIGNED', 'ASSIGN', 1, NOW()),
(2, 'ASSIGNED', 'PROCESSING', 'START_PROCESSING', 2, NOW()),
(3, 'DRAFT', 'OPEN', 'SUBMIT', 3, NOW()),
(3, 'OPEN', 'ASSIGNED', 'ASSIGN', 1, NOW()),
(3, 'ASSIGNED', 'PROCESSING', 'START_PROCESSING', 2, NOW()),
(3, 'PROCESSING', 'RESOLVED', 'RESOLVE', 2, NOW()),
(3, 'RESOLVED', 'CLOSED', 'CLOSE', 1, NOW());

INSERT INTO ticket_assign_logs (
    ticket_id, old_assignee_id, new_assignee_id, operator_id, created_at
) VALUES
(2, NULL, 2, 1, NOW()),
(3, NULL, 2, 1, NOW());

INSERT INTO notifications (
    receiver_id, type, title, content, related_ticket_id, read_at, created_at
) VALUES
(2, 'TICKET_ASSIGNED', '你有一张新的待处理工单',
 '工单 TK-20260812-002 已指派给你：笔记本电脑网络异常。', 2, NULL, NOW()),
(2, 'TICKET_ASSIGNED', '你有一张新的待处理工单',
 '工单 TK-20260812-003 已指派给你：申请安装开发工具。', 3, NOW(), NOW());

INSERT INTO ticket_comments (
    ticket_id,
    content,
    internal_note,
    creator_id,
    created_at,
    updated_at
) VALUES
(
    1,
    '请问这个问题目前处理到哪一步了？',
    FALSE,
    3,
    NOW(),
    NOW()
),
(
    2,
    '已确认 VPN 配置存在异常，正在联系网络管理员处理。',
    TRUE,
    2,
    NOW(),
    NOW()
);

-- 初始化知识库分类
INSERT INTO knowledge_categories (
    name, description, created_by, created_at, updated_at
) VALUES
(
    '网络与 VPN',
    '网络连接、远程访问和 VPN 常见故障处理',
    4, NOW(), NOW()
),
(
    '账号与权限',
    '账号登录、密码和系统访问权限相关问题',
    4, NOW(), NOW()
);

-- 初始化知识库文章
INSERT INTO knowledge_articles (
    title, content, status, category_id,
    creator_id, published_by, published_at,
    created_at, updated_at
) VALUES
(
    'VPN 无法连接排查指南',
    '1. 确认电脑可以正常访问互联网。
2. 检查 VPN 客户端是否已完全退出后重新打开。
3. 确认连接地址为公司提供的最新地址。
4. 检查账号密码是否正确，密码是否已过期。
5. 如提示无权限，请提交账号权限申请工单。
6. 仍无法连接时，请在工单中附上报错截图、发生时间和错误提示。',
    'PUBLISHED',
    1,
    4, 4, NOW(),
    NOW(), NOW()
),
(
    '系统账号登录失败处理方法',
    '1. 确认输入的是公司账号，不要使用个人邮箱。
2. 检查密码大小写和输入法状态。
3. 连续输错密码后，账号可能被临时锁定，请等待或联系管理员。
4. 忘记密码时，按公司密码重置流程处理。
5. 如需新增系统访问权限，请说明系统名称、所需角色和业务用途。',
    'PUBLISHED',
    2,
    4, 4, NOW(),
    NOW(), NOW()
);


INSERT INTO knowledge_articles (
    title, content, status, category_id,
    creator_id, published_by, published_at,
    created_at, updated_at
) VALUES (
    '旧版 VPN 客户端安装说明',
    '该文章对应旧版 VPN 客户端，已被新版安装流程替代，仅保留历史记录。',
    'OFFLINE',
    1,
    4, 4, NOW(),
    NOW(), NOW()
);

INSERT INTO ticket_article_links (
    ticket_id, article_id, linked_by, created_at
)
SELECT 1, id, 2, NOW()
FROM knowledge_articles
WHERE title = 'VPN 无法连接排查指南';
