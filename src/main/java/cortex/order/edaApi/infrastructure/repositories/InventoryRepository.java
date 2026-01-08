package cortex.order.edaApi.infrastructure.repositories;


import jakarta.persistence.*;
import org.springframework.stereotype.Repository;

import cortex.order.edaApi.domain.models.InventoryItem;

import java.util.*;

// Intent-based repository
// If a repository exposes merge() or update(),
// the aggregate is no longer protected.

// That is why Inventory must not inherit BaseRepository

@Repository
public class InventoryRepository {

    @PersistenceContext
    private EntityManager em;

    public Optional<InventoryItem> findById(UUID id) {
        return Optional.ofNullable(em.find(InventoryItem.class, id));
    }

    public InventoryItem getRequired(UUID id) {
        return Optional.ofNullable(em.find(InventoryItem.class, id))
                .orElseThrow(() ->
                    new IllegalStateException("Inventory item not found: " + id));
    }

    public Optional<InventoryItem> findByProductName(String name) {
        return em.createQuery(
                "FROM InventoryItem i WHERE i.productName = :name",
                InventoryItem.class
        ).setParameter("name", name)
         .getResultStream()
         .findFirst();
    }

    public void add(InventoryItem item) {
        em.persist(item);
    }
    
    public void flush() {
        em.flush();
    }
    public List<InventoryItem> findAll() {
        return em.createQuery("FROM InventoryItem", InventoryItem.class)
                 .getResultList();
    }
}
