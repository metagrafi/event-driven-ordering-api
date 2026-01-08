package cortex.order.edaApi.domain.events;


import java.util.List;
import java.util.UUID;

import cortex.order.edaApi.domain.models.dtos.OrderItemSnapshot;
import cortex.order.edaApi.infrastructure.notification.INotification;

public class OrderUpdatedDomainEvent implements INotification {

    private final UUID orderId;
    private final List<OrderItemSnapshot> before;
    private final List<OrderItemSnapshot> after;

    public OrderUpdatedDomainEvent(
            UUID orderId,
            List<OrderItemSnapshot> before,
            List<OrderItemSnapshot> after) {
        this.orderId = orderId;
        this.before = List.copyOf(before);
        this.after = List.copyOf(after);
    }

    public UUID orderId() { return orderId; }
    public List<OrderItemSnapshot> before() { return before; }
    public List<OrderItemSnapshot> after() { return after; }
}



