package cortex.order.edaApi.application.domainEventHandlers;

import org.springframework.stereotype.Component;

import cortex.order.edaApi.domain.events.OrderStatusChangedDomainEvent;
import cortex.order.edaApi.infrastructure.notification.INotificationHandler;
import jakarta.transaction.Transactional;

@Component
@Transactional
public class ShippingWorkflowHandler 
    implements INotificationHandler<OrderStatusChangedDomainEvent>{

    @Override
    public void handle(OrderStatusChangedDomainEvent notification) {
          if (!notification.newStatus().getName().equals("SHIPPED")) {
            return;
        }

        // Call external system, enqueue message, etc.
        // NO domain logic here

    }
    
}
