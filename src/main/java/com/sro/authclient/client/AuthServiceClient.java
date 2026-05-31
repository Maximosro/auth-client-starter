package com.sro.authclient.client;

import com.sro.authclient.dto.AuthResponse;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.Map;

public class AuthServiceClient {

    private final RestClient restClient;
    private final String authServiceUrl;

    public AuthServiceClient(RestClient.Builder builder, String authServiceUrl) {
        this.restClient = builder.build();
        this.authServiceUrl = authServiceUrl;
    }

    public AuthResponse login(String email, String password) {
        return restClient.post()
                .uri(authServiceUrl + "/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("email", email, "password", password))
                .retrieve()
                .body(AuthResponse.class);
    }

    public AuthResponse register(String email, String password) {
        return restClient.post()
                .uri(authServiceUrl + "/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("email", email, "password", password))
                .retrieve()
                .body(AuthResponse.class);
    }
}
