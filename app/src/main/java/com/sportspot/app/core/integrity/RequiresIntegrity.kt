package com.sportspot.app.core.integrity

/**
 * Marks an API call that the server only accepts from the genuine app (sign-up, sign-in, password
 * reset, bookings, reviews, new venues). [IntegrityInterceptor] attaches a Play Integrity token
 * bound to that exact request.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class RequiresIntegrity
