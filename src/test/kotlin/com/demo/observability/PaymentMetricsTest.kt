package com.demo.observability

import io.micrometer.core.instrument.MeterRegistry
import java.math.BigDecimal
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

/**
 * Verifies the instrumentation itself: processing payments records the business counter and timer
 * in the MeterRegistry. (The /actuator/prometheus exposure is Spring Boot's concern and is verified
 * by running the stack — see the README.)
 */
@SpringBootTest(properties = ["loadgen.enabled=false"])
class PaymentMetricsTest {

    @Autowired
    private lateinit var paymentService: PaymentService

    @Autowired
    private lateinit var registry: MeterRegistry

    @Test
    fun `records one counter increment per processed payment, split by outcome`() {
        val before = registry.find("payments.processed").counters().sumOf { it.count() }

        repeat(5) { paymentService.process(BigDecimal.TEN) }

        val after = registry.find("payments.processed").counters().sumOf { it.count() }
        assertEquals(5.0, after - before, "each payment increments a payments.processed counter")
    }

    @Test
    fun `records processing latency in the timer`() {
        val timer = registry.get("payments.duration").timer()
        val before = timer.count()

        repeat(3) { paymentService.process(BigDecimal.TEN) }

        assertEquals(3, timer.count() - before, "each payment records a payments.duration sample")
    }
}
