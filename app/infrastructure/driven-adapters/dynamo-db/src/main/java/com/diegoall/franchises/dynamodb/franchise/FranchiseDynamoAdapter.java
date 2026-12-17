package com.diegoall.franchises.dynamodb.franchise;

import com.diegoall.franchises.dynamodb.item.Keys;
import com.diegoall.franchises.dynamodb.item.TableItem;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import com.diegoall.franchises.model.franchise.Franchise;
import com.diegoall.franchises.model.franchise.gateways.FranchiseRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

import java.util.Optional;

/**
 * Franquicia en la tabla única: pk = FRANCHISE#id, sk = META.
 */
@Repository
public class FranchiseDynamoAdapter implements FranchiseRepository {

    private static final Expression ITEM_MUST_NOT_EXIST =
            Expression.builder().expression("attribute_not_exists(pk)").build();
    private static final Expression ITEM_MUST_EXIST =
            Expression.builder().expression("attribute_exists(pk)").build();

    private final DynamoDbTable<TableItem> table;

    public FranchiseDynamoAdapter(DynamoDbEnhancedClient client,
                                  @Value("${aws.dynamodb.table-name}") String tableName) {
        this.table = client.table(tableName, TableSchema.fromBean(TableItem.class));
    }

    @Override
    public Franchise create(Franchise franchise) {
        table.putItem(PutItemEnhancedRequest.builder(TableItem.class)
                .item(toItem(franchise))
                .conditionExpression(ITEM_MUST_NOT_EXIST)
                .build());
        return franchise;
    }

    @Override
    public Optional<Franchise> findById(String franchiseId) {
        TableItem item = table.getItem(Key.builder()
                .partitionValue(Keys.franchisePk(franchiseId))
                .sortValue(Keys.META)
                .build());
        return Optional.ofNullable(item).map(FranchiseDynamoAdapter::toModel);
    }

    @Override
    public Franchise update(Franchise franchise) {
        try {
            table.putItem(PutItemEnhancedRequest.builder(TableItem.class)
                    .item(toItem(franchise))
                    .conditionExpression(ITEM_MUST_EXIST)
                    .build());
            return franchise;
        } catch (ConditionalCheckFailedException e) {
            throw new ResourceNotFoundException("Franchise not found");
        }
    }

    private static TableItem toItem(Franchise franchise) {
        TableItem item = new TableItem();
        item.setPk(Keys.franchisePk(franchise.id()));
        item.setSk(Keys.META);
        item.setId(franchise.id());
        item.setName(franchise.name());
        return item;
    }

    private static Franchise toModel(TableItem item) {
        return new Franchise(item.getId(), item.getName());
    }
}
