package cortex.order.edaApi.dtos;

import java.util.List;
import java.util.UUID;

public record OrderDto(UUID id, 
    String customerName, 
    double totalAmount,
    String status,
    List<OrderItemDto> items) {}

