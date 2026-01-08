package cortex.order.edaApi.application.domainEventHandlers;

import cortex.order.edaApi.infrastructure.notification.INotificationHandler;
import cortex.order.edaApi.infrastructure.repositories.InventoryRepository;
import jakarta.transaction.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import cortex.order.edaApi.domain.events.OrderUpdatedDomainEvent;
import cortex.order.edaApi.domain.models.InventoryItem;
import cortex.order.edaApi.domain.models.dtos.OrderItemSnapshot;

@Component
@Transactional
public class OrderUpdatedDomainEventHandler
        implements INotificationHandler<OrderUpdatedDomainEvent> {

    private final InventoryRepository inventoryRepository;

    public OrderUpdatedDomainEventHandler(
            InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    public void handle(OrderUpdatedDomainEvent event) {

        Map<UUID, Integer> before = toQuantityMap(event.before());
        Map<UUID, Integer> after  = toQuantityMap(event.after());

        for (UUID inventoryItemId : union(before, after)) {

            int oldQty = before.getOrDefault(inventoryItemId, 0);
            int newQty = after.getOrDefault(inventoryItemId, 0);
            int delta  = newQty - oldQty;

            if (delta == 0) continue;

            InventoryItem item = inventoryRepository.findById(inventoryItemId)
                .orElseThrow(() ->
                    new IllegalStateException(
                        "Inventory item not found: " + inventoryItemId
                    )
                );

            // Positive delta  -> reserve more
            // Negative delta  -> restore stock
            item.reserve(delta);

        }
        inventoryRepository.flush();
    }

    private Map<UUID, Integer> toQuantityMap(List<OrderItemSnapshot> items) {
        return items.stream()
            .collect(Collectors.toMap(
                OrderItemSnapshot::inventoryItemId,
                OrderItemSnapshot::quantity
            ));
    }

    private static <T> Set<T> union(Map<T, ?> a, Map<T, ?> b) {
        Set<T> keys = new HashSet<>(a.keySet());
        keys.addAll(b.keySet());
        return keys;
    }
}
