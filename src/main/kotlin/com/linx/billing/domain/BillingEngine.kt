package com.linx.billing.domain
import com.linx.billing.dto.*
import jakarta.inject.Singleton
import java.math.*
import java.time.*
@Singleton
class BillingEngine {
 fun calculate(request:BillingRequest, visits:Long, today:LocalDate=LocalDate.now()):Bill {
  val p=request.patient; val d=request.doctor
  require(listOf(p.firstName,p.lastName,p.pcn,p.memberId,d.firstName,d.lastName).all{it.isNotBlank() && it.length<=100}){"Required fields must be 1–100 characters"}
  require(p.bin.matches(Regex("[0-9]{6}"))){"BIN must have six digits"}
  require(d.npi.matches(Regex("[0-9]{10}"))){"NPI must have ten digits"}
  val dob=LocalDate.parse(p.dob); val start=LocalDate.parse(d.practiceStartDate)
  require(!dob.isAfter(today)&&!start.isAfter(today)){"Dates cannot be in the future"}
  require(visits>=0)
  val age=Period.between(dob,today).years; val exp=Period.between(start,today).years
  val fees=when(d.specialty){"ORTHO"->listOf(800,1000,1500);"CARDIO"->listOf(1000,1500,2000);else->throw IllegalArgumentException("Unsupported specialty")}
  val fee=fees[if(exp<20) 0 else if(exp<=30) 1 else 2].toBigDecimal().money()
  val percent=visits.coerceAtMost(10).toInt(); val discount=(fee*percent.toBigDecimal()/100.toBigDecimal()).money()
  val subtotal=fee-discount; val gst=(subtotal*BigDecimal("0.12")).money(); val total=subtotal+gst
  val insurance=(total*BigDecimal("0.90")).money()
  return Bill(age,exp,visits,fee,percent,discount,subtotal,gst,total,insurance,total-insurance)
 }
 private fun BigDecimal.money()=setScale(2,RoundingMode.HALF_UP)
}
