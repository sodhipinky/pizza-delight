package pro.elevateme.pizzadelight.service;

import org.springframework.stereotype.Service;
import pro.elevateme.pizzadelight.model.Pizza;
import pro.elevateme.pizzadelight.repository.PizzaRepository;

import java.util.List;

@Service
public class PizzaService {
    PizzaRepository pizzaRepository;

    public PizzaService(PizzaRepository pizzaRepository) {
        this.pizzaRepository = pizzaRepository;
    }

    public Pizza save(Pizza pizza) {
        return pizzaRepository.save(pizza);
    }

    public List<Pizza> findAll() {
        return pizzaRepository.findAll();
    }

    public Pizza findById(Long id) {
        return pizzaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pizza not found"));
    }

    public void deleteById(Long id) {
        pizzaRepository.deleteById(id);
    }
}
