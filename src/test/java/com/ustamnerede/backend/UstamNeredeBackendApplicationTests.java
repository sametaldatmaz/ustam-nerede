package com.ustamnerede.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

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
                "kullanicilar", "ustalar", "kategoriler", "usta_kategorileri", "adresler", "randevular",
                "randevu_ucret_kalemleri", "odemeler", "yorumlar", "usta_basvurulari", "usta_belgeleri", "usta_fotograflari");
    }
}
