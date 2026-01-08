package cortex.order.edaApi.domain.models;


import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "order_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private UUID inventoryItemId;

    private String productName;
    private int quantity;
    private double price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    public OrderItem(UUID inventoryItemId,
                     String productName,
                     int quantity,
                     double price) {

        this.inventoryItemId = inventoryItemId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
    }

    void attachTo(Order order) {
        this.order = order;
    }
}
