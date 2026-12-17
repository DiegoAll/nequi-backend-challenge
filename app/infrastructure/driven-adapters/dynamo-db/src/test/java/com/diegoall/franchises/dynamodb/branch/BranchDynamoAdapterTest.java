package com.diegoall.franchises.dynamodb.branch;

import com.diegoall.franchises.model.branch.Branch;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.CancellationReason;
import software.amazon.awssdk.services.dynamodb.model.ConditionCheck;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.GetItemResponse;
import software.amazon.awssdk.services.dynamodb.model.Put;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * El cliente enhanced es real y arma las peticiones; solo se simula el cliente de bajo nivel que habla
 * con AWS. Así se verifica el contenido de la transacción que llegaría a DynamoDB.
 */
class BranchDynamoAdapterTest {

    private static final String FRANCHISE_ID = UUID.randomUUID().toString();

    private DynamoDbClient dynamoDbClient;
    private BranchDynamoAdapter adapter;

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
        adapter = new BranchDynamoAdapter(enhancedClient, "franchises");
    }

    @Test
    void findByFranchiseQueriesOnlyTheBranchItemsOfThePartition() {
        Branch branch = Branch.create(FRANCHISE_ID, "Downtown");
        when(dynamoDbClient.query(any(QueryRequest.class))).thenReturn(QueryResponse.builder()
                .items(List.of(Map.of(
                        "pk", AttributeValue.fromS("FRANCHISE#" + FRANCHISE_ID),
                        "sk", AttributeValue.fromS("BRANCH#" + branch.id()),
                        "id", AttributeValue.fromS(branch.id()),
                        "franchiseId", AttributeValue.fromS(FRANCHISE_ID),
                        "name", AttributeValue.fromS("Downtown"))))
                .build());

        assertEquals(List.of(branch), adapter.findByFranchise(FRANCHISE_ID));

        ArgumentCaptor<QueryRequest> captor = ArgumentCaptor.forClass(QueryRequest.class);
        verify(dynamoDbClient).query(captor.capture());
        QueryRequest request = captor.getValue();
        assertTrue(request.keyConditionExpression().contains("begins_with"));
        assertTrue(request.expressionAttributeValues().containsValue(AttributeValue.fromS("FRANCHISE#" + FRANCHISE_ID)));
        assertTrue(request.expressionAttributeValues().containsValue(AttributeValue.fromS("BRANCH#")));
    }

    @Test
    void createChecksTheFranchiseAndPutsTheBranchInOneTransaction() {
        when(dynamoDbClient.transactWriteItems(any(TransactWriteItemsRequest.class)))
                .thenReturn(TransactWriteItemsResponse.builder().build());
        Branch branch = Branch.create(FRANCHISE_ID, "Downtown");

        adapter.create(branch);

        ArgumentCaptor<TransactWriteItemsRequest> captor = ArgumentCaptor.forClass(TransactWriteItemsRequest.class);
        verify(dynamoDbClient).transactWriteItems(captor.capture());
        List<TransactWriteItem> items = captor.getValue().transactItems();
        assertEquals(2, items.size());

        ConditionCheck check = items.get(0).conditionCheck();
        assertEquals("FRANCHISE#" + FRANCHISE_ID, check.key().get("pk").s());
        assertEquals("META", check.key().get("sk").s());
        assertEquals("attribute_exists(pk)", check.conditionExpression());

        Put put = items.get(1).put();
        assertEquals("FRANCHISE#" + FRANCHISE_ID, put.item().get("pk").s());
        assertEquals("BRANCH#" + branch.id(), put.item().get("sk").s());
        assertEquals("Downtown", put.item().get("name").s());
        assertEquals("attribute_not_exists(pk)", put.conditionExpression());
    }

    @Test
    void createFailsWithNotFoundWhenTheFranchiseCheckFails() {
        when(dynamoDbClient.transactWriteItems(any(TransactWriteItemsRequest.class)))
                .thenThrow(cancelledWith("ConditionalCheckFailed", "None"));

        Branch branch = Branch.create(FRANCHISE_ID, "Downtown");

        assertThrows(ResourceNotFoundException.class, () -> adapter.create(branch));
    }

    @Test
    void createRethrowsOtherTransactionFailures() {
        when(dynamoDbClient.transactWriteItems(any(TransactWriteItemsRequest.class)))
                .thenThrow(cancelledWith("None", "ConditionalCheckFailed"));

        Branch branch = Branch.create(FRANCHISE_ID, "Downtown");

        assertThrows(TransactionCanceledException.class, () -> adapter.create(branch));
    }

    @Test
    void findByIdMapsTheStoredItem() {
        Branch branch = Branch.create(FRANCHISE_ID, "Downtown");
        when(dynamoDbClient.getItem(any(GetItemRequest.class))).thenReturn(GetItemResponse.builder()
                .item(Map.of(
                        "pk", AttributeValue.fromS("FRANCHISE#" + FRANCHISE_ID),
                        "sk", AttributeValue.fromS("BRANCH#" + branch.id()),
                        "id", AttributeValue.fromS(branch.id()),
                        "franchiseId", AttributeValue.fromS(FRANCHISE_ID),
                        "name", AttributeValue.fromS("Downtown")))
                .build());

        assertEquals(Optional.of(branch), adapter.findById(FRANCHISE_ID, branch.id()));
    }

    @Test
    void findByIdReturnsEmptyWhenTheItemDoesNotExist() {
        when(dynamoDbClient.getItem(any(GetItemRequest.class))).thenReturn(GetItemResponse.builder().build());

        assertEquals(Optional.empty(), adapter.findById(FRANCHISE_ID, UUID.randomUUID().toString()));
    }

    @Test
    void updateTranslatesAFailedConditionIntoNotFound() {
        when(dynamoDbClient.putItem(any(PutItemRequest.class)))
                .thenThrow(ConditionalCheckFailedException.builder().message("condition failed").build());

        Branch branch = Branch.create(FRANCHISE_ID, "Downtown");

        assertThrows(ResourceNotFoundException.class, () -> adapter.update(branch));
    }

    private static TransactionCanceledException cancelledWith(String franchiseCheckCode, String putCode) {
        return TransactionCanceledException.builder()
                .message("cancelled")
                .cancellationReasons(
                        CancellationReason.builder().code(franchiseCheckCode).build(),
                        CancellationReason.builder().code(putCode).build())
                .build();
    }
}
