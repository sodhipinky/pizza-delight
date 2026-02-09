package pro.elevateme.pizzadelight.service;

import org.springframework.stereotype.Service;
import pro.elevateme.pizzadelight.exception.PizzaNotFoundException;
import pro.elevateme.pizzadelight.model.Pizza;
import pro.elevateme.pizzadelight.repository.PizzaRepository;

import java.util.List;

@Service
public class PizzaService {

    private final PizzaRepository pizzaRepository;

    public PizzaService(PizzaRepository pizzaRepository) {
        this.pizzaRepository = pizzaRepository;
    }

    public Pizza createPizza(Pizza pizza) {
        return pizzaRepository.save(pizza);
    }

    public List<Pizza> getAllPizzas() {
        return pizzaRepository.findAll();
    }

    public Pizza getPizzaById(Long id) {
        return pizzaRepository.findById(id)
                .orElseThrow(() -> new PizzaNotFoundException(id));
    }

    public Pizza updatePizza(Long id, Pizza updatedPizza) {
        Pizza existing = getPizzaById(id);
        existing.setName(updatedPizza.getName());
        existing.setDescription(updatedPizza.getDescription());
        existing.setToppings(updatedPizza.getToppings());
        existing.setPrice(updatedPizza.getPrice());
        return pizzaRepository.save(existing);
    }

    public void deletePizza(Long id) {
        if (!pizzaRepository.existsById(id)) {
            throw new PizzaNotFoundException(id);
        }
        pizzaRepository.deleteById(id);
    }
}