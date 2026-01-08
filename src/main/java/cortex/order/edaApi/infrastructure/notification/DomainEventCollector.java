package cortex.order.edaApi.infrastructure.notification;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceUnit;

import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.event.service.spi.EventListenerRegistry;
import org.hibernate.event.spi.EventType;
import org.hibernate.event.spi.FlushEvent;
import org.hibernate.event.spi.FlushEventListener;

import org.springframework.stereotype.Component;

import cortex.order.edaApi.domain.models.AggregateRoot;

import java.util.ArrayList;
import java.util.List;

@Component
public class DomainEventCollector {

    @PersistenceUnit
    private EntityManagerFactory emf;

    private final NotificationDispatcher dispatcher;

    public DomainEventCollector(
            NotificationDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    @PostConstruct
    public void register() {

        SessionFactoryImplementor sessionFactoryImpl = emf.unwrap(SessionFactoryImplementor.class);
        EventListenerRegistry registry = sessionFactoryImpl
                .getServiceRegistry()
                .getService(EventListenerRegistry.class);

        registry.getEventListenerGroup(EventType.FLUSH)
                .appendListener((FlushEventListener) this::onFlush);
    }

    private void onFlush(FlushEvent event) {
        List<INotification> collected = new ArrayList<>();

        event.getSession()
                .getPersistenceContext()
                .getEntitiesByKey()
                .values()
                .forEach(entity -> {
                    if (entity instanceof AggregateRoot agg) {
                        collected.addAll(agg.getDomainEvents());
                        agg.clearEvents();
                    }
                });

        if (!collected.isEmpty()) {
            collected.forEach(dispatcher::dispatch);
        }

    }
}
