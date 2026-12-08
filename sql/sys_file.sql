CREATE TABLE sys_file (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    biz_type VARCHAR(32) NOT NULL COMMENT 'product_image/avatar/license/review',
    biz_id BIGINT COMMENT '业务记录id，可后补',
    owner_type VARCHAR(16) NOT NULL COMMENT 'admin/merchant/user',
    owner_id BIGINT NOT NULL COMMENT '归属账号id，用于鉴权',
    file_name VARCHAR(255), object_key VARCHAR(512) NOT NULL,
    url VARCHAR(512) NOT NULL, size BIGINT, mime VARCHAR(64),
    status TINYINT DEFAULT 1 COMMENT '1正常 0待清理',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);
