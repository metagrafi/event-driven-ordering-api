package cortex.order.edaApi.infrastructure.notification;

import java.util.List;

public final class DomainEventsWrapper {

    private final List<INotification> events;

    public DomainEventsWrapper(List<INotification> events) {
        this.events = List.copyOf(events);
    }

    public List<INotification> getEvents() {
        return events;
    }
}