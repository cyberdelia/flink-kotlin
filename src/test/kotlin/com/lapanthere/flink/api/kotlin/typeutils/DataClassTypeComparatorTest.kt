package com.lapanthere.flink.api.kotlin.typeutils

import org.apache.flink.api.common.ExecutionConfig
import org.apache.flink.api.common.operators.Keys.ExpressionKeys
import org.apache.flink.api.common.typeinfo.Types
import org.apache.flink.api.common.typeutils.ComparatorTestBase
import org.apache.flink.api.common.typeutils.CompositeType
import org.apache.flink.api.common.typeutils.TypeComparator
import org.apache.flink.api.common.typeutils.TypeSerializer
import org.apache.flink.api.common.typeutils.base.IntComparator
import org.apache.flink.api.common.typeutils.base.StringComparator
import org.apache.flink.api.java.typeutils.TypeExtractor
import org.apache.flink.types.NullKeyFieldException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.Arrays

internal class DataClassTypeComparatorTest : ComparatorTestBase<DataClass>() {
    private val type = TypeExtractor.getForClass(DataClass::class.java)

    override fun createComparator(ascending: Boolean): TypeComparator<DataClass> {
        require(type is CompositeType<DataClass>)
        val keys = ExpressionKeys(arrayOf("*"), type)
        val orders = BooleanArray(keys.numberOfKeyFields)
        Arrays.fill(orders, ascending)
        return type.createComparator(
            keys.computeLogicalKeyPositions(),
            orders,
            0,
            ExecutionConfig(),
        )
    }

    override fun createSerializer(): TypeSerializer<DataClass> = type.createSerializer(ExecutionConfig().serializerConfig)

    override fun getSortedTestData(): Array<DataClass> =
        arrayOf(
            DataClass("abc", 1, Nested("abc")),
            DataClass("def", 2, Nested("def")),
            DataClass("xyz", 3, Nested("xyz")),
        )

    @Test
    fun `hash compares the configured key positions`() {
        val stringComparator = StringComparator(true)
        val intComparator = IntComparator(true)
        val comparator =
            DataClassTypeComparator<Basic>(
                intArrayOf(1, 0),
                arrayOf(intComparator, stringComparator),
                arrayOf(
                    Types.INT.createSerializer(ExecutionConfig().serializerConfig),
                    Types.STRING.createSerializer(ExecutionConfig().serializerConfig),
                ),
            )

        val first = Basic("same", 1)
        val second = Basic("other", 1)
        val third = Basic("same", 2)
        val fourth = Basic("same", 1)

        assertEquals(comparator.hash(first), comparator.hash(fourth))
        assertTrue(comparator.compare(first, second) != 0)
        assertTrue(comparator.compare(first, third) != 0)
    }

    @Test
    fun `null key fields throw NullKeyFieldException`() {
        val intComparator = IntComparator(true)
        val comparator =
            DataClassTypeComparator<NullableKey>(
                intArrayOf(0),
                arrayOf(intComparator),
                arrayOf(Types.INT.createSerializer(ExecutionConfig().serializerConfig)),
            )

        assertThrows<NullKeyFieldException> { comparator.hash(NullableKey(null)) }
    }
}
