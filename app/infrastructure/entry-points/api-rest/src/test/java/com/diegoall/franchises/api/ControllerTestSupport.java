package com.diegoall.franchises.api;

import com.diegoall.franchises.usecase.branch.BranchUseCase;
import com.diegoall.franchises.usecase.franchise.FranchiseUseCase;
import com.diegoall.franchises.usecase.product.ProductUseCase;
import com.diegoall.franchises.usecase.product.TopStockProductUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

/**
 * Base de las pruebas de los controllers. TestConfig registra todos los controllers, así que cada
 * prueba necesita un mock de todos los casos de uso; tenerlos aquí también hace que todas las pruebas
 * compartan el mismo contexto de Spring.
 */
@SpringBootTest(classes = TestConfig.class)
public abstract class ControllerTestSupport {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    protected FranchiseUseCase franchiseUseCase;

    @MockitoBean
    protected BranchUseCase branchUseCase;

    @MockitoBean
    protected ProductUseCase productUseCase;

    @MockitoBean
    protected TopStockProductUseCase topStockProductUseCase;

    protected RestTestClient client;

    @BeforeEach
    void setUpClient() {
        client = RestTestClient.bindToApplicationContext(context).build();
    }
}
