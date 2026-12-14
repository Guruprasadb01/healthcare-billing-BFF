package com.linx.billing.security
import io.micronaut.security.authentication.Authentication
import com.linx.billing.common.Forbidden
import jakarta.inject.Singleton
@Singleton class Authorization {
 fun check(actor: Authentication, member: String, write: Boolean) {
  if ("billing_staff" in actor.roles) return
  if (!write && "patient" in actor.roles && actor.attributes["member_id"] == member) return
  throw Forbidden()
 }
}
