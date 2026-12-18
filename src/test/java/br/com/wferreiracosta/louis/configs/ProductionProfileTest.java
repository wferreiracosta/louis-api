package br.com.wferreiracosta.louis.configs;

import jakarta.persistence.EntityManager;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.datasource.url=jdbc:h2:mem:prd"})
@ActiveProfiles({"test", "prd"})
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class ProductionProfileTest {
    @ParameterizedTest
    @ValueSource(strings = {"", "SENSITIVE_SENTINEL", "dG9vc2hvcnQ="})
    void rejectsInvalidSigningKey(String value, CapturedOutput output) {
        new ApplicationContextRunner()
                .withPropertyValues("JWT_SECRET=" + value)
                .withUserConfiguration(SecurityConfig.class)
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).hasRootCauseInstanceOf(IllegalArgumentException.class)
                            .hasStackTraceContaining("jwtKey").hasStackTraceContaining("IllegalArgumentException");
                    assertThat(output.getAll()).doesNotContain("SENSITIVE_SENTINEL", "dG9vc2hvcnQ=");
                });
    }

    @Test
    void suppressesSqlAndDocs(@Autowired EntityManager em, @Autowired MockMvc mvc, CapturedOutput output)
            throws Exception {
        assertThat(em.createNativeQuery("select 123456 as sql_sentinel").getSingleResult()).isEqualTo(123456);
        assertThat(output.getAll()).doesNotContain("sql_sentinel", "Hibernate:");
        for (String path : new String[]{"/swagger-ui/index.html", "/swagger-ui.html", "/v3/api-docs", "/v3/api-docs.yaml"}) {
            mvc.perform(get(path)).andExpect(status().isNotFound());
        }
    }

    @Test
    void refusesLegacySchema(@Autowired Environment env) throws Exception {
        var ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:legacy_prd");
        try (var connection = ds.getConnection(); var statement = connection.createStatement()) {
            statement.execute("CREATE TABLE legacy(id INT)");
            var flyway = Flyway.configure().dataSource(ds)
                    .baselineOnMigrate(env.getRequiredProperty("spring.flyway.baseline-on-migrate", Boolean.class))
                    .load();
            assertThatThrownBy(flyway::migrate).isInstanceOf(FlywayException.class)
                    .hasMessageContaining("non-empty schema");
            try (var tables = connection.getMetaData().getTables(null, null, "flyway_schema_history", null)) {
                assertThat(tables.next()).isFalse();
            }
        }
    }
}
