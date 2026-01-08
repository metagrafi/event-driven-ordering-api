package cortex.order.edaApi.seedWork;

import java.util.UUID;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import cortex.order.edaApi.domain.models.InventoryItem;
import cortex.order.edaApi.infrastructure.repositories.InventoryRepository;
import jakarta.transaction.Transactional;

@Component
public class InventoryInitializer implements ApplicationRunner {

    private final InventoryRepository inventoryRepository;

    public InventoryInitializer(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        init();
    }

    private void init() {
        seed(UUID.fromString("11111111-1111-1111-1111-111111111111"),
                "Laptop",
                50);

        seed(UUID.fromString("22222222-2222-2222-2222-222222222222"),
                "Mouse",
                200);

        seed(UUID.fromString("33333333-3333-3333-3333-333333333333"),
                "24inch Monitor",
                200);

        seed(UUID.fromString("44444444-4444-4444-4444-444444444444"),
                "32inch Monitor",
                200);
    }

    private void seed(UUID id, String name, int qty) {
        inventoryRepository.findByProductName(name)
                .orElseGet(() -> {
                    InventoryItem item = new InventoryItem(id, name, qty);
                    inventoryRepository.add(item);
                    return item;
                });
    }

}
