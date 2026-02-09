package pro.elevateme.pizzadelight.controller;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import pro.elevateme.pizzadelight.model.Pizza;
import pro.elevateme.pizzadelight.service.PizzaService;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class PizzaGraphqlController {

    private final PizzaService pizzaService;

    public PizzaGraphqlController(PizzaService pizzaService) {
        this.pizzaService = pizzaService;
    }

    @QueryMapping
    public List<Pizza> allPizzas() {
        return pizzaService.getAllPizzas();
    }

    @QueryMapping
    public Pizza pizzaById(@Argument Long id) {
        return pizzaService.getPizzaById(id);
    }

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

    @MutationMapping
    public boolean deletePizza(@Argument Long id) {
        pizzaService.deletePizza(id);
        return true;
    }

    record CreatePizzaInput(String name, String description, List<String> toppings, double price) {}
    record UpdatePizzaInput(String name, String description, List<String> toppings, double price) {}
}
