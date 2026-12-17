package com.diegoall.franchises.api.franchise;

import com.diegoall.franchises.api.TestConfig;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import com.diegoall.franchises.model.franchise.Franchise;
import com.diegoall.franchises.usecase.franchise.FranchiseUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = TestConfig.class)
class FranchiseControllerTest {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private FranchiseUseCase franchiseUseCase;

    private RestTestClient client;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void createReturns201WithLocationAndBody() {
        Franchise franchise = Franchise.create("Acme Coffee");
        when(franchiseUseCase.create("Acme Coffee")).thenReturn(franchise);

        client.post()
                .uri("/api/v1/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"Acme Coffee\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().location("/api/v1/franchises/" + franchise.id())
                .expectBody()
                .jsonPath("$.id").isEqualTo(franchise.id())
                .jsonPath("$.name").isEqualTo("Acme Coffee");
    }

    @Test
    void createWithBlankNameReturns400ProblemDetail() {
        client.post()
                .uri("/api/v1/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"  \"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);

        verify(franchiseUseCase, never()).create(anyString());
    }

    @Test
    void renameReturns200WithTheUpdatedFranchise() {
        Franchise franchise = Franchise.create("Acme Tea");
        when(franchiseUseCase.rename(franchise.id(), "Acme Tea")).thenReturn(franchise);

        client.patch()
                .uri("/api/v1/franchises/{id}", franchise.id())
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"Acme Tea\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Acme Tea");
    }

    @Test
    void renameOfAMissingFranchiseReturns404ProblemDetail() {
        String id = UUID.randomUUID().toString();
        when(franchiseUseCase.rename(eq(id), anyString())).thenThrow(new ResourceNotFoundException("Franchise not found"));

        client.patch()
                .uri("/api/v1/franchises/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"Acme Tea\"}")
                .exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.title").isEqualTo("Resource not found")
                .jsonPath("$.detail").isEqualTo("Franchise not found");
    }
}
