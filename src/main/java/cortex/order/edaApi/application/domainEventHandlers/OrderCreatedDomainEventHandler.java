package cortex.order.edaApi.application.domainEventHandlers;

import org.springframework.stereotype.Component;

import cortex.order.edaApi.domain.events.OrderCreatedDomainEvent;
import cortex.order.edaApi.domain.models.InventoryItem;
import cortex.order.edaApi.domain.models.dtos.OrderItemSnapshot;
import cortex.order.edaApi.infrastructure.notification.INotificationHandler;
import cortex.order.edaApi.infrastructure.repositories.InventoryRepository;
import jakarta.transaction.Transactional;

@Component
@Transactional
public class OrderCreatedDomainEventHandler
        implements INotificationHandler<OrderCreatedDomainEvent> {

    private final InventoryRepository inventoryRepository;

    public OrderCreatedDomainEventHandler(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional  
    @Override
    public void handle(OrderCreatedDomainEvent event) {

        for (OrderItemSnapshot item : event.items()) {
            InventoryItem inventoryItem = inventoryRepository.getRequired(item.inventoryItemId());
            inventoryItem.reserve(item.quantity());  // decreases availableQuantity
        }
        inventoryRepository.flush();
    }
}
