package com.avvillas.infrastructure.security;

import jakarta.ws.rs.NameBinding;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/** Requires a valid institutional Google access token. */
@NameBinding
@Retention(RUNTIME)
@Target({TYPE, METHOD})
public @interface GoogleAuthenticated {
}
