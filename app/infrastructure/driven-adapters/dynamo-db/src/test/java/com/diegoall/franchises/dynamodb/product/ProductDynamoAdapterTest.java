package com.diegoall.franchises.dynamodb.product;

import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import com.diegoall.franchises.model.product.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.CancellationReason;
import software.amazon.awssdk.services.dynamodb.model.ConditionCheck;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.DeleteItemRequest;
import software.amazon.awssdk.services.dynamodb.model.DeleteItemResponse;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.GetItemResponse;
import software.amazon.awssdk.services.dynamodb.model.Put;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.PutItemResponse;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryResponse;
import software.amazon.awssdk.services.dynamodb.model.TransactWriteItem;
import software.amazon.awssdk.services.dynamodb.model.TransactWriteItemsRequest;
import software.amazon.awssdk.services.dynamodb.model.TransactWriteItemsResponse;
import software.amazon.awssdk.services.dynamodb.model.TransactionCanceledException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Cliente enhanced real sobre un cliente de bajo nivel simulado (ver BranchDynamoAdapterTest).
 */
class ProductDynamoAdapterTest {

    private static final String FRANCHISE_ID = UUID.randomUUID().toString();
    private static final String BRANCH_ID = UUID.randomUUID().toString();

    private DynamoDbClient dynamoDbClient;
    private ProductDynamoAdapter adapter;

    @BeforeEach
    void setUp() {
        dynamoDbClient = mock(DynamoDbClient.class);
        // Las queries del cliente enhanced pasan por queryPaginator, un método default de la interfaz que
        // Mockito también reemplaza (devolvería null). El método real arma el paginador y este llama al
        // query() simulado de cada prueba.
        when(dynamoDbClient.queryPaginator(any(QueryRequest.class))).thenCallRealMethod();
        DynamoDbEnhancedClient enhancedClient = DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();
        adapter = new ProductDynamoAdapter(enhancedClient, "franchises");
    }

    @Test
    void createChecksTheBranchAndWritesTheIndexAttributes() {
        when(dynamoDbClient.transactWriteItems(any(TransactWriteItemsRequest.class)))
                .thenReturn(TransactWriteItemsResponse.builder().build());
        Product product = Product.create(FRANCHISE_ID, BRANCH_ID, "Espresso", 25);

        adapter.create(product);

        ArgumentCaptor<TransactWriteItemsRequest> captor = ArgumentCaptor.forClass(TransactWriteItemsRequest.class);
        verify(dynamoDbClient).transactWriteItems(captor.capture());
        List<TransactWriteItem> items = captor.getValue().transactItems();

        ConditionCheck check = items.get(0).conditionCheck();
        assertEquals("BRANCH#" + BRANCH_ID, check.key().get("sk").s());

        Put put = items.get(1).put();
        assertEquals("PRODUCT#" + BRANCH_ID + "#" + product.id(), put.item().get("sk").s());
        assertEquals("BRANCH#" + FRANCHISE_ID + "#" + BRANCH_ID, put.item().get("gsi1pk").s());
        assertEquals("25", put.item().get("gsi1sk").n());
        assertEquals("25", put.item().get("stock").n());
    }

    @Test
    void createFailsWithNotFoundWhenTheBranchDoesNotExist() {
        when(dynamoDbClient.transactWriteItems(any(TransactWriteItemsRequest.class)))
                .thenThrow(TransactionCanceledException.builder()
                        .message("cancelled")
                        .cancellationReasons(
                                CancellationReason.builder().code("ConditionalCheckFailed").build(),
                                CancellationReason.builder().code("None").build())
                        .build());

        Product product = Product.create(FRANCHISE_ID, BRANCH_ID, "Espresso", 25);

        assertThrows(ResourceNotFoundException.class, () -> adapter.create(product));
    }

    @Test
    void findByIdMapsTheStoredItem() {
        Product product = Product.create(FRANCHISE_ID, BRANCH_ID, "Espresso", 25);
        when(dynamoDbClient.getItem(any(GetItemRequest.class))).thenReturn(GetItemResponse.builder()
                .item(Map.of(
                        "pk", AttributeValue.fromS("FRANCHISE#" + FRANCHISE_ID),
                        "sk", AttributeValue.fromS("PRODUCT#" + BRANCH_ID + "#" + product.id()),
                        "id", AttributeValue.fromS(product.id()),
                        "franchiseId", AttributeValue.fromS(FRANCHISE_ID),
                        "branchId", AttributeValue.fromS(BRANCH_ID),
                        "name", AttributeValue.fromS("Espresso"),
                        "stock", AttributeValue.fromN("25")))
                .build());

        assertEquals(Optional.of(product), adapter.findById(FRANCHISE_ID, BRANCH_ID, product.id()));
    }

