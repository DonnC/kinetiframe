package com.donnclab.kinetiframe.core.document

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class NodePackageCompatibilityTest {
    @Test
    fun `legacy text node type still opens and saves after source package migration`() {
        val wire = """{"type":"com.kinetiframe.models.TextNode","id":"text","text":"Hello"}"""
        val node = Json.decodeFromString<BaseNode>(wire)
        assertEquals("Hello", assertInstanceOf(TextNode::class.java, node).text)
        assertLegacyRoundTrip(node, "com.kinetiframe.models.TextNode")
    }

    @Test
    fun `text saved before frame ranges shows on every frame and keeps its range once timed`() {
        val wire = """{"type":"com.kinetiframe.models.TextNode","id":"text","text":"SHOWDOWN"}"""
        val legacy = assertInstanceOf(TextNode::class.java, Json.decodeFromString<BaseNode>(wire))
        assertEquals(0, legacy.firstFrame)
        assertEquals(null, legacy.lastFrame)
        assertTrue(legacy.showsOn(0) && legacy.showsOn(999))

        val timed = legacy.copy(firstFrame = 60, lastFrame = 71)
        val reopened = Json.decodeFromString<BaseNode>(Json.encodeToString<BaseNode>(timed)) as TextNode
        assertEquals(timed, reopened)
        assertFalse(reopened.showsOn(59))
        assertTrue(reopened.showsOn(60) && reopened.showsOn(71))
        assertFalse(reopened.showsOn(72))
    }

    @Test
    fun `legacy stroke node type still opens and saves after source package migration`() {
        val wire = """{
            "type":"com.kinetiframe.models.StrokeNode","id":"stroke",
            "command":{"points":[],"tool":"BRUSH","color":0,"width":1.0}
        }"""
        val node = Json.decodeFromString<BaseNode>(wire)
        assertInstanceOf(StrokeNode::class.java, node)
        assertLegacyRoundTrip(node, "com.kinetiframe.models.StrokeNode")
    }

    private fun assertLegacyRoundTrip(node: BaseNode, type: String) {
        val encoded = Json.encodeToString(node)
        assertEquals(type, Json.parseToJsonElement(encoded).jsonObject.getValue("type").jsonPrimitive.content)
        assertEquals(node, Json.decodeFromString<BaseNode>(encoded))
    }
}
