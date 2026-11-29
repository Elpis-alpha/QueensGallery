package com.queensgallery.security

/**
 * The route needs the owner signed in (header `Authorization: Bearer <token>`). Enforced by [OwnerAuthInterceptor].
 * While her password is still the temporary one, only routes marked [allowTemporaryPassword] work.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class OwnerOnly(val allowTemporaryPassword: Boolean = false)
