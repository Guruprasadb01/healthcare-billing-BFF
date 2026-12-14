package com.linx.billing.security
import io.micronaut.security.authentication.*
import io.micronaut.security.authentication.provider.HttpRequestAuthenticationProvider
import io.micronaut.http.HttpRequest
import io.micronaut.context.annotation.Value
import jakarta.inject.Singleton
import org.mindrot.jbcrypt.BCrypt
import java.time.Instant
@Singleton
class LocalAuthentication(
 @Value("\${billing.staff-password}") staffPassword: String,
 @Value("\${billing.patient-password}") patientPassword: String
) : HttpRequestAuthenticationProvider<Any> {
 private val staff = BCrypt.hashpw(staffPassword, BCrypt.gensalt(12))
 private val patient = BCrypt.hashpw(patientPassword, BCrypt.gensalt(12))
 private var window = Instant.now().epochSecond / 60
 private var attempts = 0
 @Synchronized private fun allowed(): Boolean {
  val now = Instant.now().epochSecond / 60
  if (now != window) { window = now; attempts = 0 }
  return ++attempts <= 30
 }
 override fun authenticate(requestContext: HttpRequest<Any>?, authRequest: AuthenticationRequest<String, String>): AuthenticationResponse {
  if (!allowed() || authRequest.secret.toByteArray().size > 72 || authRequest.identity.length > 100) return AuthenticationResponse.failure()
  val name = authRequest.identity
  val hash = if (name == "patientuser") patient else staff
  if (!BCrypt.checkpw(authRequest.secret, hash)) return AuthenticationResponse.failure()
  return when(name) {
   "billinguser" -> AuthenticationResponse.success(name, listOf("billing_staff"))
   "patientuser" -> AuthenticationResponse.success(name, listOf("patient"), mapOf("member_id" to "DEMO-003"))
   else -> AuthenticationResponse.failure()
  }
 }
}
