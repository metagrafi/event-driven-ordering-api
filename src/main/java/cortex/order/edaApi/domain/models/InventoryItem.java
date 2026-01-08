package cortex.order.edaApi.domain.models;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "inventory_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryItem {

    @Id
    private UUID id;

    @Version
    private long version;

    @Column(nullable = false, unique = true)
    private String productName;

    @Column(nullable = false)
    private int availableQuantity;

    public InventoryItem(UUID id, String productName, int quantity) {
        this.id = id;
        this.productName = productName;
        this.availableQuantity = quantity;
    }

    public void reserve(int quantity) {
        var newQuantity = availableQuantity - quantity;
        if (newQuantity < 0) {
            throw new IllegalStateException("Insufficient stock");
        }
        this.availableQuantity = newQuantity;
    }
}
