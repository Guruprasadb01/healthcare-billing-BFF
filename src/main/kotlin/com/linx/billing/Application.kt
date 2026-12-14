package com.linx.billing

import io.micronaut.runtime.Micronaut
import java.security.SecureRandom
import java.util.Base64

fun main(args: Array<String>) {


    val environment = System.getenv("MICRONAUT_ENVIRONMENTS")
        ?.takeIf { it.isNotBlank() }
        ?: System.getProperty("micronaut.environments")
            ?.takeIf { it.isNotBlank() }
        ?: "dev"

    val environments = environment.split(",")
        .map { it.trim() }

    // Generate a temporary secret only for local development
    if (environments.all { it == "dev" } &&
        System.getenv("BILLING_JWT_SECRET").isNullOrBlank() &&
        System.getProperty("BILLING_JWT_SECRET").isNullOrBlank()
    ) {
        val bytes = ByteArray(64)
        SecureRandom().nextBytes(bytes)

        System.setProperty(
            "BILLING_JWT_SECRET",
            Base64.getEncoder().encodeToString(bytes)
        )
    }

    Micronaut.build()
        .args(*args)
        .environments(*environments.toTypedArray())
        .start()
}