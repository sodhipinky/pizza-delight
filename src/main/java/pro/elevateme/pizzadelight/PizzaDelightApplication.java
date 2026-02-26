package pro.elevateme.pizzadelight;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Boots the Pizza Delight service and initializes Spring-managed components.
 *
 * <p>ADR Summary: Decision: use a single Spring Boot bootstrap entrypoint; Approach: delegate startup to
 * {@link SpringApplication} for convention-based wiring.</p>
 *
 * <p>AI Prompt: "Explain how Spring Boot auto-configuration wires controllers, services, and repositories in this project."</p>
 */
@SpringBootApplication
public class PizzaDelightApplication {

    /**
     * Starts the runtime and activates dependency injection, web endpoints, and persistence infrastructure.
     *
     * @param args startup arguments provided by the host process
     */
    public static void main(String[] args) {
        SpringApplication.run(PizzaDelightApplication.class, args);
    }
}
