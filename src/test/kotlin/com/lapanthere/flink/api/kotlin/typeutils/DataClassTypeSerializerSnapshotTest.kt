package com.lapanthere.flink.api.kotlin.typeutils

import com.lapanthere.flink.api.kotlin.serializers.optional.OptionalSerializer
import org.apache.flink.api.common.typeutils.TypeSerializerSnapshot
import org.apache.flink.api.common.typeutils.base.IntSerializer
import org.apache.flink.api.common.typeutils.base.StringSerializer
import org.apache.flink.core.memory.DataInputDeserializer
import org.apache.flink.core.memory.DataOutputSerializer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class DataClassTypeSerializerSnapshotTest {
    @Test
    fun `snapshot round trip restores the data class serializer`() {
        val serializer =
            DataClassTypeSerializer(
                Basic::class.java,
                arrayOf(StringSerializer.INSTANCE, IntSerializer.INSTANCE),
            )
        val output = DataOutputSerializer(128)

        TypeSerializerSnapshot.writeVersionedSnapshot(output, serializer.snapshotConfiguration())
        val restored =
            TypeSerializerSnapshot.readVersionedSnapshot<Basic>(
                DataInputDeserializer(output.copyOfBuffer),
                javaClass.classLoader,
            )

        assertTrue(restored is DataClassTypeSerializerSnapshot<*>)
        assertEquals(serializer, restored.restoreSerializer())
    }

    @Test
    fun `compatibility follows outer and nested snapshot types`() {
        val current =
            DataClassTypeSerializerSnapshot(
                DataClassTypeSerializer(
                    Basic::class.java,
                    arrayOf(StringSerializer.INSTANCE, IntSerializer.INSTANCE),
                ),
            )
        val same =
            DataClassTypeSerializerSnapshot(
                DataClassTypeSerializer(
                    Basic::class.java,
                    arrayOf(StringSerializer.INSTANCE, IntSerializer.INSTANCE),
                ),
            )
        val different =
            DataClassTypeSerializerSnapshot(
                DataClassTypeSerializer(
                    Nested::class.java,
                    arrayOf(StringSerializer.INSTANCE),
                ),
            )

        @Suppress("UNCHECKED_CAST")
        val unrelated =
            OptionalSerializer(StringSerializer.INSTANCE).snapshotConfiguration()
                as TypeSerializerSnapshot<Basic>

        assertTrue(current.resolveSchemaCompatibility(same).isCompatibleAsIs)
        @Suppress("UNCHECKED_CAST")
        assertTrue(
            current
                .resolveSchemaCompatibility(
                    different as TypeSerializerSnapshot<Basic>,
                ).isIncompatible,
        )
        assertTrue(current.resolveSchemaCompatibility(unrelated).isIncompatible)
    }
}
