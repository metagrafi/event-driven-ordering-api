package cortex.order.edaApi.application.queries;

import java.util.ArrayList;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import cortex.order.edaApi.dtos.OrderDto;
import cortex.order.edaApi.dtos.OrderItemDto;
import cortex.order.edaApi.exceptions.NotFoundException;
import cortex.order.edaApi.mediator.RequestHandler;

@Component
public class OrderByIdQueryHandler implements RequestHandler<OrderByIdQuery, OrderDto> {

    private final JdbcTemplate jdbcTemplate;

    public OrderByIdQueryHandler(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public OrderDto handle(OrderByIdQuery query) {

        String sql = """
                    SELECT
                        o.id                AS order_id,
                        o.customer_name,
                        o.total_amount,
                        s.name              AS status_name,

                        i.id                AS item_id,
                        i.inventory_item_id,
                        i.product_name,
                        i.quantity,
                        i.price
                    FROM orders o
                    JOIN order_statuses s ON o.status_id = s.id
                    LEFT JOIN order_items i ON o.id = i.order_id
                    WHERE o.id = ?
                """;

        return jdbcTemplate.query(sql, rs -> {

            if (!rs.next()) {
                throw new NotFoundException("Order " + query.id() + " not found");
            }

            UUID orderId = rs.getObject("order_id", UUID.class);

            OrderDto order = new OrderDto(
                    orderId,
                    rs.getString("customer_name"),
                    rs.getDouble("total_amount"),
                    rs.getString("status_name"),
                    new ArrayList<>());

            do {
                Long itemId = rs.getLong("item_id");
                if (!rs.wasNull()) {
                    order.items().add(
                            new OrderItemDto(
                                    itemId,
                                    rs.getObject("inventory_item_id", UUID.class),
                                    rs.getString("product_name"),
                                    rs.getInt("quantity"),
                                    rs.getDouble("price")));
                }
            } while (rs.next());

            return order;
        }, query.id());
    }

}
