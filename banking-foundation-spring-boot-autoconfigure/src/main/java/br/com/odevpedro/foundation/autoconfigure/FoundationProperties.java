package br.com.odevpedro.foundation.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "foundation")
public class FoundationProperties {

    private Web web = new Web();
    private Security security = new Security();
    private Audit audit = new Audit();
    private Observability observability = new Observability();
    private Idempotency idempotency = new Idempotency();
    private Outbox outbox = new Outbox();

    public Web getWeb() { return web; }
    public void setWeb(Web web) { this.web = web; }
    public Security getSecurity() { return security; }
    public void setSecurity(Security security) { this.security = security; }
    public Audit getAudit() { return audit; }
    public void setAudit(Audit audit) { this.audit = audit; }
    public Observability getObservability() { return observability; }
    public void setObservability(Observability observability) { this.observability = observability; }
    public Idempotency getIdempotency() { return idempotency; }
    public void setIdempotency(Idempotency idempotency) { this.idempotency = idempotency; }
    public Outbox getOutbox() { return outbox; }
    public void setOutbox(Outbox outbox) { this.outbox = outbox; }

    public static class Web {
        private boolean correlationEnabled = true;
        private String correlationHeaderName = "X-Correlation-Id";
        private List<String> corsAllowedOrigins = List.of("*");
        private List<String> corsAllowedMethods = List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
        private String jacksonTimeZone = "America/Sao_Paulo";

        public boolean isCorrelationEnabled() { return correlationEnabled; }
        public void setCorrelationEnabled(boolean correlationEnabled) { this.correlationEnabled = correlationEnabled; }
        public String getCorrelationHeaderName() { return correlationHeaderName; }
        public void setCorrelationHeaderName(String correlationHeaderName) { this.correlationHeaderName = correlationHeaderName; }
        public List<String> getCorsAllowedOrigins() { return corsAllowedOrigins; }
        public void setCorsAllowedOrigins(List<String> corsAllowedOrigins) { this.corsAllowedOrigins = corsAllowedOrigins; }
        public List<String> getCorsAllowedMethods() { return corsAllowedMethods; }
        public void setCorsAllowedMethods(List<String> corsAllowedMethods) { this.corsAllowedMethods = corsAllowedMethods; }
        public String getJacksonTimeZone() { return jacksonTimeZone; }
        public void setJacksonTimeZone(String jacksonTimeZone) { this.jacksonTimeZone = jacksonTimeZone; }
    }

    public static class Security {
        private boolean enabled = false;
        private String jwtSecret;
        private long jwtValidityInMillis = 3600000;
        private String headerName = "Authorization";
        private String[] publicPaths = {"/auth/**", "/actuator/health"};

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getJwtSecret() { return jwtSecret; }
        public void setJwtSecret(String jwtSecret) { this.jwtSecret = jwtSecret; }
        public long getJwtValidityInMillis() { return jwtValidityInMillis; }
        public void setJwtValidityInMillis(long jwtValidityInMillis) { this.jwtValidityInMillis = jwtValidityInMillis; }
        public String getHeaderName() { return headerName; }
        public void setHeaderName(String headerName) { this.headerName = headerName; }
        public String[] getPublicPaths() { return publicPaths; }
        public void setPublicPaths(String[] publicPaths) { this.publicPaths = publicPaths; }
    }

    public static class Audit {
        private boolean enabled = false;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }

    public static class Observability {
        private boolean mdcEnabled = true;
        private boolean metricsEnabled = true;
        private String applicationName;

        public boolean isMdcEnabled() { return mdcEnabled; }
        public void setMdcEnabled(boolean mdcEnabled) { this.mdcEnabled = mdcEnabled; }
        public boolean isMetricsEnabled() { return metricsEnabled; }
        public void setMetricsEnabled(boolean metricsEnabled) { this.metricsEnabled = metricsEnabled; }
        public String getApplicationName() { return applicationName; }
        public void setApplicationName(String applicationName) { this.applicationName = applicationName; }
    }

    public static class Idempotency {
        private boolean enabled = false;
        private String headerName = "X-Idempotency-Key";
        private long ttlHours = 24;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getHeaderName() { return headerName; }
        public void setHeaderName(String headerName) { this.headerName = headerName; }
        public long getTtlHours() { return ttlHours; }
        public void setTtlHours(long ttlHours) { this.ttlHours = ttlHours; }
    }

    public static class Outbox {
        private boolean enabled = false;
        private long pollIntervalMs = 5000;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public long getPollIntervalMs() { return pollIntervalMs; }
        public void setPollIntervalMs(long pollIntervalMs) { this.pollIntervalMs = pollIntervalMs; }
    }
}
