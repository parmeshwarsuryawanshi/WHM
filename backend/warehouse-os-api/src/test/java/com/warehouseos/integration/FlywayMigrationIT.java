package com.warehouseos.integration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifies Flyway V1 migration on a fresh PostgreSQL 16 container and checks RLS isolation (WOS-PLT-003).
 */
@Testcontainers(disabledWithoutDocker = true)
class FlywayMigrationIT {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("warehouseos_test")
            .withUsername("postgres")
            .withPassword("postgres");

    @Test
    void v1MigrationAppliesCleanlyAndEnforcesRlsForNonSuperuser() throws Exception {
        Flyway.configure()
                .dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
                .locations("classpath:db/migration")
                .load()
                .migrate();

        UUID tenantA = UUID.randomUUID();
        UUID tenantB = UUID.randomUUID();
        UUID orgA = UUID.randomUUID();
        UUID orgB = UUID.randomUUID();

        try (Connection conn = DriverManager.getConnection(
                POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
             Statement st = conn.createStatement()) {

            st.execute("CREATE ROLE wos_test_app LOGIN PASSWORD 'secret'");
            st.execute("GRANT USAGE ON SCHEMA public TO wos_test_app");
            st.execute("GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO wos_test_app");

            st.execute("INSERT INTO tenants (id, code, name) VALUES ('" + tenantA + "','tenant-a','Tenant A')");
            st.execute("INSERT INTO tenants (id, code, name) VALUES ('" + tenantB + "','tenant-b','Tenant B')");
            st.execute("INSERT INTO organizations (id, tenant_id, code, name) VALUES ('" + orgA + "','" + tenantA + "','ORG-A','Org A')");
            st.execute("INSERT INTO organizations (id, tenant_id, code, name) VALUES ('" + orgB + "','" + tenantB + "','ORG-B','Org B')");
        }

        try (Connection conn = DriverManager.getConnection(POSTGRES.getJdbcUrl(), "wos_test_app", "secret");
             Statement st = conn.createStatement()) {

            st.execute("SELECT set_config('app.current_tenant', '" + tenantA + "', false)");
            try (ResultSet rs = st.executeQuery("SELECT count(*) FROM organizations")) {
                rs.next();
                assertEquals(1, rs.getInt(1), "Tenant A must only see its own organization row under RLS");
            }
        }
    }
}
