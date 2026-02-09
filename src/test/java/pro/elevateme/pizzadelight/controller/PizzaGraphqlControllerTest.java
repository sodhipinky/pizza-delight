package pro.elevateme.pizzadelight.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.GraphQlTest;
import org.springframework.context.annotation.Import;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import pro.elevateme.pizzadelight.exception.GraphqlExceptionHandler;
import pro.elevateme.pizzadelight.exception.PizzaNotFoundException;
import pro.elevateme.pizzadelight.model.Pizza;
import pro.elevateme.pizzadelight.service.PizzaService;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@GraphQlTest(PizzaGraphqlController.class)
@Import(GraphqlExceptionHandler.class)
class PizzaGraphqlControllerTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @MockitoBean
    private PizzaService pizzaService;

    @Test
    void allPizzas_returnsAllPizzas() {
        List<Pizza> pizzas = List.of(
                makePizza(1L, "Margherita", new BigDecimal("299.00")),
                makePizza(2L, "Pepperoni Feast", new BigDecimal("449.00"))
        );
        when(pizzaService.getAllPizzas()).thenReturn(pizzas);

        graphQlTester.document("""
                    query {
                        allPizzas {
                            id
                            name
                            price
                        }
                    }
                """)
                .execute()
                .path("allPizzas")
                .entityList(Pizza.class)
                .hasSize(2);
    }

    @Test
    void allPizzas_requestOnlyNamesAndPrices() {
        List<Pizza> pizzas = List.of(
                makePizza(1L, "Margherita", new BigDecimal("299.00")),
                makePizza(2L, "Pepperoni Feast", new BigDecimal("449.00"))
        );
        when(pizzaService.getAllPizzas()).thenReturn(pizzas);

        graphQlTester.document("""
                    query {
                        allPizzas {
                            name
                            price
                        }
                    }
                """)
                .execute()
                .path("allPizzas[0].name").entity(String.class).isEqualTo("Margherita")
                .path("allPizzas[0].price").entity(Double.class).isEqualTo(299.00);
    }

    @Test
    void pizzaById_whenExists_returnsPizza() {
        Pizza pizza = makePizza(1L, "Margherita", new BigDecimal("299.00"));
        when(pizzaService.getPizzaById(1L)).thenReturn(pizza);

        graphQlTester.document("""
                    query {
                        pizzaById(id: 1) {
                            id
                            name
                            toppings
                            price
                        }
                    }
                """)
                .execute()
                .path("pizzaById.name").entity(String.class).isEqualTo("Margherita")
                .path("pizzaById.toppings").entityList(String.class).hasSize(3);
    }

    @Test
    void pizzaById_whenNotFound_returnsError() {
        when(pizzaService.getPizzaById(99L)).thenThrow(new PizzaNotFoundException(99L));

        graphQlTester.document("""
                    query {
                        pizzaById(id: 99) {
                            id
                            name
                        }
                    }
                """)
                .execute()
                .errors()
                .expect(error -> error.getMessage().contains("Pizza not found with id: 99"));
    }

    @Test
    void createPizza_returnsCreatedPizza() {
        Pizza pizza = makePizza(1L, "Farmhouse", new BigDecimal("399.00"));
        when(pizzaService.createPizza(any(Pizza.class))).thenReturn(pizza);

        graphQlTester.document("""
                    mutation {
                        createPizza(input: {
                            name: "Farmhouse"
                            description: "Garden-fresh veggies"
                            toppings: ["Capsicum", "Onion", "Mushroom"]
                            price: 399.00
                        }) {
                            id
                            name
                            price
                        }
                    }
                """)
                .execute()
                .path("createPizza.name").entity(String.class).isEqualTo("Farmhouse")
                .path("createPizza.id").entity(String.class).isEqualTo("1");
    }

    @Test
    void updatePizza_returnsUpdatedPizza() {
        Pizza updated = makePizza(1L, "Margherita Deluxe", new BigDecimal("349.00"));
        when(pizzaService.updatePizza(eq(1L), any(Pizza.class))).thenReturn(updated);

        graphQlTester.document("""
                    mutation {
                        updatePizza(id: 1, input: {
                            name: "Margherita Deluxe"
                            description: "Premium cheese"
                            toppings: ["Mozzarella", "Parmesan", "Basil"]
                            price: 349.00
                        }) {
                            name
                            price
                        }
                    }
                """)
                .execute()
                .path("updatePizza.name").entity(String.class).isEqualTo("Margherita Deluxe")
                .path("updatePizza.price").entity(Double.class).isEqualTo(349.00);
    }

    @Test
    void deletePizza_returnsTrue() {
        doNothing().when(pizzaService).deletePizza(1L);

        graphQlTester.document("""
                    mutation {
                        deletePizza(id: 1)
                    }
                """)
                .execute()
                .path("deletePizza").entity(Boolean.class).isEqualTo(true);
    }

    private Pizza makePizza(Long id, String name, BigDecimal price) {
        Pizza pizza = new Pizza(name, "Test description",
                List.of("Mozzarella", "Basil", "Tomato Sauce"), price);
        pizza.setId(id);
        return pizza;
    }
}
