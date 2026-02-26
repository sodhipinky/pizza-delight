package pro.elevateme.pizzadelight.exception;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

/**
 * Maps domain exceptions to GraphQL-compliant error payloads.
 *
 * <p>ADR Summary: Decision: normalize GraphQL not-found semantics at a single resolver boundary; Approach: resolve
 * {@link PizzaNotFoundException} to {@link ErrorType#NOT_FOUND} using Spring GraphQL error adapter.</p>
 *
 * <p>AI Prompt: "Why does this handler return null for non-domain exceptions, and what handles those errors?"</p>
 */
@Component
public class GraphqlExceptionHandler extends DataFetcherExceptionResolverAdapter {

    /**
     * Resolves known domain exceptions into one GraphQL error.
     *
     * @param ex  thrown exception
     * @param env GraphQL data fetching context
     * @return mapped GraphQL error for known exceptions, or {@code null} for default handling
     */
    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        if (ex instanceof PizzaNotFoundException) {
            return GraphqlErrorBuilder.newError(env)
                    .message(ex.getMessage())
                    .errorType(ErrorType.NOT_FOUND)
                    .build();
        }
        return null;
    }
}
