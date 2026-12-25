package dev.imranishaq.commerce.core.database

import app.cash.sqldelight.Query
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Emits the current rows, then emits again after every committed write to the queried tables. */
fun <T : Any> Query<T>.observeList(): Flow<List<T>> = flow {
    val changes = Channel<Unit>(Channel.CONFLATED)
    val listener = Query.Listener { changes.trySend(Unit) }
    addListener(listener)
    try {
        emit(executeAsList())
        for (change in changes) emit(executeAsList())
    } finally {
        removeListener(listener)
    }
}
