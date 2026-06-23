package br.com.odevpedro.foundation.autoconfigure.outbox;

import br.com.odevpedro.foundation.autoconfigure.FoundationProperties;
import br.com.odevpedro.foundation.web.outbox.OutboxEventRepository;
import br.com.odevpedro.foundation.web.outbox.OutboxEventHandler;
import br.com.odevpedro.foundation.web.outbox.OutboxProcessor;
import br.com.odevpedro.foundation.web.outbox.OutboxPublisher;
import br.com.odevpedro.foundation.web.outbox.OutboxPublisherImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.List;

@AutoConfiguration
@EnableConfigurationProperties(FoundationProperties.class)
@ConditionalOnProperty(prefix = "foundation.outbox", name = "enabled", havingValue = "true")
@EnableScheduling
public class OutboxAutoConfiguration {

    private final FoundationProperties properties;

    public OutboxAutoConfiguration(FoundationProperties properties) {
        this.properties = properties;
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBean(OutboxEventRepository.class)
    public OutboxPublisher outboxPublisher(OutboxEventRepository repository) {
        return new OutboxPublisherImpl(repository);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBean(OutboxEventRepository.class)
    public OutboxProcessor outboxProcessor(OutboxEventRepository repository,
                                            List<OutboxEventHandler> handlers) {
        return new OutboxProcessor(repository, handlers);
    }

    @Bean
    public long outboxProcessorPollIntervalMs() {
        return properties.getOutbox().getPollIntervalMs();
    }
}
