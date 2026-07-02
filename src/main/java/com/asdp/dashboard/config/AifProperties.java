package com.asdp.dashboard.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Binds the `aif.*` block in application.yml: the registered client
 * credentials (Bearer tokens), replay-protection tolerance, and per-client
 * rate-limit / idempotency defaults. This is a POC-grade, config-file-based
 * client registry - the end user's production Spring Boot service should
 * back this with a real client-management table/service.
 */
@ConfigurationProperties(prefix = "aif")
public class AifProperties {

    private Auth auth = new Auth();
    private List<Client> clients = new ArrayList<>();
    private RateLimit rateLimit = new RateLimit();
    private Idempotency idempotency = new Idempotency();

    public Auth getAuth() {
        return auth;
    }

    public void setAuth(Auth auth) {
        this.auth = auth;
    }

    public List<Client> getClients() {
        return clients;
    }

    public void setClients(List<Client> clients) {
        this.clients = clients;
    }

    public RateLimit getRateLimit() {
        return rateLimit;
    }

    public void setRateLimit(RateLimit rateLimit) {
        this.rateLimit = rateLimit;
    }

    public Idempotency getIdempotency() {
        return idempotency;
    }

    public void setIdempotency(Idempotency idempotency) {
        this.idempotency = idempotency;
    }

    public Client findClient(String clientId) {
        return clients.stream()
                .filter(c -> c.getClientId().equals(clientId))
                .findFirst()
                .orElse(null);
    }

    public static class Auth {
        private int timestampToleranceSeconds = 300;

        public int getTimestampToleranceSeconds() {
            return timestampToleranceSeconds;
        }

        public void setTimestampToleranceSeconds(int timestampToleranceSeconds) {
            this.timestampToleranceSeconds = timestampToleranceSeconds;
        }
    }

    public static class Client {
        private String clientId;
        private String displayName;
        private String token;

        public String getClientId() {
            return clientId;
        }

        public void setClientId(String clientId) {
            this.clientId = clientId;
        }

        public String getDisplayName() {
            return displayName;
        }

        public void setDisplayName(String displayName) {
            this.displayName = displayName;
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }
    }

    public static class RateLimit {
        private int readCapacity = 100;
        private int readRefillPeriodSeconds = 60;
        private int writeCapacity = 20;
        private int writeRefillPeriodSeconds = 60;

        public int getReadCapacity() {
            return readCapacity;
        }

        public void setReadCapacity(int readCapacity) {
            this.readCapacity = readCapacity;
        }

        public int getReadRefillPeriodSeconds() {
            return readRefillPeriodSeconds;
        }

        public void setReadRefillPeriodSeconds(int readRefillPeriodSeconds) {
            this.readRefillPeriodSeconds = readRefillPeriodSeconds;
        }

        public int getWriteCapacity() {
            return writeCapacity;
        }

        public void setWriteCapacity(int writeCapacity) {
            this.writeCapacity = writeCapacity;
        }

        public int getWriteRefillPeriodSeconds() {
            return writeRefillPeriodSeconds;
        }

        public void setWriteRefillPeriodSeconds(int writeRefillPeriodSeconds) {
            this.writeRefillPeriodSeconds = writeRefillPeriodSeconds;
        }
    }

    public static class Idempotency {
        private int ttlHours = 24;

        public int getTtlHours() {
            return ttlHours;
        }

        public void setTtlHours(int ttlHours) {
            this.ttlHours = ttlHours;
        }
    }
}
