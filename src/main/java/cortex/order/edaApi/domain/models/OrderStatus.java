package cortex.order.edaApi.domain.models;

import cortex.order.edaApi.domain.models.enums.OrderStatusEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "order_statuses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    // Optional: store enum id in DB
    @Column(nullable = false, unique = true)
    private int enumId;

    public boolean isFinal(){
        return name.equals(OrderStatusEnum.SHIPPED.getDisplayName()) ||
        name.equals(OrderStatusEnum.CANCELLED.getDisplayName()) ||
        name.equals(OrderStatusEnum.DELIVERED.getDisplayName());
    }
    public boolean isPending(){
        return name.equals(OrderStatusEnum.PENDING.getDisplayName());
    }
    public OrderStatus(String name) {
        this.name = name;
        this.enumId = OrderStatusEnum.fromDisplayName(name).getId();
    }
}

