package cortex.order.edaApi.application.queries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import cortex.order.edaApi.application.queries.tools.OrderWithItemsExtractor;
import cortex.order.edaApi.dtos.OrderDto;
import cortex.order.edaApi.exceptions.BadRequestException;
import cortex.order.edaApi.mediator.RequestHandler;

@Component
public class FilterOrdersQueryHandler
        implements RequestHandler<FilterOrdersQuery, ObjectPageResult<OrderDto>> {

    private final JdbcTemplate jdbcTemplate;
    private final OrderWithItemsExtractor extractor;

    public FilterOrdersQueryHandler(
            JdbcTemplate jdbcTemplate,
            OrderWithItemsExtractor extractor) {
        this.jdbcTemplate = jdbcTemplate;
        this.extractor = extractor;
    }

    @Override
    public ObjectPageResult<OrderDto> handle(FilterOrdersQuery query) {

        if (query.page() < 0 || query.size() <= 0) {
            throw new BadRequestException("Invalid page or size");
        }

        // Build dynamic WHERE clause
        List<Object> params = new ArrayList<>();
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");

        if (query.customerName() != null && !query.customerName().isBlank()) {
            where.append(" AND o.customer_name ILIKE ? ");
            params.add("%" + query.customerName().trim() + "%");
        }

        if (query.minAmount() != null) {
            where.append(" AND o.total_amount >= ? ");
            params.add(query.minAmount());
        }

        // Get total count
        String countSql = "SELECT COUNT(*) FROM orders o " + where;
        long totalElements = jdbcTemplate.query(
                countSql,
                ps -> { // set parameters
                    for (int i = 0; i < params.size(); i++) {
                        ps.setObject(i + 1, params.get(i));
                    }
                },
                rs -> {
                    if (rs.next()) {
                        return rs.getLong(1);
                    } else {
                        return 0L;
                    }
                });

        if (totalElements == 0) {
            return new ObjectPageResult<>(Collections.emptyList(), 0, 0, query.page(), query.size());
        }

        // Get paginated data
        int offset = query.page() * query.size();
        params.add(query.size()); // LIMIT
        params.add(offset); // OFFSET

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
                """ + where + " ORDER BY o.id LIMIT ? OFFSET ?";

        List<OrderDto> orders = jdbcTemplate.query(sql, extractor, params.toArray());

        int totalPages = (int) Math.ceil((double) totalElements / query.size());

        return new ObjectPageResult<>(orders, totalElements, totalPages, query.page(), query.size());
    }
}
