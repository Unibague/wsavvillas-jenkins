package com.avvillas.infrastructure.security;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

/**
 * Valida el token en los recursos REST marcados con GoogleAuthenticated.
 */
@Provider
@GoogleAuthenticated
@Priority(Priorities.AUTHENTICATION)
@ApplicationScoped
public class HeaderValidationFilter implements ContainerRequestFilter {

    /**
     * Provider de google auth
     */
    @Inject
    GoogleAuthProvider googleAuthProvider;

    /**
     * Rechaza solicitudes sin un token institucional valido.
     * @param requestContext request context.
     */
    @Override
    public void filter(ContainerRequestContext requestContext) {
        String token = requestContext.getHeaderString("token-google");
        if (token == null || token.isBlank() || !googleAuthProvider.validateToken(token)) {
            requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                    .entity("No autorizado").build());
        }
    }
}
