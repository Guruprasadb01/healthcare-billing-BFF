package com.linx.billing.dto

import io.micronaut.core.annotation.Introspected
import jakarta.validation.Valid
import jakarta.validation.constraints.*
import java.math.BigDecimal

@Introspected
data class Patient(
    @field:NotBlank @field:Size(max = 100) val firstName: String,
    @field:NotBlank @field:Size(max = 100) val lastName: String,
    @field:NotBlank @field:Size(max = 100) val dob: String,
    @field:Pattern(regexp = "[0-9]{6}") val bin: String,
    @field:NotBlank @field:Size(max = 100) val pcn: String,
    @field:NotBlank @field:Size(max = 100) val memberId: String
)

@Introspected
data class Doctor(
    @field:NotBlank @field:Size(max = 100) val firstName: String,
    @field:NotBlank @field:Size(max = 100) val lastName: String,
    @field:Pattern(regexp = "[0-9]{10}") val npi: String,
    @field:NotBlank @field:Size(max = 100) val specialty: String,
    @field:NotBlank @field:Size(max = 100) val practiceStartDate: String
)

@Introspected
data class BillingRequest(@field:Valid val patient: Patient, @field:Valid val doctor: Doctor)

@Introspected
data class Bill(
    val age: Int,
    val experience: Int,
    val priorVisits: Long,
    val fee: BigDecimal,
    val discountPercent: Int,
    val discount: BigDecimal,
    val subtotal: BigDecimal,
    val gst: BigDecimal,
    val total: BigDecimal,
    val insurance: BigDecimal,
    val copay: BigDecimal
)
