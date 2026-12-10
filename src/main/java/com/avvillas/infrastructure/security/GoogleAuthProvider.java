package com.avvillas.infrastructure.security;

import com.avvillas.domain.feign.IGoogleAuthFeign;
import com.avvillas.domain.model.GoogleAuthDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Locale;

/**
 * Proveedor que verifica el token oauth2 de Google
 */
@ApplicationScoped
public class GoogleAuthProvider {

    /**
     * Api de Google
     */
    private final IGoogleAuthFeign googleAuthFeign;

    @Inject
    public GoogleAuthProvider(IGoogleAuthFeign googleAuthFeign) {
        this.googleAuthFeign = googleAuthFeign;
    }

    /**
     * Exige un token vigente validado por Google y un correo del dominio institucional.
     * @param token Token a validar
     * @return True si el token es valido, false de lo contrario
     */
    public boolean validateToken(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        try {
            GoogleAuthDto contentToken = googleAuthFeign.verifyAccessToken(token);
            return contentToken != null
                    && contentToken.getError() == null
                    && contentToken.getExpires_in() != null
                    && contentToken.getExpires_in() > 0
                    && contentToken.getEmail() != null
                    && contentToken.getEmail().toLowerCase(Locale.ROOT)
                            .matches("[^@\\s]+@unibague\\.edu\\.co");
        } catch (RuntimeException e) {
            // No se permite acceso si Google no puede verificar el token.
            return false;
        }
    }
}
