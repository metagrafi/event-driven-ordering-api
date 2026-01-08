package cortex.order.edaApi.infrastructure.notification;

public interface INotificationHandler<T extends INotification> {

    void handle(T notification);
}