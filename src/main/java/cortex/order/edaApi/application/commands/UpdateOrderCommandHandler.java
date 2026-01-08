package cortex.order.edaApi.application.commands;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import cortex.order.edaApi.AppMapper;
import cortex.order.edaApi.domain.models.InventoryItem;
import cortex.order.edaApi.domain.models.Order;
import cortex.order.edaApi.domain.models.OrderItem;
import cortex.order.edaApi.domain.models.OrderStatus;
import cortex.order.edaApi.dtos.OrderDto;
import cortex.order.edaApi.exceptions.NotFoundException;
import cortex.order.edaApi.infrastructure.repositories.InventoryRepository;
import cortex.order.edaApi.infrastructure.repositories.OrderRepository;
import cortex.order.edaApi.infrastructure.repositories.OrderStatusRepository;
import cortex.order.edaApi.mediator.RequestHandler;
import jakarta.transaction.Transactional;


@Component
@Transactional
public class UpdateOrderCommandHandler
        implements RequestHandler<UpdateOrderCommand, OrderDto> {

    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final AppMapper mapper;

    public UpdateOrderCommandHandler(
            OrderRepository orderRepository,
            OrderStatusRepository orderStatusRepository,
            InventoryRepository inventoryRepository,
            AppMapper mapper) {
        this.orderRepository = orderRepository;
        this.orderStatusRepository = orderStatusRepository;
        this.inventoryRepository = inventoryRepository;
        this.mapper = mapper;
    }

    @Override
    public OrderDto handle(UpdateOrderCommand command) {

        Order existing = orderRepository.findById(command.id())
                .orElseThrow(() -> 
                new NotFoundException("Order not found"));
        OrderStatus status = orderStatusRepository.findByName("Pending")
                        .orElseThrow(() -> new RuntimeException("Status not found"));
        existing.changeStatus(status);
        List<OrderItem> newItems = command.items().stream()
                .map(c -> {
                         InventoryItem inventoryItem = inventoryRepository
                                .findByProductName(c.productName())
                                .orElseThrow(() -> 
                                        new IllegalArgumentException("Invalid order item: " + c.productName()));

                    OrderItem item = new OrderItem(
                        inventoryItem.getId(),
                        inventoryItem.getProductName(), 
                        c.quantity(), 
                        c.price().doubleValue());
                    
                    return item;
                })
                .collect(Collectors.toCollection(ArrayList::new));

        existing.updateItems(newItems);
        
        orderRepository.save(existing);
        orderRepository.flush(); // make sure DB IDs are generated
        return mapper.OrderToDto(existing);
    }
}
