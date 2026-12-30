package com.enofex.taikai.kotlin.fixtures.compatibility

import com.enofex.taikai.kotlin.fixtures.compatibility.shaded.Shadow
import java.io.IOException

class GenericThrows {
    @Throws(Exception::class) fun generic() = Unit
    @Throws(RuntimeException::class) fun runtime() = Unit
}
class SpecificThrows {
    @Throws(IOException::class) fun specific() = Unit
}
enum class GoodEnum { FIRST, SECOND }
enum class BadEnum { wrong }
interface Service
interface IService
class KotlinUsesShaded(val dependency: Shadow)
class Payload
class SuspendingApi {
    suspend fun fetch(id: Long): Payload = Payload()
    suspend fun save(payload: Payload) = Unit
}
class LambdaApi {
    val initialized: (Payload) -> String = { it.toString() }
    fun parameter(): (Payload) -> String = { it.toString() }
    fun captured(): () -> String { val payload = Payload(); return { payload.toString() } }
    fun nested(): () -> () -> String { val payload = Payload(); return { { payload.toString() } } }
    fun suspending(): suspend (Payload) -> String = { it.toString() }
    fun reference(): (Payload) -> String = Payload::toString
    fun declared(payload: Payload) = payload.toString()
}
object UtilityRegistry { fun value() = "value" }
