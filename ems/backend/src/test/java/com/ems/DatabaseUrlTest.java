package com.ems;

import com.ems.config.DatabaseUrl;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DatabaseUrlTest {

    @Test
    void splitsAHostingAddressForTheJavaDriver() {
        assertThat(DatabaseUrl.toSpringProperties("postgresql://sam:p%40ss+1@db.example.com/ems?sslmode=require&channel_binding=require"))
                .containsEntry("spring.datasource.url", "jdbc:postgresql://db.example.com/ems?sslmode=require")
                .containsEntry("spring.datasource.username", "sam")
                .containsEntry("spring.datasource.password", "p@ss+1");
        assertThat(DatabaseUrl.toSpringProperties("postgres://a:b@localhost:5433/ems"))
                .containsEntry("spring.datasource.url", "jdbc:postgresql://localhost:5433/ems");
    }

    @Test
    void aBadAddressIsRefusedWithoutRepeatingThePassword() {
        assertThatThrownBy(() -> DatabaseUrl.toSpringProperties("postgresql://secretpass@host/ems"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageNotContaining("secretpass");
    }
}
