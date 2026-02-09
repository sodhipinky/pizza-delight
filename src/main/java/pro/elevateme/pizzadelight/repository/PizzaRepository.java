package pro.elevateme.pizzadelight.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pro.elevateme.pizzadelight.model.Pizza;

public interface PizzaRepository extends JpaRepository<Pizza, Long> {
}