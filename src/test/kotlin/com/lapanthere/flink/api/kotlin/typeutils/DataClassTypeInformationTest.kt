package com.lapanthere.flink.api.kotlin.typeutils

import org.apache.flink.api.common.typeinfo.Types
import org.apache.flink.api.common.typeutils.TypeInformationTestBase
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.Date

internal class DataClassTypeInformationTest : TypeInformationTestBase<DataClassTypeInformation<*>>() {
    override fun getTestData(): Array<DataClassTypeInformation<*>> =
        arrayOf(
            createTypeInformation<DataClass>() as DataClassTypeInformation<DataClass>,
            createTypeInformation<Order>() as DataClassTypeInformation<Order>,
            createTypeInformation<ParameterizedClass<Int>>() as DataClassTypeInformation<ParameterizedClass<Int>>,
            createTypeInformation<Pair<String, Int>>() as DataClassTypeInformation<Pair<String, Int>>,
            createTypeInformation<Triple<String, String, Int>>() as DataClassTypeInformation<Triple<String, String, Int>>,
        )

    @Test
    fun `looks up field names numeric fields and nested types`() {
        val typeInformation = createTypeInformation<WordCount>() as DataClassTypeInformation<WordCount>

        assertEquals(0, typeInformation.getFieldIndex("count"))
        assertEquals(1, typeInformation.getFieldIndex("word"))
        assertEquals(-1, typeInformation.getFieldIndex("missing"))
        val dateType = typeInformation.getTypeAt<Date>("word.date")
        assertEquals(Date::class.java, dateType.typeClass)
        assertEquals(Types.INT, typeInformation.getTypeAt<Int>("0"))
        assertEquals(Types.INT, typeInformation.getFlatFields("0").single().type)
        assertThrows<RuntimeException> { typeInformation.getTypeAt<String>("99") }
        assertThrows<RuntimeException> { typeInformation.getFlatFields("99") }
    }

    @Test
    fun `reports invalid and unknown field expressions`() {
        val typeInformation = createTypeInformation<WordCount>() as DataClassTypeInformation<WordCount>

        assertThrows<RuntimeException> {
            typeInformation.getFlatFields("missing")
        }
        assertThrows<RuntimeException> {
            typeInformation.getFlatFields("count.child")
        }
        assertThrows<RuntimeException> {
            typeInformation.getTypeAt<String>("*")
        }
        assertThrows<RuntimeException> {
            typeInformation.getTypeAt<String>("missing")
        }
    }

    @Test
    fun `flat fields support wildcards numeric fields and nested fields`() {
        val typeInformation = createTypeInformation<WordCount>() as DataClassTypeInformation<WordCount>
        val all = typeInformation.getFlatFields("*")
        assertTrue(all.isNotEmpty())

        val nested = typeInformation.getFlatFields("word.date")
        assertEquals(1, nested.size)
        assertEquals(Date::class.java, nested.single().type.typeClass)
    }
}
