package com.demo.observability

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.boot.runApplication

@SpringBootApplication
@EnableScheduling
class ObservabilityDemoApplication

fun main(args: Array<String>) {
	runApplication<ObservabilityDemoApplication>(*args)
}
