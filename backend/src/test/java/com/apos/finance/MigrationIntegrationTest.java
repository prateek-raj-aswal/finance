package com.apos.finance;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("integration")
@Testcontainers
class MigrationIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void migrationCreatesAllTables() {
        List<String> tables = jdbcTemplate.queryForList(
                """
                SELECT table_name
                FROM information_schema.tables
                WHERE table_schema = 'public'
                  AND table_type   = 'BASE TABLE'
                """,
                String.class
        );

        assertThat(tables).contains("workspaces", "users", "workspace_members", "audit_logs");
    }

    @Test
    void usersTableHasExpectedColumns() {
        List<String> columns = jdbcTemplate.queryForList(
                """
                SELECT column_name
                FROM information_schema.columns
                WHERE table_schema = 'public'
                  AND table_name   = 'users'
                """,
                String.class
        );

        assertThat(columns).contains(
                "id", "provider", "provider_id", "email",
                "display_name", "avatar_url", "workspace_id",
                "created_at", "last_login_at", "deleted_at"
        );
    }

    @Test
    void auditLogsTableHasAppendOnlyComment() {
        String comment = jdbcTemplate.queryForObject(
                """
                SELECT obj_description(oid, 'pg_class')
                FROM pg_class
                WHERE relname = 'audit_logs'
                  AND relnamespace = (SELECT oid FROM pg_namespace WHERE nspname = 'public')
                """,
                String.class
        );

        assertThat(comment).contains("Append-only");
        assertThat(comment).contains("No UPDATE or DELETE");
    }
}
