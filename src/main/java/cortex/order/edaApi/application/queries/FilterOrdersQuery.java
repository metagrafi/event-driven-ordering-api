package cortex.order.edaApi.application.queries;

import cortex.order.edaApi.dtos.OrderDto;
import cortex.order.edaApi.mediator.Request;

public record FilterOrdersQuery(
        int page,
        int size,
        String customerName,  // optional, can be null or empty
        Double minAmount      // optional, can be null
) implements Request<ObjectPageResult<OrderDto>> {}
