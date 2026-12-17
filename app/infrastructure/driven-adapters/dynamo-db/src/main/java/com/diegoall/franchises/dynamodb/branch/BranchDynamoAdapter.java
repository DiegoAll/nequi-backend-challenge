package com.diegoall.franchises.dynamodb.branch;

import com.diegoall.franchises.dynamodb.item.Keys;
import com.diegoall.franchises.dynamodb.item.TableItem;
import com.diegoall.franchises.model.branch.Branch;
import com.diegoall.franchises.model.branch.gateways.BranchRepository;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.ConditionCheck;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.TransactPutItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.TransactWriteItemsEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.TransactionCanceledException;

import java.util.List;
import java.util.Optional;

/**
 * Sucursal en la tabla única: pk = FRANCHISE#franchiseId, sk = BRANCH#branchId.
 */
@Repository
public class BranchDynamoAdapter implements BranchRepository {

    private static final Expression ITEM_MUST_EXIST =
            Expression.builder().expression("attribute_exists(pk)").build();
    private static final Expression ITEM_MUST_NOT_EXIST =
            Expression.builder().expression("attribute_not_exists(pk)").build();
    private static final String CONDITIONAL_CHECK_FAILED = "ConditionalCheckFailed";

    private final DynamoDbEnhancedClient client;
    private final DynamoDbTable<TableItem> table;

    public BranchDynamoAdapter(DynamoDbEnhancedClient client,
                               @Value("${aws.dynamodb.table-name}") String tableName) {
        this.client = client;
        this.table = client.table(tableName, TableSchema.fromBean(TableItem.class));
    }

    /**
     * Una sola transacción: verifica que la franquicia exista y escribe la sucursal. Si la verificación
     * falla, no se escribe nada (DynamoDB no tiene llaves foráneas).
     */
    @Override
    public Branch create(Branch branch) {
        Key franchiseKey = Key.builder()
                .partitionValue(Keys.franchisePk(branch.franchiseId()))
                .sortValue(Keys.META)
                .build();
        try {
            client.transactWriteItems(TransactWriteItemsEnhancedRequest.builder()
                    .addConditionCheck(table, ConditionCheck.builder()
                            .key(franchiseKey)
                            .conditionExpression(ITEM_MUST_EXIST)
                            .build())
                    .addPutItem(table, TransactPutItemEnhancedRequest.builder(TableItem.class)
                            .item(toItem(branch))
                            .conditionExpression(ITEM_MUST_NOT_EXIST)
                            .build())
                    .build());
            return branch;
        } catch (TransactionCanceledException e) {
            if (franchiseCheckFailed(e)) {
                throw new ResourceNotFoundException("Franchise not found");
            }
            throw e;
        }
    }

    @Override
    public Optional<Branch> findById(String franchiseId, String branchId) {
        TableItem item = table.getItem(Key.builder()
                .partitionValue(Keys.franchisePk(franchiseId))
                .sortValue(Keys.branchSk(branchId))
                .build());
        return Optional.ofNullable(item).map(BranchDynamoAdapter::toModel);
    }

    /**
     * Query sobre la partición de la franquicia con sk que empieza por BRANCH#. Los productos comparten
     * la partición pero su sk empieza por PRODUCT#, así que quedan fuera sin filtrar en memoria. items()
     * recorre todas las páginas que devuelva DynamoDB.
     */
    @Override
    public List<Branch> findByFranchise(String franchiseId) {
        QueryConditional branchesOfFranchise = QueryConditional.sortBeginsWith(Key.builder()
                .partitionValue(Keys.franchisePk(franchiseId))
                .sortValue(Keys.BRANCH_PREFIX)
                .build());
        return table.query(request -> request.queryConditional(branchesOfFranchise))
                .items()
                .stream()
                .map(BranchDynamoAdapter::toModel)
                .toList();
    }

    @Override
    public Branch update(Branch branch) {
        try {
            table.putItem(PutItemEnhancedRequest.builder(TableItem.class)
                    .item(toItem(branch))
                    .conditionExpression(ITEM_MUST_EXIST)
                    .build());
            return branch;
        } catch (ConditionalCheckFailedException e) {
            throw new ResourceNotFoundException("Branch not found");
        }
    }

    /**
     * El primer elemento de la transacción es la verificación de la franquicia; su motivo de cancelación
     * dice si fue ella la que falló.
     */
    private static boolean franchiseCheckFailed(TransactionCanceledException e) {
        return e.hasCancellationReasons()
                && !e.cancellationReasons().isEmpty()
                && CONDITIONAL_CHECK_FAILED.equals(e.cancellationReasons().get(0).code());
    }

    private static TableItem toItem(Branch branch) {
        TableItem item = new TableItem();
        item.setPk(Keys.franchisePk(branch.franchiseId()));
        item.setSk(Keys.branchSk(branch.id()));
        item.setId(branch.id());
        item.setFranchiseId(branch.franchiseId());
        item.setName(branch.name());
        return item;
    }

    private static Branch toModel(TableItem item) {
        return new Branch(item.getId(), item.getFranchiseId(), item.getName());
    }
}
