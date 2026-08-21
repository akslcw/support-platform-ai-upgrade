CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    display_name VARCHAR(100) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL
);

CREATE TABLE permissions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL
);

CREATE TABLE user_roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    UNIQUE (user_id, role_id)
);

CREATE TABLE role_permissions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    UNIQUE (role_id, permission_id)
);


CREATE TABLE tickets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ticket_no VARCHAR(32) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    status VARCHAR(32) NOT NULL,
    priority VARCHAR(32) NOT NULL,
    creator_id BIGINT NOT NULL,
    assignee_id BIGINT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    version INT NOT NULL DEFAULT 0,

    CONSTRAINT fk_tickets_creator
        FOREIGN KEY (creator_id) REFERENCES users(id),

    CONSTRAINT fk_tickets_assignee
        FOREIGN KEY (assignee_id) REFERENCES users(id),

    INDEX idx_tickets_status (status),
    INDEX idx_tickets_creator_id (creator_id),
    INDEX idx_tickets_assignee_id (assignee_id)
);

CREATE TABLE ticket_status_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ticket_id BIGINT NOT NULL,
    from_status VARCHAR(32) NULL,
    to_status VARCHAR(32) NOT NULL,
    action VARCHAR(32) NOT NULL,
    operator_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,

    CONSTRAINT fk_ticket_status_logs_ticket
        FOREIGN KEY (ticket_id) REFERENCES tickets(id),

    CONSTRAINT fk_ticket_status_logs_operator
        FOREIGN KEY (operator_id) REFERENCES users(id),

    INDEX idx_ticket_status_logs_ticket_id (ticket_id)
);


CREATE TABLE ticket_assign_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ticket_id BIGINT NOT NULL,
    old_assignee_id BIGINT NULL,
    new_assignee_id BIGINT NOT NULL,
    operator_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,

    CONSTRAINT fk_ticket_assign_logs_ticket
        FOREIGN KEY (ticket_id) REFERENCES tickets(id),

    CONSTRAINT fk_ticket_assign_logs_old_assignee
        FOREIGN KEY (old_assignee_id) REFERENCES users(id),

    CONSTRAINT fk_ticket_assign_logs_new_assignee
        FOREIGN KEY (new_assignee_id) REFERENCES users(id),

    CONSTRAINT fk_ticket_assign_logs_operator
        FOREIGN KEY (operator_id) REFERENCES users(id),

    INDEX idx_ticket_assign_logs_ticket_id (ticket_id)
);

CREATE TABLE notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    receiver_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL,
    title VARCHAR(200) NOT NULL,
    content VARCHAR(500) NOT NULL,
    related_ticket_id BIGINT NULL,
    read_at DATETIME NULL,
    created_at DATETIME NOT NULL,

    CONSTRAINT fk_notifications_receiver
        FOREIGN KEY (receiver_id) REFERENCES users(id),

    CONSTRAINT fk_notifications_ticket
        FOREIGN KEY (related_ticket_id) REFERENCES tickets(id),

    INDEX idx_notifications_receiver_id (receiver_id),
    INDEX idx_notifications_created_at (created_at)
);

CREATE TABLE ticket_comments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ticket_id BIGINT NOT NULL,
    content VARCHAR(2000) NOT NULL,
    internal_note BOOLEAN NOT NULL DEFAULT FALSE,
    creator_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,

    CONSTRAINT fk_ticket_comments_ticket
        FOREIGN KEY (ticket_id) REFERENCES tickets(id),

    CONSTRAINT fk_ticket_comments_creator
        FOREIGN KEY (creator_id) REFERENCES users(id),

    INDEX idx_ticket_comments_ticket_id (ticket_id),
    INDEX idx_ticket_comments_created_at (created_at)
);

