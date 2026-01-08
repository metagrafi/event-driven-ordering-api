package cortex.order.edaApi.infrastructure;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

public abstract class BaseRepository<T> {

    protected final Class<T> entityClass;

    @PersistenceContext
    protected EntityManager em;

    protected BaseRepository(Class<T> entityClass, EntityManager em) {
        this.entityClass = entityClass;
        this.em = em;
    }

    // ---------- Basic CRUD ----------

    public Optional<T> findById(Object id) {
        return Optional.ofNullable(em.find(entityClass, id));
    }


    public void save(T entity) {
        if (!em.contains(entity)) {
            em.persist(entity);
        }
    }

    public T update(T entity) {
        return em.merge(entity);
    }

    public void delete(T entity) {
        em.remove(entity);
    }

    public List<T> findAll() {
        return em.createQuery("FROM " + entityClass.getSimpleName(), entityClass)
                 .getResultList();
    }

    // ---------- Flush Control ----------
    // Use only when services explicitly want it.
    public void flush() {
        em.flush();
    }
}
