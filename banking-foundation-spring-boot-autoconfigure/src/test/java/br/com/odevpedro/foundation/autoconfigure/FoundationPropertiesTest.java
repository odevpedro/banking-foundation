package br.com.odevpedro.foundation.autoconfigure;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class FoundationPropertiesTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(Config.class);

    @Test
    void shouldBindWebProperties() {
        runner.withPropertyValues(
                "foundation.web.correlation-enabled=true",
                "foundation.web.jackson-time-zone=America/New_York"
        ).run(context -> {
            var props = context.getBean(FoundationProperties.class);
            assertThat(props.getWeb().isCorrelationEnabled()).isTrue();
            assertThat(props.getWeb().getJacksonTimeZone()).isEqualTo("America/New_York");
        });
    }

    @Test
    void shouldUseDefaults() {
        runner.run(context -> {
            var props = context.getBean(FoundationProperties.class);
            assertThat(props.getWeb().isCorrelationEnabled()).isTrue();
            assertThat(props.getWeb().getJacksonTimeZone()).isEqualTo("America/Sao_Paulo");
            assertThat(props.getSecurity().isEnabled()).isFalse();
        });
    }

    @EnableConfigurationProperties(FoundationProperties.class)
    static class Config {}
}
