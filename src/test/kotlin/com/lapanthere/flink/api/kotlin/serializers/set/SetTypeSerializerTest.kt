package com.lapanthere.flink.api.kotlin.serializers.set

import com.lapanthere.flink.api.kotlin.typeutils.AbstractDataClassTypeSerializerTest
import com.lapanthere.flink.api.kotlin.typeutils.SetTypeInformation
import org.apache.flink.api.common.typeinfo.TypeInformation
import org.apache.flink.api.common.typeinfo.Types
import org.apache.flink.api.common.typeutils.base.ListSerializer
import org.apache.flink.api.common.typeutils.base.StringSerializer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Test

internal class SetTypeSerializerTest : AbstractDataClassTypeSerializerTest<Set<String>>() {
    override val typeInformation: TypeInformation<Set<String>> = SetTypeInformation(Types.STRING)

    override fun getTestData(): Array<Set<String>> =
        arrayOf(
            emptySet(),
            hashSetOf<String>("Hello", "World!"),
            setOf("Hello", "World!"),
            setOf(),
            mutableSetOf(),
            mutableSetOf("Hello", "World!"),
            linkedSetOf("Hello", "World!"),
        )

    @Test
    fun `deep copies mutable element values`() {
        val serializer = SetTypeSerializer(ListSerializer(StringSerializer.INSTANCE))
        val mutable = mutableListOf("one")
        val original = setOf(mutable)

        val copy = serializer.copy(original)
        mutable += "two"

        assertEquals(setOf(listOf("one")), copy)
        val copiedElement = copy.single()
        assertNotSame(original.single(), copiedElement)
    }
}
