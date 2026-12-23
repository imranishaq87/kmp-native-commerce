package dev.imranishaq.commerce.bootstrap

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class FlowWatch<T : Any>(
    private val flow: Flow<T>,
) {
    private val scope = CoroutineScope(Dispatchers.Main)
    private var job: Job? = null

    fun start(onValue: (T) -> Unit) {
        if (job?.isActive == true) return
        job = scope.launch {
            flow.collect { onValue(it) }
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
    }
}
