package com.linx.billing.common
import io.micronaut.http.*
import io.micronaut.http.annotation.*
import java.util.UUID
@ServerFilter("/**")
class PrivacyFilter {
 @RequestFilter fun request(request: HttpRequest<*>) { request.setAttribute("correlationId", UUID.randomUUID().toString()) }
 @ResponseFilter fun response(request: HttpRequest<*>, response: MutableHttpResponse<*>) {
  response.headers.set("Cache-Control", "no-store")
  response.headers.set("X-Content-Type-Options", "nosniff")
  response.headers.set("X-Frame-Options", "DENY")
  response.headers.set("X-Correlation-ID", request.getAttribute("correlationId", String::class.java).orElse("unavailable"))
 }
}
