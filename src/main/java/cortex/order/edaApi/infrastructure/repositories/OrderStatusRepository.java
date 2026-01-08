package cortex.order.edaApi.infrastructure.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import cortex.order.edaApi.domain.models.OrderStatus;

import java.util.Optional;

public interface OrderStatusRepository extends JpaRepository<OrderStatus, Long> {
    Optional<OrderStatus> findByName(String name);
}

