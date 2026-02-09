package pro.elevateme.pizzadelight.controller;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pro.elevateme.pizzadelight.exception.PizzaNotFoundException;
import pro.elevateme.pizzadelight.model.Pizza;
import pro.elevateme.pizzadelight.service.PizzaService;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PizzaRestController.class)
class PizzaRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PizzaService pizzaService;

    @Test
    void createPizza_returns201WithCreatedPizza() throws Exception {
        Pizza pizza = new Pizza("Margherita", "Classic cheese pizza",
                List.of("Mozzarella", "Basil"), new BigDecimal("9.99"));
        pizza.setId(1L);

        when(pizzaService.createPizza(any(Pizza.class))).thenReturn(pizza);

        mockMvc.perform(post("/api/pizzas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pizza)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Margherita")))
                .andExpect(jsonPath("$.price", is(9.99)));
    }

    @Test
    void createPizza_withBlankName_returns400() throws Exception {
        Pizza pizza = new Pizza("", "No name", List.of(), new BigDecimal("9.99"));

        mockMvc.perform(post("/api/pizzas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pizza)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createPizza_withNegativePrice_returns400() throws Exception {
        Pizza pizza = new Pizza("Bad Pizza", "Negative price", List.of(), new BigDecimal("-5.00"));

        mockMvc.perform(post("/api/pizzas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pizza)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllPizzas_returnsList() throws Exception {
        List<Pizza> pizzas = List.of(
                new Pizza("Margherita", "Classic", List.of("Mozzarella"), new BigDecimal("9.99")),
                new Pizza("Pepperoni", "Spicy", List.of("Pepperoni"), new BigDecimal("12.99"))
        );
        when(pizzaService.getAllPizzas()).thenReturn(pizzas);

        mockMvc.perform(get("/api/pizzas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Margherita")));
    }

    @Test
    void getPizzaById_whenExists_returnsPizza() throws Exception {
        Pizza pizza = new Pizza("Margherita", "Classic", List.of("Mozzarella"), new BigDecimal("9.99"));
        pizza.setId(1L);
        when(pizzaService.getPizzaById(1L)).thenReturn(pizza);

        mockMvc.perform(get("/api/pizzas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Margherita")));
    }

    @Test
    void getPizzaById_whenNotFound_returns404() throws Exception {
        when(pizzaService.getPizzaById(99L)).thenThrow(new PizzaNotFoundException(99L));

        mockMvc.perform(get("/api/pizzas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updatePizza_returns200WithUpdatedPizza() throws Exception {
        Pizza updated = new Pizza("Margherita Deluxe", "Premium", List.of("Mozzarella", "Parmesan"), new BigDecimal("14.99"));
        updated.setId(1L);
        when(pizzaService.updatePizza(eq(1L), any(Pizza.class))).thenReturn(updated);

        mockMvc.perform(put("/api/pizzas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Margherita Deluxe")))
                .andExpect(jsonPath("$.price", is(14.99)));
    }

    @Test
    void deletePizza_returns204() throws Exception {
        doNothing().when(pizzaService).deletePizza(1L);

        mockMvc.perform(delete("/api/pizzas/1"))
                .andExpect(status().isNoContent());
    }
}