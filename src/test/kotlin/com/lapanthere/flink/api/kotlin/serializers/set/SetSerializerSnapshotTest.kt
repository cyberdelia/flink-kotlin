package com.lapanthere.flink.api.kotlin.serializers.set

import org.apache.flink.api.common.typeutils.TypeSerializerSnapshot
import org.apache.flink.api.common.typeutils.base.StringSerializer
import org.apache.flink.core.memory.DataInputDeserializer
import org.apache.flink.core.memory.DataOutputSerializer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class SetSerializerSnapshotTest {
    @Test
    fun `snapshot round trip restores the set element serializer`() {
        val serializer = SetTypeSerializer(StringSerializer.INSTANCE)
        val output = DataOutputSerializer(128)
        TypeSerializerSnapshot.writeVersionedSnapshot(output, serializer.snapshotConfiguration())

        val restored =
            TypeSerializerSnapshot.readVersionedSnapshot<Set<String>>(
                DataInputDeserializer(output.copyOfBuffer),
                javaClass.classLoader,
            )

        assertEquals(serializer, restored.restoreSerializer())
        assertTrue(restored is SetSerializerSnapshot<*>)
    }
}
