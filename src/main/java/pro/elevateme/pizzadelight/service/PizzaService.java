package pro.elevateme.pizzadelight.service;

import org.springframework.stereotype.Service;
import pro.elevateme.pizzadelight.exception.PizzaNotFoundException;
import pro.elevateme.pizzadelight.model.Pizza;
import pro.elevateme.pizzadelight.repository.PizzaRepository;

import java.util.List;

/**
 * Implements pizza use cases and coordinates persistence with domain event publication.
 *
 * <p>ADR Summary: Decision: centralize business rules in one service for REST and GraphQL parity; Approach:
 * execute repository writes first and publish subscription events only after successful persistence.</p>
 *
 * <p>AI Prompt: "Explain why event publishing happens in service methods and not in controllers."</p>
 */
@Service
public class PizzaService {

    private final PizzaRepository pizzaRepository;
    private final PizzaSubscriptionEventPublisher eventPublisher;

    /**
     * Creates a service instance with repository and event dependencies.
     *
     * @param pizzaRepository persistence gateway
     * @param eventPublisher  subscription event publisher
     */
    public PizzaService(PizzaRepository pizzaRepository, PizzaSubscriptionEventPublisher eventPublisher) {
        this.pizzaRepository = pizzaRepository;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Persists a new pizza and emits a created event.
     *
     * @param pizza request payload
     * @return persisted pizza with generated identifier
     */
    public Pizza createPizza(Pizza pizza) {
        Pizza created = pizzaRepository.save(pizza);
        eventPublisher.publishPizzaCreated(created);
        return created;
    }

    /**
     * Fetches all pizzas.
     *
     * @return full pizza list
     */
    public List<Pizza> getAllPizzas() {
        return pizzaRepository.findAll();
    }

    /**
     * Fetches a pizza by identifier.
     *
     * @param id pizza identifier
     * @return resolved pizza
     * @throws PizzaNotFoundException when no entity exists for the identifier
     */
    public Pizza getPizzaById(Long id) {
        return pizzaRepository.findById(id)
                .orElseThrow(() -> new PizzaNotFoundException(id));
    }

    /**
     * Updates mutable fields for an existing pizza and emits an updated event.
     *
     * @param id target identifier
     * @param updatedPizza replacement data
     * @return updated persisted pizza
     */
    public Pizza updatePizza(Long id, Pizza updatedPizza) {
        Pizza existing = getPizzaById(id);
        existing.setName(updatedPizza.getName());
        existing.setDescription(updatedPizza.getDescription());
        existing.setToppings(updatedPizza.getToppings());
        existing.setPrice(updatedPizza.getPrice());
        Pizza updated = pizzaRepository.save(existing);
        eventPublisher.publishPizzaUpdated(updated);
        return updated;
    }

    /**
     * Deletes a pizza and emits a deleted event with the identifier.
     *
     * @param id target identifier
     * @throws PizzaNotFoundException when no entity exists for the identifier
     */
    public void deletePizza(Long id) {
        if (!pizzaRepository.existsById(id)) {
            throw new PizzaNotFoundException(id);
        }
        pizzaRepository.deleteById(id);
        eventPublisher.publishPizzaDeleted(id);
    }
}
