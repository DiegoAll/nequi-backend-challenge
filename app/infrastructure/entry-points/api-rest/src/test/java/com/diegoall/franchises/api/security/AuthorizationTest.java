package com.diegoall.franchises.api.security;

import com.diegoall.franchises.api.ControllerTestSupport;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Autenticación (401) y autorización por scope (403) sobre rutas reales de la API.
 */
class AuthorizationTest extends ControllerTestSupport {

    private static final String FRANCHISE_ID = UUID.randomUUID().toString();
    private static final String TOP_STOCK = "/api/v1/franchises/{franchiseId}/top-stock-products";
    private static final String FRANCHISES = "/api/v1/franchises";

    @Test
    void aRequestWithoutTokenReturns401ProblemDetail() {
        anonymousClient().get()
                .uri(TOP_STOCK, FRANCHISE_ID)
                .exchange()
                .expectStatus().isUnauthorized()
                .expectHeader().valueMatches(HttpHeaders.WWW_AUTHENTICATE, "^Bearer.*")
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.status").isEqualTo(401);

        verify(topStockProductUseCase, never()).findByFranchise(anyString());
    }

    @Test
    void aMalformedTokenReturns401() {
        clientWithToken("not-a-jwt").get()
                .uri(TOP_STOCK, FRANCHISE_ID)
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void aTokenSignedWithAnotherKeyReturns401() {
        byte[] otherKey = "a-key-this-api-does-not-trust-000000000000".getBytes(StandardCharsets.UTF_8); // gitleaks:allow
        NimbusJwtEncoder foreignEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(otherKey));
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("nequi-franchises-api")
                .subject("admin")
                .audience(List.of("nequi-franchises"))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .claim("scope", "franchises:read")
                .build();
        String forged = foreignEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();

        clientWithToken(forged).get()
                .uri(TOP_STOCK, FRANCHISE_ID)
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void theReaderCanQueryTheTopStockProducts() {
        when(topStockProductUseCase.findByFranchise(FRANCHISE_ID)).thenReturn(List.of());

        clientWithToken(tokenFor("reader")).get()
                .uri(TOP_STOCK, FRANCHISE_ID)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void theReaderCannotCreateAFranchise() {
        clientWithToken(tokenFor("reader")).post()
                .uri(FRANCHISES)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"Acme Coffee\"}")
                .exchange()
                .expectStatus().isForbidden()
                .expectHeader().valueMatches(HttpHeaders.WWW_AUTHENTICATE, ".*insufficient_scope.*")
                .expectBody()
                .jsonPath("$.status").isEqualTo(403);

        verify(franchiseUseCase, never()).create(anyString());
    }

    @Test
    void theReaderCannotDeleteAProduct() {
        clientWithToken(tokenFor("reader")).delete()
                .uri(FRANCHISES + "/{f}/branches/{b}/products/{p}", FRANCHISE_ID, UUID.randomUUID(), UUID.randomUUID())
                .exchange()
                .expectStatus().isForbidden();

        verify(productUseCase, never()).delete(anyString(), anyString(), anyString());
    }

    @Test
    void anUndeclaredRouteIsDenied() {
        client.get()
                .uri("/api/v1/undeclared")
                .exchange()
                .expectStatus().isForbidden();
    }
}
