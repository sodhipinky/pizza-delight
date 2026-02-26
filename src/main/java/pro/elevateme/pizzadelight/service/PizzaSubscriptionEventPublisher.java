package pro.elevateme.pizzadelight.service;

import org.springframework.stereotype.Component;
import pro.elevateme.pizzadelight.model.Pizza;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

/**
 * Publishes pizza domain events to reactive streams consumed by GraphQL subscriptions.
 *
 * <p>ADR Summary: Decision: use in-memory reactive event channels for subscription fan-out; Approach: maintain
 * dedicated Reactor sinks per event type (created, updated, deleted).</p>
 *
 * <p>AI Prompt: "Evaluate reliability and scaling tradeoffs of using Reactor Sinks.Many as an in-memory event bus."</p>
 */
@Component
public class PizzaSubscriptionEventPublisher {

    private final Sinks.Many<Pizza> pizzaCreatedSink = Sinks.many().multicast().onBackpressureBuffer();
    private final Sinks.Many<Pizza> pizzaUpdatedSink = Sinks.many().multicast().onBackpressureBuffer();
    private final Sinks.Many<Long> pizzaDeletedSink = Sinks.many().multicast().onBackpressureBuffer();

    /**
     * Exposes stream of created pizza events.
     *
     * @return hot flux for created pizzas
     */
    public Flux<Pizza> pizzaCreatedStream() {
        return pizzaCreatedSink.asFlux();
    }

    /**
     * Exposes stream of updated pizza events.
     *
     * @return hot flux for updated pizzas
     */
    public Flux<Pizza> pizzaUpdatedStream() {
        return pizzaUpdatedSink.asFlux();
    }

    /**
     * Exposes stream of deleted pizza identifiers.
     *
     * @return hot flux for deleted ids
     */
    public Flux<Long> pizzaDeletedStream() {
        return pizzaDeletedSink.asFlux();
    }

    /**
     * Emits created pizza event.
     *
     * @param pizza created pizza payload
     */
    public void publishPizzaCreated(Pizza pizza) {
        pizzaCreatedSink.tryEmitNext(pizza);
    }

    /**
     * Emits updated pizza event.
     *
     * @param pizza updated pizza payload
     */
    public void publishPizzaUpdated(Pizza pizza) {
        pizzaUpdatedSink.tryEmitNext(pizza);
    }

    /**
     * Emits deleted pizza identifier event.
     *
     * @param pizzaId deleted pizza identifier
     */
    public void publishPizzaDeleted(Long pizzaId) {
        pizzaDeletedSink.tryEmitNext(pizzaId);
    }
}
