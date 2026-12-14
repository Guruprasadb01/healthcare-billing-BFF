package com.linx.billing
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import io.micronaut.http.client.HttpClient
import io.micronaut.http.client.annotation.Client
import io.micronaut.http.client.exceptions.HttpClientResponseException
import io.micronaut.http.HttpRequest
import io.micronaut.http.HttpStatus
import jakarta.inject.Inject
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
@MicronautTest(environments = ["dev"])
class HttpIntegrationTest {
 @Inject @field:Client("/") lateinit var client: HttpClient
 @Test fun healthAndProtectedRoute() {
  assertEquals(HttpStatus.OK, client.toBlocking().exchange<Any, Any>(HttpRequest.GET<Any>("/health")).status)
  val e = assertThrows(HttpClientResponseException::class.java) { client.toBlocking().exchange<Any, Any>(HttpRequest.POST("/api/v1/billing/quote", emptyMap<String,String>())) }
  assertEquals(HttpStatus.UNAUTHORIZED,e.status)
 }
}
