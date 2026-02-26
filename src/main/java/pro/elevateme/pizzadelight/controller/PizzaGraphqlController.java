package pro.elevateme.pizzadelight.controller;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import pro.elevateme.pizzadelight.model.Pizza;
import pro.elevateme.pizzadelight.service.PizzaService;

import java.math.BigDecimal;
import java.util.List;

/**
 * Exposes GraphQL query and mutation operations for pizza catalog management.
 *
 * <p>ADR Summary: Decision: support GraphQL for flexible client-driven reads and writes; Approach: map GraphQL
 * operations directly to service-layer methods with typed input records.</p>
 *
 * <p>AI Prompt: "Compare how this GraphQL controller shapes request payloads versus the REST controller."</p>
 */
@Controller
public class PizzaGraphqlController {

    private final PizzaService pizzaService;

    /**
     * Creates a controller with service-layer dependency.
     *
     * @param pizzaService orchestrates pizza domain operations
     */
    public PizzaGraphqlController(PizzaService pizzaService) {
        this.pizzaService = pizzaService;
    }

    /**
     * Resolves all pizzas.
     *
     * @return complete pizza collection
     */
    @QueryMapping
    public List<Pizza> allPizzas() {
        return pizzaService.getAllPizzas();
    }

    /**
     * Resolves a single pizza by identifier.
     *
     * @param id unique pizza identifier
     * @return resolved pizza
     */
    @QueryMapping
    public Pizza pizzaById(@Argument Long id) {
        return pizzaService.getPizzaById(id);
    }

    /**
     * Creates a pizza from GraphQL input.
     *
     * @param input mutation payload
     * @return persisted pizza
     */
    @MutationMapping
    public Pizza createPizza(@Argument CreatePizzaInput input) {
        Pizza pizza = new Pizza(
                input.name(),
                input.description(),
                input.toppings() != null ? input.toppings() : List.of(),
                BigDecimal.valueOf(input.price())
        );
        return pizzaService.createPizza(pizza);
    }

    /**
     * Updates a pizza by identifier from GraphQL input.
     *
     * @param id    target pizza identifier
     * @param input mutation payload
     * @return updated pizza
     */
    @MutationMapping
    public Pizza updatePizza(@Argument Long id, @Argument UpdatePizzaInput input) {
        Pizza pizza = new Pizza(
                input.name(),
                input.description(),
                input.toppings() != null ? input.toppings() : List.of(),
                BigDecimal.valueOf(input.price())
        );
        return pizzaService.updatePizza(id, pizza);
    }

    /**
     * Deletes a pizza by identifier.
     *
     * @param id target pizza identifier
     * @return always {@code true} when deletion flow completes without error
     */
    @MutationMapping
    public boolean deletePizza(@Argument Long id) {
        pizzaService.deletePizza(id);
        return true;
    }

    /**
     * Defines input contract for create mutation.
     */
    record CreatePizzaInput(String name, String description, List<String> toppings, double price) {
    }

    /**
     * Defines input contract for update mutation.
     */
    record UpdatePizzaInput(String name, String description, List<String> toppings, double price) {}
}
