package cortex.order.edaApi.application.commands;

import java.util.List;
import org.springframework.stereotype.Component;

import cortex.order.edaApi.AppMapper;
import cortex.order.edaApi.domain.models.InventoryItem;
import cortex.order.edaApi.domain.models.Order;
import cortex.order.edaApi.domain.models.OrderItem;
import cortex.order.edaApi.domain.models.OrderStatus;
import cortex.order.edaApi.domain.models.enums.OrderStatusEnum;
import cortex.order.edaApi.dtos.OrderDto;
import cortex.order.edaApi.infrastructure.repositories.InventoryRepository;
import cortex.order.edaApi.infrastructure.repositories.OrderRepository;
import cortex.order.edaApi.infrastructure.repositories.OrderStatusRepository;
import cortex.order.edaApi.mediator.RequestHandler;
import jakarta.transaction.Transactional;

@Component
@Transactional
public class CreateOrderCommandHandler
        implements RequestHandler<CreateOrderCommand, OrderDto> {

    private final OrderRepository orderRepository;
    private final OrderStatusRepository statusRepository;
    private final InventoryRepository inventoryRepository;
    private final AppMapper mapper;

    public CreateOrderCommandHandler(
            OrderRepository orderRepository,
            OrderStatusRepository orderStatusRepository,
            InventoryRepository inventoryRepository,
            AppMapper mapper) {
        this.orderRepository = orderRepository;
        this.statusRepository = orderStatusRepository;
        this.inventoryRepository = inventoryRepository;
        this.mapper = mapper;
    }

    @Override
    public OrderDto handle(CreateOrderCommand command) {

        // Lookup OrderStatus entity by name
        OrderStatus status = statusRepository.findByName(OrderStatusEnum.CREATED.getDisplayName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid order status: " + OrderStatusEnum.CREATED.getDisplayName()));

        List<OrderItem> items = command.items().stream()
                .map(i -> 
                    {
                        InventoryItem inventoryItem = inventoryRepository
                                .findByProductName(i.productName())
                                .orElseThrow(() -> new IllegalArgumentException("Invalid order item: " + i.productName()));
                        return new OrderItem(
                                inventoryItem.getId(),
                                inventoryItem.getProductName(),
                                i.quantity(),
                                i.price().doubleValue());
                    })
                .toList();

        // Map command → domain
        Order order = new Order(command.customerName(), status, items);

        orderRepository.save(order);
        return mapper.OrderToDto(order);
    }
}
