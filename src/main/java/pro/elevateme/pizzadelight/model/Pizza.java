package pro.elevateme.pizzadelight.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public record Pizza(
        @Id Long id,
        String name,
        String description,
        String[] toppings,
        double price
) {
    public Pizza {
    }
}
