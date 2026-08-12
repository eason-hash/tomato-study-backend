package com.nxy.tomato.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;

/**
 * 后端启动时自动清理过期数据
 * 删除超过 1 天的选题和素材
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StartupCleanup implements ApplicationRunner {

    private final DataSource dataSource;

    @Override
    public void run(ApplicationArguments args) {
        try (Connection conn = dataSource.getConnection()) {
            // 删除超过 1 天的选题（关联素材会自动级联删除）
            String sql = "DELETE FROM topic WHERE created_at < DATE_SUB(NOW(), INTERVAL 1 DAY)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                int deleted = stmt.executeUpdate();
                if (deleted > 0) {
                    log.info("启动清理完成，删除过期选题 {} 条", deleted);
                } else {
                    log.info("启动清理完成，无需清理");
                }
            }
        } catch (Exception e) {
            log.warn("启动清理失败: {}", e.getMessage());
        }
    }
}
