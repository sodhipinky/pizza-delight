package pro.elevateme.pizzadelight.controller;

import org.springframework.web.bind.annotation.*;
import pro.elevateme.pizzadelight.model.Pizza;
import pro.elevateme.pizzadelight.service.PizzaService;

@RestController
@RequestMapping("/api/pizzas")
public class PizzaRestController {

    private final PizzaService pizzaService;

    public PizzaRestController(PizzaService pizzaService) {
        this.pizzaService = pizzaService;
    }

    @PostMapping("/create")
    public Pizza createPizza(@RequestBody Pizza pizza) {
        return pizzaService.save(pizza);
    }

    @GetMapping("/all")
    public Iterable<Pizza> getAllPizzas() {
        return pizzaService.findAll();
    }

    @GetMapping("/{id}")
    public Pizza getPizzaById(@PathVariable Long id) {
        return pizzaService.findById(id);
    }

    @DeleteMapping("/{id}")
    public void deletePizzaById(@PathVariable Long id) {
        pizzaService.deleteById(id);
    }
}