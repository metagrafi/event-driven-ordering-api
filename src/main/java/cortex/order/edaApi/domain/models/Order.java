package cortex.order.edaApi.domain.models;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import cortex.order.edaApi.domain.events.OrderUpdatedDomainEvent;
import cortex.order.edaApi.domain.events.OrderCreatedDomainEvent;
import cortex.order.edaApi.domain.events.OrderStatusChangedDomainEvent;
import cortex.order.edaApi.domain.models.dtos.OrderItemSnapshot;
import cortex.order.edaApi.domain.models.enums.OrderStatusEnum;

@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends AggregateRoot {

    @Id
    private UUID id = UUID.randomUUID();

    @Version
    private long version;

    private String customerName;
    private double totalAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id", nullable = false)
    private OrderStatus status;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference // << prevents infinite recursion
    private List<OrderItem> items = new ArrayList<>();

    public Order(String customerName,
            OrderStatus status,
            List<OrderItem> items) {

        this.customerName = customerName;
        addItems(items);
        setStatus(status);

        items.forEach(item -> item.attachTo(this));
        recalcTotal();
        addDomainEvent(new OrderCreatedDomainEvent(
                id,
                snapshotItems()));
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public void addItem(OrderItem item) {
        item.attachTo(this);
        items.add(item);
    }

    public void addItems(List<OrderItem> items) {
        this.items.addAll(items);
        this.items.forEach(item -> item.attachTo(this));
    }

    public void removeItem(OrderItem item) {
        items.remove(item);
        item.attachTo(null);
    }

    // totalAmount auto-calculated:
    public void recalcTotal() {
        totalAmount = items.stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();
    }

    public void removeAllItems() {
        for (OrderItem item : new ArrayList<>(items)) {
            removeItem(item);
        }
    }

    public void updateItems(List<OrderItem> newItems) {

        if (status.isFinal()) {
            throw new IllegalStateException("Cannot update items on a final order");
        }

        List<OrderItemSnapshot> before = snapshotItems();

        items.clear();
        addItems(newItems);
        recalcTotal();

        List<OrderItemSnapshot> after = snapshotItems();

        addDomainEvent(new OrderUpdatedDomainEvent(
                id,
                before,
                after));
    }

    public void changeStatus(OrderStatus newStatus) {
        Objects.requireNonNull(newStatus, "OrderStatus cannot be null");

        // Prevent redundant state changes
        if (this.status.equals(newStatus)) {
            return; // no-op
        }

        // Optional: Validate legal state transitions
        if (!isValidTransition(this.status, newStatus)) {
            throw new IllegalStateException(
                    "Cannot change status from " + this.status.getName() +
                            " to " + newStatus.getName());
        }

        OrderStatus old = this.status;
        this.status = newStatus;

        // trigger side effects
        addDomainEvent(new OrderStatusChangedDomainEvent(this.id, old, newStatus));
    }

    private boolean isValidTransition(OrderStatus oldStatus, OrderStatus newStatus) {

        // Map DB entity to enum
        OrderStatusEnum oldEnum = OrderStatusEnum.fromDisplayName(oldStatus.getName());
        OrderStatusEnum newEnum = OrderStatusEnum.fromDisplayName(newStatus.getName());

        return switch (oldEnum) {

            case CREATED -> newEnum == OrderStatusEnum.PENDING
                    || newEnum == OrderStatusEnum.CANCELLED;

            case PENDING -> newEnum == OrderStatusEnum.PROCESSING
                    || newEnum == OrderStatusEnum.CANCELLED;

            case PROCESSING -> newEnum == OrderStatusEnum.SHIPPED
                    || newEnum == OrderStatusEnum.CANCELLED;

            case SHIPPED -> newEnum == OrderStatusEnum.DELIVERED;

            case DELIVERED -> false; // terminal

            case CANCELLED -> false; // terminal
        };
    }

    private List<OrderItemSnapshot> snapshotItems() {
        return items.stream()
                .map(i -> new OrderItemSnapshot(
                        i.getInventoryItemId(),
                        i.getQuantity()))
                .toList();
    }
}
