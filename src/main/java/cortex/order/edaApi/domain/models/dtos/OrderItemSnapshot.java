package cortex.order.edaApi.domain.models.dtos;

import java.util.UUID;

public record OrderItemSnapshot(UUID inventoryItemId, int quantity ) {
    
}
