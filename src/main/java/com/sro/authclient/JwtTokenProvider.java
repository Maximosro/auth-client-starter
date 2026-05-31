package com.sro.authclient;

import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class JwtTokenProvider {

    private final AuthClientProperties properties;
    private RSAPublicKey publicKey;

    public JwtTokenProvider(AuthClientProperties properties) {
        this.properties = properties;
    }

    public AuthToken validateToken(String token) {
        if (publicKey == null) {
            publicKey = loadPublicKey(properties.getPublicKey());
        }

        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            JWSVerifier verifier = new RSASSAVerifier(publicKey);
            if (!signedJWT.verify(verifier)) {
                throw new JwtValidationException("Invalid token signature");
            }
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            Date expiration = claims.getExpirationTime();
            if (expiration != null && expiration.before(
                    new Date(System.currentTimeMillis() - properties.getExpirationToleranceMs()))) {
                throw new JwtValidationException("Token expired");
            }

            String email = claims.getSubject();
            String rolesStr = (String) claims.getClaim("roles");
            List<String> roles = (rolesStr != null)
                    ? Arrays.stream(rolesStr.split(","))
                            .map(String::trim)
                            .toList()
                    : Collections.emptyList();

            return new AuthToken(email, roles, token, expiration);
        } catch (JwtValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new JwtValidationException("Invalid token", e);
        }
    }

    private RSAPublicKey loadPublicKey(String location) {
        try {
            String pem;
            if (location.startsWith("http://") || location.startsWith("https://")) {
                try (InputStream in = new URL(location).openStream()) {
                    pem = new String(in.readAllBytes());
                }
            } else if (location.startsWith("classpath:")) {
                String path = location.substring("classpath:".length());
                try (InputStream in = getClass().getClassLoader().getResourceAsStream(path)) {
                    if (in == null) {
                        throw new RuntimeException("Public key not found on classpath: " + path);
                    }
                    pem = new String(in.readAllBytes());
                }
            } else {
                pem = Files.readString(Path.of(location));
            }
            return parseRsaPublicKey(pem);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load public key from: " + location, e);
        }
    }

    private RSAPublicKey parseRsaPublicKey(String pem) {
        try {
            String base64 = pem
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] keyBytes = Base64.getDecoder().decode(base64);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return (RSAPublicKey) keyFactory.generatePublic(spec);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse RSA public key", e);
        }
    }
}
