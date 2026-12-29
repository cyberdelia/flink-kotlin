package com.lapanthere.flink.api.kotlin.typeutils

import org.apache.flink.api.common.typeinfo.Types
import org.apache.flink.api.common.typeutils.TypeInformationTestBase
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class SetTypeInformationTest : TypeInformationTestBase<SetTypeInformation<*>>() {
    override fun getTestData(): Array<SetTypeInformation<*>> =
        arrayOf(
            createTypeInformation<Set<String>>() as SetTypeInformation<*>,
            createTypeInformation<MutableSet<Pair<String, Int>>>() as SetTypeInformation<*>,
            createTypeInformation<HashSet<DataClass>>() as SetTypeInformation<*>,
            createTypeInformation<LinkedHashSet<Int>>() as SetTypeInformation<*>,
        )

    @Test
    fun `reports set properties and equality`() {
        val first = SetTypeInformation(Types.STRING)
        val same = SetTypeInformation(Types.STRING)
        val different = SetTypeInformation(Types.INT)

        assertFalse(first.isBasicType)
        assertFalse(first.isTupleType)
        assertFalse(first.isKeyType)
        assertEquals(0, first.arity)
        assertEquals(1, first.totalFields)
        assertEquals(Set::class.java, first.typeClass)
        assertEquals("SetTypeInformation<String>", first.toString())
        assertEquals(first, same)
        assertFalse(first.equals(different))
        assertTrue(first.canEqual(same))
        assertFalse(first.canEqual(Types.STRING))
        assertEquals(first.hashCode(), same.hashCode())
    }
}