    @Test
    void findTopByStockReadsTheFirstItemOfTheBranchIndexInDescendingOrder() {
        Product product = Product.create(FRANCHISE_ID, BRANCH_ID, "Espresso", 40);
        when(dynamoDbClient.query(any(QueryRequest.class))).thenReturn(QueryResponse.builder()
                .items(List.of(Map.of(
                        "pk", AttributeValue.fromS("FRANCHISE#" + FRANCHISE_ID),
                        "sk", AttributeValue.fromS("PRODUCT#" + BRANCH_ID + "#" + product.id()),
                        "id", AttributeValue.fromS(product.id()),
                        "franchiseId", AttributeValue.fromS(FRANCHISE_ID),
                        "branchId", AttributeValue.fromS(BRANCH_ID),
                        "name", AttributeValue.fromS("Espresso"),
                        "stock", AttributeValue.fromN("40"),
                        "gsi1pk", AttributeValue.fromS("BRANCH#" + FRANCHISE_ID + "#" + BRANCH_ID),
                        "gsi1sk", AttributeValue.fromN("40"))))
                .build());

        assertEquals(Optional.of(product), adapter.findTopByStock(FRANCHISE_ID, BRANCH_ID));

        ArgumentCaptor<QueryRequest> captor = ArgumentCaptor.forClass(QueryRequest.class);
        verify(dynamoDbClient).query(captor.capture());
        QueryRequest request = captor.getValue();
        assertEquals("gsi1", request.indexName());
        assertFalse(request.scanIndexForward());
        assertEquals(1, request.limit());
        assertTrue(request.expressionAttributeValues()
                .containsValue(AttributeValue.fromS("BRANCH#" + FRANCHISE_ID + "#" + BRANCH_ID)));
    }

    @Test
    void findTopByStockOfABranchWithoutProductsIsEmpty() {
        when(dynamoDbClient.query(any(QueryRequest.class))).thenReturn(QueryResponse.builder().build());

        assertEquals(Optional.empty(), adapter.findTopByStock(FRANCHISE_ID, BRANCH_ID));
    }

    @Test
    void updateRewritesTheIndexSortKeyWithTheNewStock() {
        when(dynamoDbClient.putItem(any(PutItemRequest.class))).thenReturn(PutItemResponse.builder().build());
        Product restocked = Product.create(FRANCHISE_ID, BRANCH_ID, "Espresso", 25).withStock(40);

        adapter.update(restocked);

        ArgumentCaptor<PutItemRequest> captor = ArgumentCaptor.forClass(PutItemRequest.class);
        verify(dynamoDbClient).putItem(captor.capture());
        assertEquals("40", captor.getValue().item().get("stock").n());
        assertEquals("40", captor.getValue().item().get("gsi1sk").n());
        assertEquals("attribute_exists(pk)", captor.getValue().conditionExpression());
    }

    @Test
    void deleteRequiresTheItemToExist() {
        when(dynamoDbClient.deleteItem(any(DeleteItemRequest.class)))
                .thenReturn(DeleteItemResponse.builder().build());
        String productId = UUID.randomUUID().toString();

        adapter.delete(FRANCHISE_ID, BRANCH_ID, productId);

        ArgumentCaptor<DeleteItemRequest> captor = ArgumentCaptor.forClass(DeleteItemRequest.class);
        verify(dynamoDbClient).deleteItem(captor.capture());
        assertEquals("PRODUCT#" + BRANCH_ID + "#" + productId, captor.getValue().key().get("sk").s());
        assertEquals("attribute_exists(pk)", captor.getValue().conditionExpression());
    }

    @Test
    void deleteOfAMissingProductFailsWithNotFound() {
        when(dynamoDbClient.deleteItem(any(DeleteItemRequest.class)))
                .thenThrow(ConditionalCheckFailedException.builder().message("condition failed").build());

        assertThrows(ResourceNotFoundException.class,
                () -> adapter.delete(FRANCHISE_ID, BRANCH_ID, UUID.randomUUID().toString()));
    }
}
