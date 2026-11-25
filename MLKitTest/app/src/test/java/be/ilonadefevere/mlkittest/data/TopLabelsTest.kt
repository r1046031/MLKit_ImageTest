package be.ilonadefevere.mlkittest.data

import org.junit.Assert.assertEquals
import org.junit.Test

class TopLabelsTest {

    @Test
    fun `drops labels below the confidence threshold`() {
        val labels = listOf(
            RecognizedLabel("Cup",   0.9f),
            RecognizedLabel("Plant", 0.59f),
        )

        assertEquals(listOf("Cup"), topLabels(labels))
    }

    @Test
    fun `keeps a label exactly at the threshold`() {
        val labels = listOf(RecognizedLabel("Table", MinLabelConfidence))

        assertEquals(listOf("Table"), topLabels(labels))
    }

    @Test
    fun `sorts labels from most to least confident`() {
        val labels = listOf(
            RecognizedLabel("Table", 0.7f),
            RecognizedLabel("Cup",   0.95f),
            RecognizedLabel("Food",  0.8f),
        )

        assertEquals(listOf("Cup", "Food", "Table"), topLabels(labels))
    }

    @Test
    fun `keeps at most the maximum number of labels`() {
        val labels = (1..8).map { RecognizedLabel("Label $it", 0.9f - it * 0.01f) }

        assertEquals(MaxLabelCount, topLabels(labels).size)
        assertEquals("Label 1", topLabels(labels).first())
    }

    @Test
    fun `returns an empty list when there are no labels`() {
        assertEquals(emptyList<String>(), topLabels(emptyList()))
    }
}
