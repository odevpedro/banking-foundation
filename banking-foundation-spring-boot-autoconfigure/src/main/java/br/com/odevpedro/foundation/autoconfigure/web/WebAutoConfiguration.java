package br.com.odevpedro.foundation.autoconfigure.web;

import br.com.odevpedro.foundation.autoconfigure.FoundationProperties;
import br.com.odevpedro.foundation.web.config.CorsConfig;
import br.com.odevpedro.foundation.web.filter.CorrelationIdFilter;
import br.com.odevpedro.foundation.web.filter.IdempotencyFilter;
import br.com.odevpedro.foundation.web.handler.GlobalExceptionHandler;
import br.com.odevpedro.foundation.web.idempotency.IdempotencyKeyRepository;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.filter.CorsFilter;

@AutoConfiguration
@EnableConfigurationProperties(FoundationProperties.class)
public class WebAutoConfiguration {

    private final FoundationProperties properties;

    public WebAutoConfiguration(FoundationProperties properties) {
        this.properties = properties;
    }

    @Bean
    @ConditionalOnProperty(prefix = "foundation.web", name = "correlation-enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean(CorrelationIdFilter.class)
    public CorrelationIdFilter correlationIdFilter() {
        return new CorrelationIdFilter();
    }

    @Bean
    @ConditionalOnMissingBean(GlobalExceptionHandler.class)
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }

    @Bean
    @ConditionalOnMissingBean(CorsFilter.class)
    @ConditionalOnProperty(prefix = "foundation.web", name = "cors-enabled", havingValue = "true", matchIfMissing = true)
    public CorsFilter corsFilter() {
        return CorsConfig.corsFilter(
                properties.getWeb().getCorsAllowedOrigins(),
                properties.getWeb().getCorsAllowedMethods()
        );
    }

    @Bean
    @ConditionalOnMissingBean
    public Jackson2ObjectMapperBuilderCustomizer foundationJacksonCustomizer() {
        String timeZone = properties.getWeb().getJacksonTimeZone();
        return builder -> builder.timeZone(timeZone);
    }

    @Bean
    @ConditionalOnProperty(prefix = "foundation.idempotency", name = "enabled", havingValue = "true")
    @ConditionalOnBean(IdempotencyKeyRepository.class)
    @ConditionalOnMissingBean(IdempotencyFilter.class)
    public IdempotencyFilter idempotencyFilter(IdempotencyKeyRepository repository) {
        var cfg = properties.getIdempotency();
        return new IdempotencyFilter(repository, cfg.getHeaderName(), cfg.getTtlHours());
    }
}
