package cortex.order.edaApi.application.queries.tools;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import org.springframework.jdbc.core.RowMapper;

import cortex.order.edaApi.dtos.OrderItemDto;

public class OrderItemRowMapper implements RowMapper<OrderItemDto> {
    @Override
    public OrderItemDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new OrderItemDto(
                rs.getLong("item_id"),
                rs.getObject("inventory_item_id",UUID.class),
                rs.getString("product_name"),
                rs.getInt("quantity"),
                rs.getDouble("price")
        );
    }
}