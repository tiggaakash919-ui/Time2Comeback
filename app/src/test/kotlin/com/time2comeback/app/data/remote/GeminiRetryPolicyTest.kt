package com.time2comeback.app.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiRetryPolicyTest {
    @Test
    fun retriesTransientServerAndRateLimitResponses() {
        listOf(408, 429, 500, 502, 503, 504).forEach { status ->
            assertTrue("Expected HTTP $status to be retryable", shouldRetryGeminiRequest(status))
        }
    }

    @Test
    fun doesNotRetryAuthenticationOrOtherClientErrors() {
        listOf(400, 401, 403, 404, 422).forEach { status ->
            assertFalse("Expected HTTP $status not to be retryable", shouldRetryGeminiRequest(status))
        }
    }

    @Test
    fun retryDelayUsesBoundedExponentialBackoff() {
        assertEquals(800L, geminiRetryDelayMillis(0))
        assertEquals(1_600L, geminiRetryDelayMillis(1))
        assertEquals(3_200L, geminiRetryDelayMillis(2))
        assertEquals(3_200L, geminiRetryDelayMillis(8))
    }
}
