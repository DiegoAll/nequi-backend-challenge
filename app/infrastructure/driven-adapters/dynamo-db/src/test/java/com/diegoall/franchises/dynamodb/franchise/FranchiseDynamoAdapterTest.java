package com.diegoall.franchises.dynamodb.franchise;

import com.diegoall.franchises.dynamodb.item.TableItem;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import com.diegoall.franchises.model.franchise.Franchise;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FranchiseDynamoAdapterTest {

    private DynamoDbTable<TableItem> table;
    private FranchiseDynamoAdapter adapter;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        DynamoDbEnhancedClient client = mock(DynamoDbEnhancedClient.class);
        table = mock(DynamoDbTable.class);
        when(client.table(anyString(), any(TableSchema.class))).thenReturn(table);
        adapter = new FranchiseDynamoAdapter(client, "franchises");
    }

    @Test
    @SuppressWarnings("unchecked")
    void createWritesTheMetaItemOnlyIfItDoesNotExist() {
        Franchise franchise = Franchise.create("Acme Coffee");

        adapter.create(franchise);

        ArgumentCaptor<PutItemEnhancedRequest<TableItem>> captor = ArgumentCaptor.forClass(PutItemEnhancedRequest.class);
        verify(table).putItem(captor.capture());
        TableItem item = captor.getValue().item();
        assertEquals("FRANCHISE#" + franchise.id(), item.getPk());
        assertEquals("META", item.getSk());
        assertEquals("Acme Coffee", item.getName());
        assertEquals("attribute_not_exists(pk)", captor.getValue().conditionExpression().expression());
    }

    @Test
    void findByIdMapsTheStoredItem() {
        Franchise franchise = Franchise.create("Acme Coffee");
        TableItem item = new TableItem();
        item.setId(franchise.id());
        item.setName(franchise.name());
        when(table.getItem(any(Key.class))).thenReturn(item);

        Optional<Franchise> found = adapter.findById(franchise.id());

        assertEquals(Optional.of(franchise), found);
    }

    @Test
    void findByIdReturnsEmptyWhenTheItemDoesNotExist() {
        when(table.getItem(any(Key.class))).thenReturn(null);

        assertTrue(adapter.findById(Franchise.create("Acme").id()).isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void updateRequiresTheItemToExistAndTranslatesAFailedConditionIntoNotFound() {
        doThrow(ConditionalCheckFailedException.builder().message("condition failed").build())
                .when(table).putItem(any(PutItemEnhancedRequest.class));
        Franchise franchise = Franchise.create("Acme Coffee");

        assertThrows(ResourceNotFoundException.class, () -> adapter.update(franchise));

        ArgumentCaptor<PutItemEnhancedRequest<TableItem>> captor = ArgumentCaptor.forClass(PutItemEnhancedRequest.class);
        verify(table).putItem(captor.capture());
        assertEquals("attribute_exists(pk)", captor.getValue().conditionExpression().expression());
    }
}
