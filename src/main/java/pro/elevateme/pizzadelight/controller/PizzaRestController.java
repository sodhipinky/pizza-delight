package pro.elevateme.pizzadelight.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pro.elevateme.pizzadelight.model.Pizza;
import pro.elevateme.pizzadelight.service.PizzaService;

import java.util.List;

/**
 * Provides HTTP CRUD endpoints for pizza resources.
 *
 * <p>ADR Summary: Decision: provide REST endpoints for predictable CRUD integration; Approach: keep transport
 * concerns in controller and delegate business behavior to the shared service layer.</p>
 *
 * <p>AI Prompt: "Explain how this controller keeps HTTP concerns separate from business logic."</p>
 */
@RestController
@RequestMapping("/api/pizzas")
public class PizzaRestController {

    private final PizzaService pizzaService;

    /**
     * Creates a controller with service dependency.
     *
     * @param pizzaService orchestrates pizza domain behavior
     */
    public PizzaRestController(PizzaService pizzaService) {
        this.pizzaService = pizzaService;
    }

    /**
     * Creates a pizza and returns HTTP 201.
     *
     * @param pizza validated request body
     * @return created pizza payload
     */
    @PostMapping
    public ResponseEntity<Pizza> createPizza(@Valid @RequestBody Pizza pizza) {
        Pizza created = pizzaService.createPizza(pizza);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Returns all pizzas.
     *
     * @return list payload with HTTP 200
     */
    @GetMapping
    public ResponseEntity<List<Pizza>> getAllPizzas() {
        return ResponseEntity.ok(pizzaService.getAllPizzas());
    }

    /**
     * Returns one pizza by identifier.
     *
     * @param id resource identifier
     * @return pizza payload with HTTP 200
     */
    @GetMapping("/{id}")
    public ResponseEntity<Pizza> getPizzaById(@PathVariable Long id) {
        return ResponseEntity.ok(pizzaService.getPizzaById(id));
    }

    /**
     * Updates a pizza by identifier.
     *
     * @param id    resource identifier
     * @param pizza validated replacement payload
     * @return updated pizza payload with HTTP 200
     */
    @PutMapping("/{id}")
    public ResponseEntity<Pizza> updatePizza(@PathVariable Long id,
                                             @Valid @RequestBody Pizza pizza) {
        return ResponseEntity.ok(pizzaService.updatePizza(id, pizza));
    }

    /**
     * Deletes a pizza by identifier.
     *
     * @param id resource identifier
     * @return empty response with HTTP 204
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePizza(@PathVariable Long id) {
        pizzaService.deletePizza(id);
        return ResponseEntity.noContent().build();
    }
}
