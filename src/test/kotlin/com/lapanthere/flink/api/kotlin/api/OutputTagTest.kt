package com.lapanthere.flink.api.kotlin.api

import com.lapanthere.flink.api.kotlin.typeutils.DataClass
import com.lapanthere.flink.api.kotlin.typeutils.DataClassTypeInformation
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class OutputTagTest {
    @Test
    fun `creates output tag with Kotlin type information`() {
        val tag = OutputTag<DataClass>("data")

        assertEquals("data", tag.id)
        assertTrue(tag.typeInfo is DataClassTypeInformation<DataClass>)
    }
}
