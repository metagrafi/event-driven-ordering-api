package cortex.order.edaApi.seedWork;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import cortex.order.edaApi.domain.models.OrderStatus;
import cortex.order.edaApi.domain.models.enums.OrderStatusEnum;
import cortex.order.edaApi.infrastructure.repositories.OrderStatusRepository;

import java.util.Arrays;

@Component
public class OrderStatusInitializer implements ApplicationRunner  {

    private final OrderStatusRepository repository;

    public OrderStatusInitializer(OrderStatusRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception{
        seed();
    }

    private void seed(){
         Arrays.stream(OrderStatusEnum.values()).forEach(statusEnum -> {
            repository.findByName(statusEnum.getDisplayName())
                    .orElseGet(() -> repository.save(
                            OrderStatus.builder()
                                    .name(statusEnum.getDisplayName())
                                    .enumId(statusEnum.getId())
                                    .build()
                    ));
        });
    }
    
}
