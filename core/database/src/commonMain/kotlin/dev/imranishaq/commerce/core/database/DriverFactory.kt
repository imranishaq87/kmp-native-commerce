package dev.imranishaq.commerce.core.database

import app.cash.sqldelight.db.SqlDriver

expect class DriverFactory {
    fun createDriver(): SqlDriver
}

fun createDatabase(factory: DriverFactory): CommerceDatabase =
    CommerceDatabase(factory.createDriver())