CREATE TABLE knowledge_categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500) NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,

    UNIQUE (name),

    CONSTRAINT fk_knowledge_categories_creator
        FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE knowledge_articles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    status VARCHAR(32) NOT NULL,
    category_id BIGINT NOT NULL,
    creator_id BIGINT NOT NULL,
    published_by BIGINT NULL,
    published_at DATETIME NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,

    UNIQUE (title),

    CONSTRAINT fk_knowledge_articles_category
        FOREIGN KEY (category_id) REFERENCES knowledge_categories(id),

    CONSTRAINT fk_knowledge_articles_creator
        FOREIGN KEY (creator_id) REFERENCES users(id),

    CONSTRAINT fk_knowledge_articles_publisher
        FOREIGN KEY (published_by) REFERENCES users(id),

    INDEX idx_knowledge_articles_category_id (category_id),
    INDEX idx_knowledge_articles_status (status)
);

CREATE TABLE ticket_article_links (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ticket_id BIGINT NOT NULL,
    article_id BIGINT NOT NULL,
    linked_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL,

    UNIQUE (ticket_id, article_id),

    CONSTRAINT fk_ticket_article_links_ticket
        FOREIGN KEY (ticket_id) REFERENCES tickets(id),

    CONSTRAINT fk_ticket_article_links_article
        FOREIGN KEY (article_id) REFERENCES knowledge_articles(id),

    CONSTRAINT fk_ticket_article_links_user
        FOREIGN KEY (linked_by) REFERENCES users(id),

    INDEX idx_ticket_article_links_ticket_id (ticket_id),
    INDEX idx_ticket_article_links_article_id (article_id)
);

CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    operator_id BIGINT NOT NULL,
    action VARCHAR(100) NOT NULL,
    target_type VARCHAR(50) NOT NULL,
    target_id BIGINT NOT NULL,
    detail VARCHAR(1000) NULL,
    created_at DATETIME NOT NULL,

    CONSTRAINT fk_audit_logs_operator
        FOREIGN KEY (operator_id) REFERENCES users(id),

    INDEX idx_audit_logs_target (target_type, target_id),
    INDEX idx_audit_logs_operator_id (operator_id)
);


CREATE TABLE ticket_ratings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ticket_id BIGINT NOT NULL,
    score INT NOT NULL,
    comment_content VARCHAR(500) NULL,
    creator_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,

    UNIQUE (ticket_id),

    CONSTRAINT fk_ticket_ratings_ticket
        FOREIGN KEY (ticket_id) REFERENCES tickets(id),

    CONSTRAINT fk_ticket_ratings_creator
        FOREIGN KEY (creator_id) REFERENCES users(id),

    INDEX idx_ticket_ratings_creator_id (creator_id)
);

CREATE TABLE ai_call_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trace_id VARCHAR(64) NOT NULL,
    feature VARCHAR(64) NOT NULL,
    outcome VARCHAR(16) NOT NULL,
    result_kind VARCHAR(32) NOT NULL,
    ticket_id BIGINT NULL,
    requested_by_user_id BIGINT NULL,
    duration_ms BIGINT NOT NULL,
    upstream_status INT NULL,
    failure_type VARCHAR(32) NULL,
    result_metadata VARCHAR(1000) NULL,
    created_at DATETIME NOT NULL,
    INDEX idx_ai_call_trace_id (trace_id),
    INDEX idx_ai_call_ticket_created (ticket_id, created_at),
    INDEX idx_ai_call_user_created (requested_by_user_id, created_at),
    INDEX idx_ai_call_feature_outcome_created (feature, outcome, created_at)
);

CREATE TABLE ai_tasks (
    id CHAR(36) PRIMARY KEY,
    task_type VARCHAR(64) NOT NULL,
    status VARCHAR(16) NOT NULL,
    source_ticket_id BIGINT NOT NULL,
    source_ticket_updated_at DATETIME NULL,
    source_ticket_version INT NULL,
    requested_by_user_id BIGINT NOT NULL,
    parent_trace_id VARCHAR(64) NOT NULL,
    execution_trace_id VARCHAR(64) NULL,
    result_payload TEXT NULL,
    failure_code VARCHAR(64) NULL,
    failure_message VARCHAR(255) NULL,
    source_changed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    started_at DATETIME NULL,
    finished_at DATETIME NULL,
    INDEX idx_ai_task_requester_created (requested_by_user_id, created_at),
    INDEX idx_ai_task_ticket_created (source_ticket_id, created_at),
    INDEX idx_ai_task_status_created (status, created_at)
);
