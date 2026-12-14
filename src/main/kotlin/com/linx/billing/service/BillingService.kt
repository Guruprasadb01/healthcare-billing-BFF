package com.linx.billing.service
import com.linx.billing.dto.*
import com.linx.billing.domain.BillingEngine
import com.linx.billing.repository.BillingRepository
import com.linx.billing.security.Authorization
import com.linx.billing.audit.Audit
import io.micronaut.security.authentication.Authentication
import jakarta.inject.Singleton
import java.util.UUID
@Singleton class BillingService(private val repository: BillingRepository, private val engine: BillingEngine, private val authorization: Authorization, private val audit: Audit) {
 fun quote(actor: Authentication, request: BillingRequest): Bill = audited(actor, "quote") {
  authorization.check(actor, request.patient.memberId, false)
  engine.calculate(request, repository.count(request.patient.memberId))
 }
 fun complete(actor: Authentication, request: BillingRequest, id: String): Bill = audited(actor, "complete") {
  authorization.check(actor, request.patient.memberId, true)
  repository.complete(request, UUID.fromString(id).toString()) { engine.calculate(request, it) }
 }
 private fun <T> audited(actor: Authentication, operation: String, action: () -> T): T {
  try { return action().also { audit.event(actor.name, operation, "success") } }
  catch (e: Exception) { audit.event(actor.name, operation, "failure"); throw e }
 }
}
