CREATE TABLE csv_import_log (
                                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                file_name VARCHAR(255) NOT NULL,
                                import_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                record_count INT NOT NULL DEFAULT 0,
                                success_count INT NOT NULL DEFAULT 0,
                                fail_count INT NOT NULL DEFAULT 0,
                                error_msg TEXT,
                                creator VARCHAR(50) NOT NULL,
                                create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                updater VARCHAR(50) DEFAULT NULL,
                                deleted BIT(1) NOT NULL DEFAULT 0,
                                tenant_id BIGINT NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CSV导入Neo4j日志表';