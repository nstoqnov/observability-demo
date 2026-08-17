package com.demo.observability

import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Timer
import java.math.BigDecimal
import kotlin.random.Random
import org.springframework.stereotype.Service

data class PaymentResult(val status: String)

/**
 * Simulates processing a payment and records business metrics with Micrometer:
 *  - payments.processed{status}  (counter)  — throughput and success/decline split
 *  - payments.duration           (timer)    — latency, with a histogram for quantiles
 * These are exported to Prometheus at /actuator/prometheus.
 */
@Service
class PaymentService(registry: MeterRegistry) {

    private val success = Counter.builder("payments.processed").tag("status", "success").register(registry)
    private val declined = Counter.builder("payments.processed").tag("status", "declined").register(registry)
    private val timer = Timer.builder("payments.duration")
        .publishPercentileHistogram() // enables histogram_quantile() in Prometheus/Grafana
        .register(registry)

    fun process(amount: BigDecimal): PaymentResult = timer.recordCallable {
        Thread.sleep(Random.nextLong(20, 200)) // simulate variable processing latency
        if (Random.nextInt(100) < 15) {
            declined.increment()
            PaymentResult("DECLINED")
        } else {
            success.increment()
            PaymentResult("SUCCESS")
        }
    }!!
}
