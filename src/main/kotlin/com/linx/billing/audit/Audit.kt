package com.linx.billing.audit
import jakarta.inject.Singleton
import org.slf4j.LoggerFactory
@Singleton class Audit {
 private val log = LoggerFactory.getLogger("security.audit")
 fun event(actor: String, operation: String, outcome: String) {
  log.info("actor={} operation={} outcome={}", actor, operation, outcome)
 }
}
