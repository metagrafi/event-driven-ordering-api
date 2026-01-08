package cortex.order.edaApi.infrastructure.repositories;

import java.util.UUID;
import java.util.Optional;
import org.springframework.stereotype.Repository;

import cortex.order.edaApi.domain.models.Order;
import cortex.order.edaApi.infrastructure.BaseRepository;
import jakarta.persistence.EntityManager;

@Repository
public class OrderRepository extends BaseRepository<Order> {

    public OrderRepository(EntityManager em) {
        super(Order.class, em);
    }

    public Optional<Order> findById(UUID id) {
        return Optional.ofNullable(em.find(Order.class, id));
    }

}

