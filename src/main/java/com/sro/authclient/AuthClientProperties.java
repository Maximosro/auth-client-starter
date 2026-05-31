package com.sro.authclient;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "auth.client")
public class AuthClientProperties {

    private String publicKey;
    private long expirationToleranceMs = 5000;
    private String cookieName = "auth_token";
    private String serviceUrl = "http://localhost:8091";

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

    public String getCookieName() {
        return cookieName;
    }

    public void setCookieName(String cookieName) {
        this.cookieName = cookieName;
    }

    public String getServiceUrl() {
        return serviceUrl;
    }

    public void setServiceUrl(String serviceUrl) {
        this.serviceUrl = serviceUrl;
    }
}
