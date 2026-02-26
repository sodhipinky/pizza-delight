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

    /**
     * In-memory reactive event channels used by GraphQL subscriptions.
     * These three lines create three reactive event broadcasters (sinks)
     * Each for pizza creation, update, and deletion events.
     *
     * <p>Terminology in this declaration:</p>
     * <p>- Sink: an imperative entry point where application code pushes events into a reactive stream.</p>
     * <p>- Many: a sink variant that can emit many values over time (not just one).</p>
     * <p>- multicast(): delivers new events to current subscribers (no replay for late subscribers).</p>
     * <p>- onBackpressureBuffer(): buffers events when subscribers consume slower than producers emit.</p>
     *
     * <p>Channel mapping:</p>
     * <p>- pizzaCreatedSink emits created {@link Pizza} payloads.</p>
     * <p>- pizzaUpdatedSink emits updated {@link Pizza} payloads.</p>
     * <p>- pizzaDeletedSink emits deleted pizza IDs.</p>
     */
    private final Sinks.Many<Pizza> pizzaCreatedSink = Sinks.many().multicast().onBackpressureBuffer();
    private final Sinks.Many<Pizza> pizzaUpdatedSink = Sinks.many().multicast().onBackpressureBuffer();
    private final Sinks.Many<Long> pizzaDeletedSink = Sinks.many().multicast().onBackpressureBuffer();

    /**
     * Exposes stream of created pizza events.
     *
     * <p>Reactive model note:</p>
     * <p>- {@link Flux} is a Reactor publisher that can emit 0..N items asynchronously over time.</p>
     * <p>- {@code Flux<Pizza>} means each emitted item is a {@link Pizza}.</p>
     * <p>- {@code asFlux()} returns a read-only stream view of this sink for subscribers.</p>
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
     * <p>Service integration note: {@link PizzaService} calls this method after a successful create operation.</p>
     * <p>{@code tryEmitNext(...)} attempts a non-throwing emission into the sink and returns an
     * {@link reactor.core.publisher.Sinks.EmitResult} indicating whether emission succeeded.</p>
     *
     * @param pizza created pizza payload
     */
    public void publishPizzaCreated(Pizza pizza) {
        pizzaCreatedSink.tryEmitNext(pizza);
    }

    /**
     * Emits updated pizza event.
     *
     * <p>Service integration note: {@link PizzaService} calls this method after a successful update operation.</p>
     * <p>{@code tryEmitNext(...)} pushes the event to current subscribers through the sink-backed stream when
     * emission succeeds.</p>
     *
     * @param pizza updated pizza payload
     */
    public void publishPizzaUpdated(Pizza pizza) {
        pizzaUpdatedSink.tryEmitNext(pizza);
    }

    /**
     * Emits deleted pizza identifier event.
     *
     * <p>Service integration note: {@link PizzaService} calls this method after a successful delete operation.</p>
     * <p>Using {@code tryEmitNext(...)} keeps publication imperative and lightweight for this in-memory
     * subscription channel.</p>
     *
     * @param pizzaId deleted pizza identifier
     */
    public void publishPizzaDeleted(Long pizzaId) {
        pizzaDeletedSink.tryEmitNext(pizzaId);
    }
}
