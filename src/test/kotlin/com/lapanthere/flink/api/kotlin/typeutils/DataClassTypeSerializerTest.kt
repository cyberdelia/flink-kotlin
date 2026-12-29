package com.lapanthere.flink.api.kotlin.typeutils

import org.apache.flink.api.common.ExecutionConfig
import org.apache.flink.api.common.typeinfo.TypeInformation
import org.apache.flink.api.common.typeutils.SerializerTestBase
import org.apache.flink.api.common.typeutils.TypeSerializer
import org.apache.flink.api.common.typeutils.base.IntSerializer
import org.apache.flink.api.common.typeutils.base.StringSerializer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

internal abstract class AbstractDataClassTypeSerializerTest<T : Any> : SerializerTestBase<T>() {
    protected abstract val typeInformation: TypeInformation<T>

    override fun createSerializer(): TypeSerializer<T> = typeInformation.createSerializer(ExecutionConfig().serializerConfig)

    override fun getLength(): Int = -1

    override fun getTypeClass(): Class<T> = typeInformation.typeClass
}

internal class DataClassTypeSerializerTest : AbstractDataClassTypeSerializerTest<DataClass>() {
    override val typeInformation: TypeInformation<DataClass> = createTypeInformation()

    override fun getTestData(): Array<DataClass> =
        arrayOf(
            DataClass("string", 1, Nested("string")),
            DataClass("string", 123, Nested("123")),
        )
}

internal class ParameterizedTypeSerializerTest : AbstractDataClassTypeSerializerTest<ParameterizedClass<Int>>() {
    override val typeInformation: TypeInformation<ParameterizedClass<Int>> = createTypeInformation()

    override fun getTestData(): Array<ParameterizedClass<Int>> =
        arrayOf(
            ParameterizedClass("string", 1),
            ParameterizedClass("string", 4),
        )
}

internal class OrderTypeSerializerTest : AbstractDataClassTypeSerializerTest<Order>() {
    override val typeInformation: TypeInformation<Order> = createTypeInformation()

    override fun getTestData(): Array<Order> =
        arrayOf(
            Order(Purchase(2.0), Purchase(1.0)),
            Order(Purchase(20.0), Purchase(15.0)),
        )
}

internal class PairTypeSerializerTest : AbstractDataClassTypeSerializerTest<Pair<String, Int>>() {
    override val typeInformation: TypeInformation<Pair<String, Int>> = createTypeInformation()

    override fun getTestData(): Array<Pair<String, Int>> =
        arrayOf(
            Pair("Hello", 1),
            Pair("World", 2),
        )
}

internal class TripleTypeSerializerTest : AbstractDataClassTypeSerializerTest<Triple<String, String, Int>>() {
    override val typeInformation: TypeInformation<Triple<String, String, Int>> = createTypeInformation()

    override fun getTestData(): Array<Triple<String, String, Int>> =
        arrayOf(
            Triple("Hello", "World", 1),
            Triple("Super", "Mario", 2),
        )
}

internal class SetTypeSerializerTest : AbstractDataClassTypeSerializerTest<Set<String>>() {
    override val typeInformation: TypeInformation<Set<String>> = createTypeInformation()

    override fun getTestData(): Array<Set<String>> =
        arrayOf(
            setOf("Hello", "World"),
        )
}

internal class DataClassTypeSerializerEdgeTest {
    @Test
    fun `copy and reuse handle null and constructors`() {
        val serializer =
            DataClassTypeSerializer(
                Basic::class.java,
                arrayOf(StringSerializer.INSTANCE, IntSerializer.INSTANCE),
            )

        assertNull(serializer.copy(null))
        assertNull(serializer.copy(null, Basic("unused", 0)))

        val original = Basic("value", 7)
        val copy = serializer.copy(original)
        assertEquals(original, copy)
        assertNotSame(original, copy)

        val reuse = serializer.createOrReuseInstance(arrayOf<Any>("new", 9), original)
        assertEquals(Basic("new", 9), reuse)
    }
}
