package cortex.order.edaApi.application.queries;

import java.util.List;

public record ObjectPageResult<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        int page,
        int size
) {}