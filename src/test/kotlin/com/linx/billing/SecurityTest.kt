package com.linx.billing
import com.linx.billing.security.Authorization
import com.linx.billing.common.Forbidden
import io.micronaut.security.authentication.Authentication
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
class SecurityTest {
 @Test fun ownership() {
  val a = Authentication.build("patient", listOf("patient"), mapOf("member_id" to "A"))
  val policy = Authorization()
  policy.check(a,"A",false)
  assertThrows(Forbidden::class.java) { policy.check(a,"B",false) }
  assertThrows(Forbidden::class.java) { policy.check(a,"A",true) }
 }
}