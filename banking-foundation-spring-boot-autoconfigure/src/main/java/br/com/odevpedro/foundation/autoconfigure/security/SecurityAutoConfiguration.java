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
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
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
    @ConditionalOnProperty(prefix = "foundation.security", name = "jwt-secret")
    public JwtTokenProvider jwtTokenProvider() {
        var sec = properties.getSecurity();
        return new JwtTokenProvider(sec.getJwtSecret(), sec.getJwtValidityInMillis());
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "foundation.security", name = "jwt-secret")
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenProvider provider) {
        return new JwtAuthenticationFilter(provider, properties.getSecurity().getHeaderName());
    }

    @Bean
    @ConditionalOnMissingBean
    public SecurityFilterChain foundationSecurityFilterChain(HttpSecurity http) throws Exception {
        String[] publicPaths = properties.getSecurity().getPublicPaths();
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> {
                if (publicPaths != null) {
                    auth.requestMatchers(publicPaths).permitAll();
                }
                auth.anyRequest().permitAll();
            });
        return http.build();
    }
}
