package com.linx.billing
import com.linx.billing.dto.*
import com.linx.billing.domain.BillingEngine
import com.linx.billing.repository.InMemoryBillingRepository
import com.linx.billing.common.Conflict
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
class RepositoryTest {
 @Test fun replayAndConflict() {
  val repo = InMemoryBillingRepository()
  val r = BillingRequest(Patient("A","B","1990-01-01","123456","PCN","DEMO-003"),Doctor("C","D","1234567890","ORTHO","2000-01-01"))
  val engine = BillingEngine()
  val first = repo.complete(r,"id") { engine.calculate(r,it) }
  assertEquals(first,repo.complete(r,"id") { error("must not recalculate") })
  assertEquals(4L,repo.count("DEMO-003"))
  assertThrows(Conflict::class.java) { repo.complete(r.copy(patient=r.patient.copy(firstName="X")),"id") { engine.calculate(r,it) } }
 }
}