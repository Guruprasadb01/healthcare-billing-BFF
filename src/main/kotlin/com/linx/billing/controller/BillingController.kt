package com.linx.billing.controller

import com.linx.billing.dto.*
import com.linx.billing.service.BillingService
import io.micronaut.http.annotation.*
import io.micronaut.security.annotation.Secured
import io.micronaut.security.authentication.Authentication
import io.micronaut.scheduling.TaskExecutors
import io.micronaut.scheduling.annotation.ExecuteOn
import io.micronaut.validation.Validated
import jakarta.validation.Valid

@Controller("/api/v1/billing")
@Secured("billing_staff", "patient")
@ExecuteOn(TaskExecutors.BLOCKING)
@Validated
open class BillingController(private val service: BillingService) {
    @Post("/quote")
    open fun quote(actor: Authentication, @Body @Valid request: BillingRequest): Bill = service.quote(actor, request)
    @Post("/complete/{id}")
    @Secured("billing_staff")
    open fun complete(actor: Authentication, @PathVariable id: String, @Body @Valid request: BillingRequest): Bill =
        service.complete(actor, request, id)
}
