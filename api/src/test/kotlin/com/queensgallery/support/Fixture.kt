package com.queensgallery.support

import org.mockito.Mockito.mock

/** Every constructor dependency is a Mockito mock, except those supplied in [real]. */
class Fixture<T>(type: Class<T>, real: List<Any> = emptyList()) {
    private val constructor = type.declaredConstructors.single { !it.isSynthetic }
    private val mocks = constructor.parameterTypes.associateWith { t -> real.firstOrNull { t.isInstance(it) } ?: mock(t) }
    val service: T = type.cast(constructor.newInstance(*constructor.parameterTypes.map { mocks[it] }.toTypedArray()))
    fun <D> dependency(type: Class<D>): D = type.cast(mocks.getValue(type))
}
