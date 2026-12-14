package com.linx.billing.common
import io.micronaut.http.*
import io.micronaut.http.server.exceptions.ExceptionHandler
import jakarta.inject.Singleton
import java.time.Instant
import java.time.format.DateTimeParseException
class Forbidden : RuntimeException()
class Conflict : RuntimeException()
@Singleton class ApiErrors : ExceptionHandler<Exception, HttpResponse<Any>> {
 override fun handle(request: HttpRequest<*>, exception: Exception): HttpResponse<Any> {
  val status = when(exception) {
   is Forbidden -> HttpStatus.FORBIDDEN
   is Conflict -> HttpStatus.CONFLICT
   is DateTimeParseException, is IllegalArgumentException, is jakarta.validation.ConstraintViolationException -> HttpStatus.BAD_REQUEST
   else -> HttpStatus.INTERNAL_SERVER_ERROR
  }
  return HttpResponse.status<Any>(status).body(mapOf("status" to status.code, "errorCode" to status.name, "message" to status.reason, "timestamp" to Instant.now().toString(), "correlationId" to (request.getAttribute("correlationId", String::class.java).orElse("unavailable"))))
 }
}
