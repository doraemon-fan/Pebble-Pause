package com.pebblepause.app.core.domain

import org.junit.Assert.assertTrue
import org.junit.Test

class InsightsGeneratorTest {

    @Test
    fun insufficientSamplesReturnsNeutralPrompt() {
        val insights = InsightsGenerator.generate(emptyList())
        assertTrue(insights.first().contains("Log a few more"))
    }
}
