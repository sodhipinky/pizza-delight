package pro.elevateme.pizzadelight.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pro.elevateme.pizzadelight.model.Pizza;

@Repository
public interface PizzaRepository extends JpaRepository<Pizza, Long> {
}
