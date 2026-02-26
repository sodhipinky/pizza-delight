package pro.elevateme.pizzadelight.exception;

import org.springframework.graphql.execution.ErrorType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Signals that a pizza resource was not found for the requested identifier.
 *
 * <p>ADR Summary: Decision: model missing-entity cases as a dedicated domain exception; Approach: use a single
 * runtime exception consumed by both REST and GraphQL error mappers.</p>
 *
 * <p>AI Prompt: "Trace where this exception is thrown and how each API surface converts it into client-facing errors."</p>
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class PizzaNotFoundException extends RuntimeException {

    /**
     * Builds an exception with an identifier-specific message.
     *
     * @param id missing pizza identifier
     */
    public PizzaNotFoundException(Long id) {
        super("Pizza not found with id: " + id);
    }

    /**
     * Exposes GraphQL error classification for explicit callers.
     *
     * @return GraphQL not-found error type
     */
    public ErrorType getGraphQlErrorType() {
        return ErrorType.NOT_FOUND;
    }
}
