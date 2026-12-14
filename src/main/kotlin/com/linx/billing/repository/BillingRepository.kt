package com.linx.billing.repository

import com.linx.billing.dto.*
import com.linx.billing.common.Conflict
import jakarta.inject.Singleton

interface BillingRepository {
    fun count(member: String): Long
    fun complete(request: BillingRequest, id: String, calculate: (Long) -> Bill): Bill
}

@Singleton
class InMemoryBillingRepository : BillingRepository {
    private val history = mutableMapOf("DEMO-003" to 3L, "DEMO-014" to 14L)
    private val patients = mutableMapOf<String, Patient>()
    private val completed = mutableMapOf<String, Pair<BillingRequest, Bill>>()
    @Synchronized
    override fun count(member: String) = history[member] ?: 0L
    @Synchronized
    override fun complete(request: BillingRequest, id: String, calculate: (Long) -> Bill): Bill {
        completed[id]?.let { if (it.first != request) throw Conflict(); return it.second }
        val member = request.patient.memberId
        val bill = calculate(count(member))
        patients[member] = request.patient
        history[member] = count(member) + 1
        completed[id] = request to bill
        return bill
    }
}
