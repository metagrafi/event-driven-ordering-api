package cortex.order.edaApi.application.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cortex.order.edaApi.application.commands.CreateOrderCommand;
import cortex.order.edaApi.application.commands.DeleteOrderCommand;
import cortex.order.edaApi.application.commands.UpdateOrderCommand;
import cortex.order.edaApi.application.commands.UpdateOrderCommandComponent;
import cortex.order.edaApi.application.queries.FilterOrdersQuery;
import cortex.order.edaApi.application.queries.OrderByIdQuery;
import cortex.order.edaApi.application.queries.ObjectPageResult;
import cortex.order.edaApi.dtos.OrderDto;
import cortex.order.edaApi.mediator.Mediator;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final Mediator mediator;

    public OrderController(Mediator mediator) {
        this.mediator = mediator;
    }

    @PreAuthorize("@group.check(authentication, {'mind'})")
    @PostMapping
    public ResponseEntity<OrderDto> create(@Valid @RequestBody CreateOrderCommand command) {
        OrderDto saved = mediator.send(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PreAuthorize("@group.check(authentication, {'mind'})")
    @PutMapping("/{id}")
    public ResponseEntity<OrderDto> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateOrderCommandComponent updatedOrderComponent) {
        var updatedOrderCommand = new UpdateOrderCommand(
                id,
                updatedOrderComponent.items());
        OrderDto saved = mediator.send(updatedOrderCommand);
        return ResponseEntity.ok(saved);
    }

    @PreAuthorize("@group.check(authentication, {'mind'})") 
    @DeleteMapping("/{id}")
    public ResponseEntity<OrderDto> delete(@PathVariable UUID id) {
        OrderDto orderDto = mediator.send(new DeleteOrderCommand(id));
            return ResponseEntity.ok(orderDto);
    }

     @PreAuthorize("@group.check(authentication, {'mind', 'mind-reader'})") 
    @GetMapping
    public ResponseEntity<ObjectPageResult<OrderDto>> getAll(
            @RequestParam(required = false) String customer,
            @RequestParam(required = false) Double minAmount,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        FilterOrdersQuery query = new FilterOrdersQuery(page, size, customer, minAmount);

        return ResponseEntity.ok(mediator.send(query));
    }

    @PreAuthorize("@group.check(authentication, {'mind', 'mind-reader'})") 
    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> get(@PathVariable UUID id) {
        return ResponseEntity.ok(mediator.send(new OrderByIdQuery(id)));
    }

}
