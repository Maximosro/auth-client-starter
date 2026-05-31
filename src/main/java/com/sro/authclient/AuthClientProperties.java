package com.sro.authclient;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "auth.client")
public class AuthClientProperties {

    private String publicKey;
    private long expirationToleranceMs = 5000;

    public String getPublicKey() {
        return publicKey;
    }

    public void setPublicKey(String publicKey) {
        this.publicKey = publicKey;
    }

    public long getExpirationToleranceMs() {
        return expirationToleranceMs;
    }

    public void setExpirationToleranceMs(long expirationToleranceMs) {
        this.expirationToleranceMs = expirationToleranceMs;
    }
}
