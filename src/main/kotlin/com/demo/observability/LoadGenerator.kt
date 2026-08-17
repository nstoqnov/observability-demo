package com.demo.observability

import java.math.BigDecimal
import kotlin.random.Random
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

/**
 * Generates steady synthetic traffic so the Grafana dashboard shows live data out of the box.
 * Disabled in tests via loadgen.enabled=false.
 */
@Component
@ConditionalOnProperty(name = ["loadgen.enabled"], havingValue = "true", matchIfMissing = true)
class LoadGenerator(private val paymentService: PaymentService) {

    @Scheduled(fixedDelay = 400)
    fun tick() {
        paymentService.process(BigDecimal.valueOf(Random.nextLong(5, 500)))
    }
}
