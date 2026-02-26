package pro.elevateme.pizzadelight.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents the pizza aggregate persisted by JPA and validated at API boundaries.
 *
 * <p>ADR Summary: Decision: keep pizza as a mutable JPA entity for straightforward CRUD persistence; Approach:
 * map toppings as an eager element collection to keep reads simple for API clients.</p>
 *
 * <p>AI Prompt: "Discuss tradeoffs of using @ElementCollection(fetch = EAGER) for toppings in this model."</p>
 */
@Entity
public class Pizza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Pizza name is required")
    private String name;

    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "pizza_toppings", joinColumns = @JoinColumn(name = "pizza_id"))
    @Column(name = "topping")
    private List<String> toppings = new ArrayList<>();

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private BigDecimal price;

    /**
     * Required by JPA for entity instantiation.
     */
    public Pizza() {
    }

    /**
     * Constructs a pizza aggregate with defensive handling for nullable toppings.
     *
     * @param name        pizza display name
     * @param description pizza description text
     * @param toppings    topping list, defaults to empty when null
     * @param price       pizza sale price
     */
    public Pizza(String name, String description, List<String> toppings, BigDecimal price) {
        this.name = name;
        this.description = description;
        this.toppings = toppings != null ? toppings : new ArrayList<>();
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getToppings() {
        return toppings;
    }

    public void setToppings(List<String> toppings) {
        this.toppings = toppings;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * Compares entities by identifier equality.
     *
     * @param o compared object
     * @return {@code true} when identifiers match
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pizza pizza = (Pizza) o;
        return Objects.equals(id, pizza.id);
    }

    /**
     * Computes hash code using identifier.
     *
     * @return hash code for entity identity semantics
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    /**
     * Builds concise diagnostic representation.
     *
     * @return log-friendly pizza summary
     */
    @Override
    public String toString() {
        return "Pizza{id=" + id + ", name='" + name + "', price=" + price + "}";
    }
}
