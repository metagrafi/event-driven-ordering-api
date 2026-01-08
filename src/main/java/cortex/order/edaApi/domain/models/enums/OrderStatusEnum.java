package cortex.order.edaApi.domain.models.enums;


public enum OrderStatusEnum {
    CREATED(1, "Created"),
    PENDING(2, "Pending"),
    PROCESSING(3, "Processing"),
    SHIPPED(4, "Shipped"),
    DELIVERED(5, "Delivered"),
    CANCELLED(6, "Cancelled");

    private final int id;
    private final String displayName;

    OrderStatusEnum(int id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public int getId() { return id; }

    public String getDisplayName() { return displayName; }

    // Lookup by id
    public static OrderStatusEnum fromId(int id) {
        for (OrderStatusEnum status : values()) {
            if (status.id == id) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid id: " + id);
    }

    // Lookup by display name (case-insensitive)
    public static OrderStatusEnum fromDisplayName(String name) {
        for (OrderStatusEnum status : values()) {
            if (status.displayName.equalsIgnoreCase(name)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid name: " + name);
    }
}
