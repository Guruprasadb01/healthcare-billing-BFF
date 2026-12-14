package com.linx.billing
import com.linx.billing.dto.*
import com.linx.billing.domain.BillingEngine
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.time.LocalDate
class BillingTest {
 private val today=LocalDate.parse("2026-12-13")
 private val request=BillingRequest(Patient("A","B","1990-01-01","123456","PCN","DEMO-003"),Doctor("C","D","1234567890","ORTHO","2000-01-01"))
 @Test fun discountBeforeTax(){val b=BillingEngine().calculate(request,3,today);assertEquals("30.00",b.discount.toString());assertEquals("116.40",b.gst.toString());assertEquals("1086.40",b.total.toString());assertEquals("977.76",b.insurance.toString());assertEquals("108.64",b.copay.toString())}
 @Test fun cap(){assertEquals(10,BillingEngine().calculate(request,14,today).discountPercent)}
 @Test fun boundaries(){for((years,fee) in listOf(19 to "800.00",20 to "1000.00",30 to "1000.00",31 to "1500.00")){assertEquals(fee,BillingEngine().calculate(request.copy(doctor=request.doctor.copy(practiceStartDate=today.minusYears(years.toLong()).toString())),0,today).fee.toString())}}
 @Test fun invalidDate(){assertThrows(IllegalArgumentException::class.java){BillingEngine().calculate(request.copy(patient=request.patient.copy(dob="2099-01-01")),0,today)}}
}
