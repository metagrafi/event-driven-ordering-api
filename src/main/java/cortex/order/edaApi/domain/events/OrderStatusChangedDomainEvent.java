package cortex.order.edaApi.domain.events;

import java.util.UUID;

import cortex.order.edaApi.domain.models.OrderStatus;
import cortex.order.edaApi.infrastructure.notification.INotification;

public record OrderStatusChangedDomainEvent(UUID id,
            OrderStatus oldStatus, 
            OrderStatus newStatus) implements INotification{
}
