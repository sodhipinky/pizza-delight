package pro.elevateme.pizzadelight.controller;

import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.stereotype.Controller;
import pro.elevateme.pizzadelight.model.Pizza;
import pro.elevateme.pizzadelight.service.PizzaSubscriptionEventPublisher;
import reactor.core.publisher.Flux;

/**
 * Exposes GraphQL subscription streams for pizza lifecycle events.
 *
 * <p>ADR Summary: Decision: support push-based event delivery for clients that need near real-time updates;
 * Approach: expose publisher-backed Reactor streams through GraphQL subscription mappings.</p>
 *
 * <p>AI Prompt: "Describe how Reactor Flux and GraphQL subscriptions work together in this controller."</p>
 */
@Controller
public class PizzaSubscriptionController {

    private final PizzaSubscriptionEventPublisher eventPublisher;

    /**
     * Creates a subscription controller with event publisher dependency.
     *
     * @param eventPublisher emits domain events to subscribers
     */
    public PizzaSubscriptionController(PizzaSubscriptionEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * Streams created pizza events.
     *
     * @return reactive stream of created pizzas
     */
    @SubscriptionMapping
    public Flux<Pizza> pizzaCreated() {
        return eventPublisher.pizzaCreatedStream();
    }

    /**
     * Streams updated pizza events.
     *
     * @return reactive stream of updated pizzas
     */
    @SubscriptionMapping
    public Flux<Pizza> pizzaUpdated() {
        return eventPublisher.pizzaUpdatedStream();
    }

    /**
     * Streams deleted pizza identifiers.
     *
     * @return reactive stream of deleted pizza ids
     */
    @SubscriptionMapping
    public Flux<Long> pizzaDeleted() {
        return eventPublisher.pizzaDeletedStream();
    }
}
