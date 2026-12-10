package com.avvillas.infrastructure.security;

import com.avvillas.domain.feign.IGoogleAuthFeign;
import com.avvillas.domain.model.GoogleAuthDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class GoogleAuthProviderTest {
    private IGoogleAuthFeign google;
    private GoogleAuthProvider provider;

    @BeforeEach
    void setUp() {
        google = mock(IGoogleAuthFeign.class);
        provider = new GoogleAuthProvider(google);
    }

    @Test
    void rejectsMissingTokensWithoutContactingGoogle() {
        assertFalse(provider.validateToken(null));
        assertFalse(provider.validateToken(""));
        assertFalse(provider.validateToken("  "));
        verifyNoInteractions(google);
    }

    @Test
    void acceptsCurrentInstitutionalToken() {
        when(google.verifyAccessToken("valid"))
                .thenReturn(new GoogleAuthDto("usuario@unibague.edu.co", 3600, null, null));
        assertTrue(provider.validateToken("valid"));
    }

    @Test
    void rejectsGoogleErrorsEvenWithInstitutionalEmail() {
        when(google.verifyAccessToken("invalid"))
                .thenReturn(new GoogleAuthDto("usuario@unibague.edu.co", 3600, "invalid_token", null));
        assertFalse(provider.validateToken("invalid"));
    }

    @Test
    void rejectsMissingOrExpiredClaims() {
        GoogleAuthDto[] responses = {
                null,
                new GoogleAuthDto(),
                new GoogleAuthDto(null, 3600, null, null),
                new GoogleAuthDto("usuario@unibague.edu.co", null, null, null),
                new GoogleAuthDto("usuario@unibague.edu.co", 0, null, null),
                new GoogleAuthDto("usuario@unibague.edu.co", -1, null, null)
        };
        for (GoogleAuthDto response : responses) {
            when(google.verifyAccessToken("token")).thenReturn(response);
            assertFalse(provider.validateToken("token"));
        }
    }

    @Test
    void rejectsExternalAndSpoofedDomains() {
        for (String email : new String[]{"usuario@gmail.com", "usuario@unibague.edu.co.evil.com",
                "usuario@unibague.edu.co@evil.com", "usuario@sub.unibague.edu.co", ""}) {
            when(google.verifyAccessToken("token"))
                    .thenReturn(new GoogleAuthDto(email, 3600, null, null));
            assertFalse(provider.validateToken("token"), email);
        }
    }

    @Test
    void rejectsTokenWhenGoogleIsUnavailable() {
        when(google.verifyAccessToken("token")).thenThrow(new RuntimeException("unavailable"));
        assertFalse(provider.validateToken("token"));
    }
}
