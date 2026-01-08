package cortex.order.edaApi.domain.events;

import java.util.List;
import java.util.UUID;

import cortex.order.edaApi.infrastructure.notification.INotification;
import cortex.order.edaApi.domain.models.dtos.OrderItemSnapshot;

public record OrderCreatedDomainEvent(UUID orderId,
                                List<OrderItemSnapshot> items)
        implements INotification { }

