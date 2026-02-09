package pro.elevateme.pizzadelight.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pro.elevateme.pizzadelight.exception.PizzaNotFoundException;
import pro.elevateme.pizzadelight.model.Pizza;
import pro.elevateme.pizzadelight.repository.PizzaRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PizzaServiceTest {

    @Mock
    private PizzaRepository pizzaRepository;

    @InjectMocks
    private PizzaService pizzaService;

    @Test
    void createPizza_savesAndReturnsPizza() {
        Pizza pizza = new Pizza("Margherita", "Classic cheese pizza",
                List.of("Mozzarella", "Basil"), new BigDecimal("9.99"));

        when(pizzaRepository.save(any(Pizza.class))).thenReturn(pizza);

        Pizza result = pizzaService.createPizza(pizza);

        assertEquals("Margherita", result.getName());
        verify(pizzaRepository).save(pizza);
    }

    @Test
    void getAllPizzas_returnsAllPizzas() {
        List<Pizza> pizzas = List.of(
                new Pizza("Margherita", "Classic", List.of("Mozzarella"), new BigDecimal("9.99")),
                new Pizza("Pepperoni", "Spicy", List.of("Pepperoni", "Mozzarella"), new BigDecimal("12.99"))
        );
        when(pizzaRepository.findAll()).thenReturn(pizzas);

        List<Pizza> result = pizzaService.getAllPizzas();

        assertEquals(2, result.size());
    }

    @Test
    void getPizzaById_whenExists_returnsPizza() {
        Pizza pizza = new Pizza("Margherita", "Classic", List.of("Mozzarella"), new BigDecimal("9.99"));
        pizza.setId(1L);
        when(pizzaRepository.findById(1L)).thenReturn(Optional.of(pizza));

        Pizza result = pizzaService.getPizzaById(1L);

        assertEquals("Margherita", result.getName());
    }

    @Test
    void getPizzaById_whenNotFound_throwsException() {
        when(pizzaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PizzaNotFoundException.class, () -> pizzaService.getPizzaById(99L));
    }

    @Test
    void updatePizza_updatesFieldsAndSaves() {
        Pizza existing = new Pizza("Margherita", "Classic", List.of("Mozzarella"), new BigDecimal("9.99"));
        existing.setId(1L);

        Pizza updated = new Pizza("Margherita Deluxe", "Premium cheese pizza",
                List.of("Mozzarella", "Parmesan", "Basil"), new BigDecimal("14.99"));

        when(pizzaRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(pizzaRepository.save(any(Pizza.class))).thenReturn(existing);

        Pizza result = pizzaService.updatePizza(1L, updated);

        assertEquals("Margherita Deluxe", result.getName());
        assertEquals(new BigDecimal("14.99"), result.getPrice());
        verify(pizzaRepository).save(existing);
    }

    @Test
    void deletePizza_whenExists_deletes() {
        when(pizzaRepository.existsById(1L)).thenReturn(true);

        pizzaService.deletePizza(1L);

        verify(pizzaRepository).deleteById(1L);
    }

    @Test
    void deletePizza_whenNotFound_throwsException() {
        when(pizzaRepository.existsById(99L)).thenReturn(false);

        assertThrows(PizzaNotFoundException.class, () -> pizzaService.deletePizza(99L));
        verify(pizzaRepository, never()).deleteById(any());
    }
}