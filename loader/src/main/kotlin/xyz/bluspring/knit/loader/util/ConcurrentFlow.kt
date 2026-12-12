/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Knit Loader by KiltMC (see VENDORED.md). Licensed under the MIT licence (loader/LICENSE).
 */

package xyz.bluspring.knit.loader.util

import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore

// https://gist.github.com/bugaevc/dc63d3fbc735be7a86dc713c2384efc1, only what is used here

interface ConcurrentFlow<out T> {
    /**
     * Collect this concurrent flow, concurrently.
     *
     * The [block] will be invoked concurrently to collect the items.
     * There's no guarantee about ordering of the items.
     */
    suspend fun collect(block: suspend (T) -> Unit)
}

// Wraps a regular flow into a ConcurrentFlow.
private class ConcurrentFlowImpl<T>(
    private val flow: Flow<T>,
    private val concurrencyLevel: Int,
) : ConcurrentFlow<T> {
    override suspend fun collect(block: suspend (T) -> Unit) {
        val semaphore = Semaphore(concurrencyLevel)
        coroutineScope {
            flow.collect { value ->
                // Block further upstream flow collection
                // until a slot frees up.
                semaphore.acquire()
                // Once we have acquired the semaphore, do
                // not block the upstream any further.
                launch {
                    try {
                        block(value)
                    } finally {
                        semaphore.release()
                    }
                }
            }
        }
    }
}

/**
 * Turn this flow into a [ConcurrentFlow].
 *
 * The following operations like [filter], [ConcurrentFlow.collect],
 * will be run concurrently rather than sequentially.
 */
fun <T> Flow<T>.concurrent(
    concurrencyLevel: Int = 64,
): ConcurrentFlow<T> = ConcurrentFlowImpl(this, concurrencyLevel)

private class ConcurrentFilter<T>(
    private val upstream: ConcurrentFlow<T>,
    private val predicate: suspend (T) -> Boolean,
) : ConcurrentFlow<T> {
    override suspend fun collect(block: suspend (T) -> Unit) {
        upstream.collect { value ->
            if (predicate(value))
                block(value)
        }
    }
}

/**
 * Filter this concurrent flow, concurrently.
 *
 * The [predicate] block will be invoked to keep or drop each item,
 * concurrently.
 */
fun <T> ConcurrentFlow<T>.filter(
    predicate: suspend (T) -> Boolean,
): ConcurrentFlow<T> = ConcurrentFilter(this, predicate)
