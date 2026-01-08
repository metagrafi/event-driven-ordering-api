package cortex.order.edaApi.domain.models;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import cortex.order.edaApi.infrastructure.notification.INotification;

public abstract class AggregateRoot {

    private final List<INotification> domainEvents = new ArrayList<>();

    protected void addDomainEvent(INotification event) {
        domainEvents.add(event);
    }

    public List<INotification> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public void clearEvents() {
        domainEvents.clear();
    }
}
