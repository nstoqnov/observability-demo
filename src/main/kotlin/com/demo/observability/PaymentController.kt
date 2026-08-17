package com.demo.observability

import java.math.BigDecimal
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class PaymentRequest(val amount: BigDecimal = BigDecimal.TEN)

@RestController
@RequestMapping("/api")
class PaymentController(private val paymentService: PaymentService) {

    @PostMapping("/payments")
    fun pay(@RequestBody request: PaymentRequest): PaymentResult = paymentService.process(request.amount)
}
