package com.ustamnerede.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Uygulama bağlamı açılabiliyorsa: MySQL bağlantısı çalışıyor, Flyway migration'ları
 * uygulandı ve ddl-auto=validate ile entity'ler şemayla birebir uyumlu demektir.
 */
// Ödeme kapalı: config/application.yml'de iyzico anahtarları olsa bile bu testler ödemesiz akışı dener.
@SpringBootTest(properties = {"app.payment.api-key=", "app.payment.secret-key="})
@ActiveProfiles("test")
class UstamNeredeBackendApplicationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextLoadsAndFlywayMigrationSucceeded() {
        List<String> failed = jdbcTemplate.queryForList(
                "select version from flyway_schema_history where success = 0", String.class);
        Integer appliedV1 = jdbcTemplate.queryForObject(
                "select count(*) from flyway_schema_history where version = '1' and success = 1", Integer.class);

        assertThat(failed).isEmpty();
        assertThat(appliedV1).isEqualTo(1);
    }

    @Test
    void allTablesExist() {
        List<String> tables = jdbcTemplate.queryForList(
                "select table_name from information_schema.tables where table_schema = database()", String.class);

        assertThat(tables).extracting(String::toLowerCase).contains(
                "users", "provider_profiles", "categories", "provider_categories",
                "addresses", "bookings", "reviews");
    }
}
