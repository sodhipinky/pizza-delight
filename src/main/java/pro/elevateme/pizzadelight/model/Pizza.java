package pro.elevateme.pizzadelight.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.util.List;
import java.util.Objects;

@Entity
public final class Pizza {
    @Id
    private Long id;
    private String name;
    private String description;
    private List<String> toppings;
    private double price;

    public Pizza(Long id, String name, String description, List<String> toppings, double price) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.toppings = toppings;
        this.price = price;
    }

    public Pizza() {
        this(0L, "", "", List.of(), 0.0);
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

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Pizza) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.name, that.name) &&
                Objects.equals(this.description, that.description) &&
                Objects.equals(this.toppings, that.toppings) &&
                Double.doubleToLongBits(this.price) == Double.doubleToLongBits(that.price);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, description, toppings, price);
    }

    @Override
    public String toString() {
        return "Pizza[" +
                "id=" + id + ", " +
                "name=" + name + ", " +
                "description=" + description + ", " +
                "toppings=" + toppings + ", " +
                "price=" + price + ']';
    }

}
