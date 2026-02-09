package pro.elevateme.pizzadelight.exception;

import org.springframework.graphql.execution.ErrorType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class PizzaNotFoundException extends RuntimeException {

    public PizzaNotFoundException(Long id) {
        super("Pizza not found with id: " + id);
    }

    public ErrorType getGraphQlErrorType() {
        return ErrorType.NOT_FOUND;
    }
}
