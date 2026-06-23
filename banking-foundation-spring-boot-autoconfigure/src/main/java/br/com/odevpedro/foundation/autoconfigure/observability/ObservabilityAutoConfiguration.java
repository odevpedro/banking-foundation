package br.com.odevpedro.foundation.autoconfigure.observability;

import br.com.odevpedro.foundation.autoconfigure.FoundationProperties;
import br.com.odevpedro.foundation.observability.CorrelationIdMdcFilter;
import br.com.odevpedro.foundation.observability.ObservabilityConfig;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(FoundationProperties.class)
public class ObservabilityAutoConfiguration {

    private final FoundationProperties properties;

    public ObservabilityAutoConfiguration(FoundationProperties properties) {
        this.properties = properties;
    }

    @Bean
    @ConditionalOnProperty(prefix = "foundation.observability", name = "mdc-enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean(CorrelationIdMdcFilter.class)
    public CorrelationIdMdcFilter correlationIdMdcFilter() {
        return new CorrelationIdMdcFilter();
    }

    @Bean
    @ConditionalOnProperty(prefix = "foundation.observability", name = "metrics-enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    public MeterRegistryCustomizer<MeterRegistry> foundationMetricsCustomizer() {
        return ObservabilityConfig.commonTags(
                properties.getObservability().getApplicationName() != null
                        ? properties.getObservability().getApplicationName()
                        : "unknown");
    }
}
