package com.diegoall.franchises.dynamodb.product;

import com.diegoall.franchises.dynamodb.item.Keys;
import com.diegoall.franchises.dynamodb.item.TableItem;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import com.diegoall.franchises.model.product.Product;
import com.diegoall.franchises.model.product.gateways.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbIndex;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.ConditionCheck;
import software.amazon.awssdk.enhanced.dynamodb.model.DeleteItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.TransactPutItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.TransactWriteItemsEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.TransactionCanceledException;

import java.util.Optional;

/**
 * Producto en la tabla única: pk = FRANCHISE#franchiseId, sk = PRODUCT#branchId#productId.
 * Además lleva gsi1pk = BRANCH#franchiseId#branchId y gsi1sk = stock para el índice gsi1.
 */
@Repository
public class ProductDynamoAdapter implements ProductRepository {

    private static final Expression ITEM_MUST_EXIST =
            Expression.builder().expression("attribute_exists(pk)").build();
    private static final Expression ITEM_MUST_NOT_EXIST =
            Expression.builder().expression("attribute_not_exists(pk)").build();
    private static final String CONDITIONAL_CHECK_FAILED = "ConditionalCheckFailed";

    private final DynamoDbEnhancedClient client;
    private final DynamoDbTable<TableItem> table;
    private final DynamoDbIndex<TableItem> stockIndex;

    public ProductDynamoAdapter(DynamoDbEnhancedClient client,
                                @Value("${aws.dynamodb.table-name}") String tableName) {
        this.client = client;
        this.table = client.table(tableName, TableSchema.fromBean(TableItem.class));
        this.stockIndex = table.index(Keys.GSI1);
    }

    /**
     * Misma idea que en sucursales: en una transacción se verifica que la sucursal exista y se escribe
     * el producto.
     */
    @Override
    public Product create(Product product) {
        Key branchKey = Key.builder()
                .partitionValue(Keys.franchisePk(product.franchiseId()))
                .sortValue(Keys.branchSk(product.branchId()))
                .build();
        try {
            client.transactWriteItems(TransactWriteItemsEnhancedRequest.builder()
                    .addConditionCheck(table, ConditionCheck.builder()
                            .key(branchKey)
                            .conditionExpression(ITEM_MUST_EXIST)
                            .build())
                    .addPutItem(table, TransactPutItemEnhancedRequest.builder(TableItem.class)
                            .item(toItem(product))
                            .conditionExpression(ITEM_MUST_NOT_EXIST)
                            .build())
                    .build());
            return product;
        } catch (TransactionCanceledException e) {
            if (branchCheckFailed(e)) {
                throw new ResourceNotFoundException("Branch not found");
            }
            throw e;
        }
    }

    @Override
    public Optional<Product> findById(String franchiseId, String branchId, String productId) {
        TableItem item = table.getItem(key(franchiseId, branchId, productId));
        return Optional.ofNullable(item).map(ProductDynamoAdapter::toModel);
    }

    /**
     * El índice gsi1 tiene una partición por sucursal ordenada por stock. Se lee en orden descendente
     * (scanIndexForward=false) y solo el primer ítem (limit 1): DynamoDB entrega ya el de más stock.
     * Solo se pide la primera página para no seguir paginando el resto de productos.
     */
    @Override
    public Optional<Product> findTopByStock(String franchiseId, String branchId) {
        QueryEnhancedRequest topByStock = QueryEnhancedRequest.builder()
                .queryConditional(QueryConditional.keyEqualTo(Key.builder()
                        .partitionValue(Keys.branchIndexPk(franchiseId, branchId))
                        .build()))
                .scanIndexForward(false)
                .limit(1)
                .build();
        return stockIndex.query(topByStock).stream()
                .findFirst()
                .flatMap(page -> page.items().stream().findFirst())
                .map(ProductDynamoAdapter::toModel);
    }

    @Override
    public Product update(Product product) {
        try {
            table.putItem(PutItemEnhancedRequest.builder(TableItem.class)
                    .item(toItem(product))
                    .conditionExpression(ITEM_MUST_EXIST)
                    .build());
            return product;
        } catch (ConditionalCheckFailedException e) {
            throw new ResourceNotFoundException("Product not found");
        }
    }

    /**
     * La condición evita responder 204 por un producto que no existía.
     */
    @Override
    public void delete(String franchiseId, String branchId, String productId) {
        try {
            table.deleteItem(DeleteItemEnhancedRequest.builder()
                    .key(key(franchiseId, branchId, productId))
                    .conditionExpression(ITEM_MUST_EXIST)
                    .build());
        } catch (ConditionalCheckFailedException e) {
            throw new ResourceNotFoundException("Product not found");
        }
    }

    private static Key key(String franchiseId, String branchId, String productId) {
        return Key.builder()
                .partitionValue(Keys.franchisePk(franchiseId))
                .sortValue(Keys.productSk(branchId, productId))
                .build();
    }

    private static boolean branchCheckFailed(TransactionCanceledException e) {
        return e.hasCancellationReasons()
                && !e.cancellationReasons().isEmpty()
                && CONDITIONAL_CHECK_FAILED.equals(e.cancellationReasons().get(0).code());
    }

    private static TableItem toItem(Product product) {
        TableItem item = new TableItem();
        item.setPk(Keys.franchisePk(product.franchiseId()));
        item.setSk(Keys.productSk(product.branchId(), product.id()));
        item.setId(product.id());
        item.setFranchiseId(product.franchiseId());
        item.setBranchId(product.branchId());
        item.setName(product.name());
        item.setStock(product.stock());
        item.setGsi1pk(Keys.branchIndexPk(product.franchiseId(), product.branchId()));
        item.setGsi1sk(product.stock());
        return item;
    }

    private static Product toModel(TableItem item) {
        return new Product(item.getId(), item.getFranchiseId(), item.getBranchId(), item.getName(), item.getStock());
    }
}
