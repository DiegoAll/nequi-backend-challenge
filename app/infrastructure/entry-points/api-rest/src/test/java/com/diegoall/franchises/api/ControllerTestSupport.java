package com.diegoall.franchises.api;

import com.diegoall.franchises.api.security.TokenService;
import com.diegoall.franchises.usecase.branch.BranchUseCase;
import com.diegoall.franchises.usecase.franchise.FranchiseUseCase;
import com.diegoall.franchises.usecase.product.ProductUseCase;
import com.diegoall.franchises.usecase.product.TopStockProductUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Map;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

/**
 * Base de las pruebas de los controllers. TestConfig registra todos los controllers, así que cada
 * prueba necesita un mock de todos los casos de uso; tenerlos aquí también hace que todas las pruebas
 * compartan el mismo contexto de Spring.
 *
 * Las peticiones pasan por la cadena de Spring Security real. Por defecto el cliente lleva un token del
 * cliente admin (todos los scopes); las pruebas de autorización usan anonymousClient o clientWithToken.
 * Los valores de auth son solo de prueba.
 */
@SpringBootTest(classes = TestConfig.class, properties = {
        "auth.jwt.issuer=nequi-franchises-api",
        "auth.jwt.audience=nequi-franchises",
        "auth.jwt.ttl=15m",
        "auth.jwt.signing-key=test-only-jwt-signing-key-00000000000000000", // gitleaks:allow
        "auth.clients.reader.secret={noop}reader-test", // gitleaks:allow
        "auth.clients.reader.scopes=franchises:read",
        "auth.clients.admin.secret={noop}admin-test", // gitleaks:allow
        "auth.clients.admin.scopes=franchises:read,franchises:write,inventory:admin"
})
public abstract class ControllerTestSupport {

    protected static final Map<String, String> CLIENT_SECRETS = Map.of(
            "reader", "reader-test", // gitleaks:allow
            "admin", "admin-test"); // gitleaks:allow

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private TokenService tokenService;

    @MockitoBean
    protected FranchiseUseCase franchiseUseCase;

    @MockitoBean
    protected BranchUseCase branchUseCase;

    @MockitoBean
    protected ProductUseCase productUseCase;

    @MockitoBean
    protected TopStockProductUseCase topStockProductUseCase;

    protected RestTestClient client;

    private MockMvc mockMvc;

    @BeforeEach
    void setUpClient() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        client = clientWithToken(tokenFor("admin"));
    }

    protected String tokenFor(String clientId) {
        return tokenService.issue(clientId, CLIENT_SECRETS.get(clientId)).accessToken();
    }

    protected RestTestClient clientWithToken(String token) {
        return RestTestClient.bindTo(mockMvc)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .build();
    }

    protected RestTestClient anonymousClient() {
        return RestTestClient.bindTo(mockMvc).build();
    }
}
