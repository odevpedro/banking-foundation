package br.com.odevpedro.foundation.autoconfigure;

import br.com.odevpedro.foundation.web.filter.CorrelationIdFilter;
import br.com.odevpedro.foundation.web.handler.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class WebAutoConfigurationTest {

    private final WebApplicationContextRunner runner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    br.com.odevpedro.foundation.autoconfigure.web.WebAutoConfiguration.class));

    @Test
    void shouldRegisterDefaultBeans() {
        runner.run(context -> {
            assertThat(context).hasSingleBean(CorrelationIdFilter.class);
            assertThat(context).hasSingleBean(GlobalExceptionHandler.class);
        });
    }

    @Test
    void shouldSkipCorrelationFilterWhenDisabled() {
        runner.withPropertyValues("foundation.web.correlation-enabled=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(CorrelationIdFilter.class);
                });
    }
}
