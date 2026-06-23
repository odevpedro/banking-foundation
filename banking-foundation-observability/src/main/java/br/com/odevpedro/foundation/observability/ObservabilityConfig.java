package br.com.odevpedro.foundation.observability;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;

public class ObservabilityConfig {

    public static MeterRegistryCustomizer<MeterRegistry> commonTags(String applicationName) {
        return registry -> registry.config().commonTags("application", applicationName);
    }
}
