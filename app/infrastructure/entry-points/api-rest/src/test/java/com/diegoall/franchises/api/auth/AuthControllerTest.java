package com.diegoall.franchises.api.auth;

import com.diegoall.franchises.api.ControllerTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class AuthControllerTest extends ControllerTestSupport {

    private static final String TOKEN = "/api/v1/auth/token";

    @Test
    void validCredentialsReturnABearerToken() {
        anonymousClient().post()
                .uri(TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"clientId\":\"reader\",\"clientSecret\":\"" + CLIENT_SECRETS.get("reader") + "\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.access_token").isNotEmpty()
                .jsonPath("$.token_type").isEqualTo("Bearer")
                .jsonPath("$.expires_in").isEqualTo(900);
    }

    @Test
    void aWrongSecretReturns401ProblemDetail() {
        anonymousClient().post()
                .uri(TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"clientId\":\"reader\",\"clientSecret\":\"wrong\"}")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.title").isEqualTo("Invalid client")
                .jsonPath("$.access_token").doesNotExist();
    }

    @Test
    void anUnknownClientGetsTheSameAnswerAsAWrongSecret() {
        anonymousClient().post()
                .uri(TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"clientId\":\"intruder\",\"clientSecret\":\"wrong\"}")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.title").isEqualTo("Invalid client");
    }

    @Test
    void blankCredentialsReturn400() {
        anonymousClient().post()
                .uri(TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"clientId\":\"\",\"clientSecret\":\"\"}")
                .exchange()
                .expectStatus().isBadRequest();
    }
}
