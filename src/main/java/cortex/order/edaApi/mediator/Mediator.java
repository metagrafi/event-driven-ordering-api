package cortex.order.edaApi.mediator;

public interface Mediator {
    <TResponse> TResponse send(Object command);
}

