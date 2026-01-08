package cortex.order.edaApi.dtos;

import java.util.UUID;

public record OrderItemDto(Long id,
    UUID inventoryItemId,
    String productName, 
    int quantity, 
    double price) {  }
