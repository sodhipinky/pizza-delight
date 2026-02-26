package pro.elevateme.pizzadelight.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pro.elevateme.pizzadelight.model.Pizza;

/**
 * Persistence gateway for pizza entities.
 *
 * <p>ADR Summary: Decision: use Spring Data repository abstraction for data access; Approach: extend
 * {@link JpaRepository} to inherit standard CRUD and query infrastructure.</p>
 *
 * <p>AI Prompt: "List inherited JpaRepository methods used by PizzaService and explain why custom queries are not needed yet."</p>
 */
public interface PizzaRepository extends JpaRepository<Pizza, Long> {
}
