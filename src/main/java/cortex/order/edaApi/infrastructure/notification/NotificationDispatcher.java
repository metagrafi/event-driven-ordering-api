package cortex.order.edaApi.infrastructure.notification;

import org.springframework.stereotype.Component;

import org.springframework.aop.support.AopUtils;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.Executor;

@Component
public class NotificationDispatcher {

    private final Executor executor;
    private final Map<Class<? extends INotification>,
            List<INotificationHandler<?>>> handlerMap = new HashMap<>();

    public NotificationDispatcher(
        List<INotificationHandler<?>> handlers,
    Executor executor) {
        this.executor = executor;
        for (INotificationHandler<?> handler : handlers) {
            Class<?> targetClass = AopUtils.getTargetClass(handler);

            for (Type type : targetClass.getGenericInterfaces()) {
                if (type instanceof ParameterizedType pt &&
                    pt.getRawType() == INotificationHandler.class) {

                    @SuppressWarnings("unchecked")
                    Class<? extends INotification> eventType =
                            (Class<? extends INotification>) pt.getActualTypeArguments()[0];

                    handlerMap
                        .computeIfAbsent(eventType, k -> new ArrayList<>())
                        .add(handler);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private <T extends INotification>
    void invoke(INotificationHandler<?> handler, T event) {
        ((INotificationHandler<T>) handler).handle(event);
    }

    public void dispatch(INotification notification) {
        List<INotificationHandler<?>> handlers =
                handlerMap.get(notification.getClass());

        if (handlers == null) return;

        for (INotificationHandler<?> handler : handlers) {
             executor.execute(() -> invoke(handler, notification));
        }
    }
}

