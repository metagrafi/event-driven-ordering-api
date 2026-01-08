package cortex.order.edaApi.mediator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.core.GenericTypeResolver;
import org.springframework.stereotype.Component;

@Component
public class SimpleMediator implements Mediator {

    private final Map<Class<?>, RequestHandler<?, ?>> handlers = new HashMap<>();

    public SimpleMediator(List<RequestHandler<?, ?>> handlerList) {
        for (RequestHandler<?, ?> handler : handlerList) {
            Class<?> cmdType = resolveCommandType(handler);
            handlers.put(cmdType, handler);
        }
    }

    @SuppressWarnings("unchecked")
    public <TResponse> TResponse send(Object command) {
        var handler = (RequestHandler<Request<?>, ?>) handlers.get(command.getClass());

        if (handler == null)
            throw new RuntimeException("No handler found for command: " + command.getClass());

        return (TResponse) handler.handle((Request<?>)command);
    }

    private static Class<?> resolveCommandType(RequestHandler<?, ?> handler) {
        Class<?>[] types = GenericTypeResolver.resolveTypeArguments(
                handler.getClass(),
                RequestHandler.class);
        if (types == null || types.length == 0) {
            throw new IllegalStateException("Cannot resolve command type for handler " + handler.getClass());
        }
        return types[0];
    }

}

