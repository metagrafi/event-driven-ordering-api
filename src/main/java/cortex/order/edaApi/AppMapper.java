package cortex.order.edaApi;

import org.mapstruct.Mapper;

import cortex.order.edaApi.domain.models.Order;
import cortex.order.edaApi.domain.models.OrderItem;
import cortex.order.edaApi.domain.models.OrderStatus;
import cortex.order.edaApi.dtos.OrderDto;
import cortex.order.edaApi.dtos.OrderItemDto;


@Mapper(componentModel = "spring")
public interface AppMapper  {

    default String mapStatus(OrderStatus status) {
        return status != null ? status.getName() : null;
    }
    OrderDto OrderToDto(Order order);
    OrderItemDto  OrderItemToDto(OrderItem item);
}