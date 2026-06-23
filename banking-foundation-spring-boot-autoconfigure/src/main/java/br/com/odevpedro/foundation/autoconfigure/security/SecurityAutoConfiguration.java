package br.com.odevpedro.foundation.autoconfigure.security;

import br.com.odevpedro.foundation.autoconfigure.FoundationProperties;
import br.com.odevpedro.foundation.security.FoundationSecurityConfig;
import br.com.odevpedro.foundation.security.JwtAuthenticationFilter;
import br.com.odevpedro.foundation.security.JwtTokenProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.web.SecurityFilterChain;

@AutoConfiguration
@EnableConfigurationProperties(FoundationProperties.class)
@ConditionalOnProperty(prefix = "foundation.security", name = "enabled", havingValue = "true")
public class SecurityAutoConfiguration {

    private final FoundationProperties properties;

    public SecurityAutoConfiguration(FoundationProperties properties) {
        this.properties = properties;
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtTokenProvider jwtTokenProvider() {
        var sec = properties.getSecurity();
        return new JwtTokenProvider(sec.getJwtSecret(), sec.getJwtValidityInMillis());
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenProvider provider) {
        return new JwtAuthenticationFilter(provider, properties.getSecurity().getHeaderName());
    }

    @Bean
    @ConditionalOnMissingBean
    public SecurityFilterChain foundationSecurityFilterChain(
            org.springframework.security.config.annotation.web.builders.HttpSecurity http,
            JwtAuthenticationFilter jwtFilter) throws Exception {
        return FoundationSecurityConfig.securityFilterChain(
                http, jwtFilter, properties.getSecurity().getPublicPaths());
    }
}
