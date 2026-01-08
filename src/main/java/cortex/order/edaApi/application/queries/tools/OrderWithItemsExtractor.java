package cortex.order.edaApi.application.queries.tools;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Component;

import cortex.order.edaApi.dtos.OrderDto;
import cortex.order.edaApi.dtos.OrderItemDto;
import cortex.order.edaApi.exceptions.NotFoundException;

@Component
public class OrderWithItemsExtractor implements ResultSetExtractor<List<OrderDto>> {

    private final OrderItemRowMapper orderItemRowMapper = new OrderItemRowMapper();

    @Override
    public List<OrderDto> extractData(ResultSet rs) throws SQLException {

        Map<UUID, OrderDto> map = new LinkedHashMap<>();

        while (rs.next()) {

            UUID orderId = rs.getObject("order_id", UUID.class);

            // Add order only once
            map.computeIfAbsent(orderId, id ->
                {
                    try {
                        return new OrderDto(
                                id,
                                rs.getString("customer_name"),
                                rs.getDouble("total_amount"),
                                rs.getString("status_name"),
                                new ArrayList<>()
                        );
                    } catch (SQLException e) {
                        throw new NotFoundException("Order " + orderId + " not found");
                    }
                }
            );

            // Add order item if exists
            Long itemId = rs.getLong("item_id");
            if (itemId != null) {
                OrderItemDto item = orderItemRowMapper.mapRow(rs, 0);
                map.get(orderId).items().add(item);
            }
        }

        return new ArrayList<>(map.values());
    }
}
