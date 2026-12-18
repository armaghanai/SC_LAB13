/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 * 
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {

    /*
     * Testing strategy:
     *
     * Partition for add(vertex):
     *   - vertex not yet in graph (returns true, graph size +1)
     *   - vertex already in graph (returns false, graph unchanged)
     *   - adding multiple distinct vertices
     *
     * Partition for set(source, target, weight):
     *   - weight > 0:
     *       - source and/or target not yet in graph (auto-added)
     *       - edge does not exist (returns 0, edge added)
     *       - edge already exists (returns previous weight, weight updated)
     *       - self-loop (source.equals(target))
     *   - weight == 0:
     *       - edge does not exist (returns 0, graph unchanged)
     *       - edge exists (returns previous weight, edge removed, vertices remain)
     *
     * Partition for remove(vertex):
     *   - vertex not in graph (returns false)
     *   - vertex in graph with no edges (returns true)
     *   - vertex in graph with incoming and outgoing edges (returns true, edges removed)
     *
     * Partition for vertices():
     *   - empty graph
     *   - graph with 1 vertex, multiple vertices
     *   - verify returned set is unmodifiable or does not expose rep
     *
     * Partition for sources(target):
     *   - target not in graph (empty map)
     *   - target in graph with 0 incoming edges (empty map)
     *   - target in graph with 1 incoming edge
     *   - target in graph with multiple incoming edges (including self-loop)
     *
     * Partition for targets(source):
     *   - source not in graph (empty map)
     *   - source in graph with 0 outgoing edges (empty map)
     *   - source in graph with 1 outgoing edge
     *   - source in graph with multiple outgoing edges (including self-loop)
     */

    /**
     * Overridden by implementation-specific test classes.
     * 
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    // --- add() tests ---

    @Test
    public void testAddSingleAndDuplicateVertex() {
        Graph<String> graph = emptyInstance();
        assertTrue("expected adding new vertex to return true", graph.add("A"));
        assertEquals(Collections.singleton("A"), graph.vertices());

        assertFalse("expected adding duplicate vertex to return false", graph.add("A"));
        assertEquals(Collections.singleton("A"), graph.vertices());
    }

    @Test
    public void testAddMultipleVertices() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("A"));
        assertTrue(graph.add("B"));
        assertTrue(graph.add("C"));

        Set<String> expected = new HashSet<>();
        expected.add("A");
        expected.add("B");
        expected.add("C");
        assertEquals(expected, graph.vertices());
    }

    // --- set() tests ---

    @Test
    public void testSetAddEdgeCreatesVertices() {
        Graph<String> graph = emptyInstance();
        int prev = graph.set("A", "B", 5);
        assertEquals("expected 0 when adding new edge", 0, prev);

        Set<String> expectedVertices = new HashSet<>();
        expectedVertices.add("A");
        expectedVertices.add("B");
        assertEquals(expectedVertices, graph.vertices());
        assertEquals(Integer.valueOf(5), graph.targets("A").get("B"));
        assertEquals(Integer.valueOf(5), graph.sources("B").get("A"));
    }

    @Test
    public void testSetUpdateEdgeWeight() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        int prev = graph.set("A", "B", 10);
        assertEquals("expected previous weight 5", 5, prev);
        assertEquals(Integer.valueOf(10), graph.targets("A").get("B"));
        assertEquals(Integer.valueOf(10), graph.sources("B").get("A"));
    }

    @Test
    public void testSetZeroRemovesExistingEdge() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        int prev = graph.set("A", "B", 0);
        assertEquals("expected previous weight 5", 5, prev);

        // Vertices should remain in graph
        assertTrue(graph.vertices().contains("A"));
        assertTrue(graph.vertices().contains("B"));
        // Edge should be gone
        assertTrue(graph.targets("A").isEmpty());
        assertTrue(graph.sources("B").isEmpty());
    }

    @Test
    public void testSetZeroOnNonExistentEdge() {
        Graph<String> graph = emptyInstance();
        int prev = graph.set("A", "B", 0);
        assertEquals(0, prev);
        assertTrue(graph.vertices().isEmpty());
    }

    @Test
    public void testSetSelfLoop() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "A", 3));
        assertEquals(Integer.valueOf(3), graph.targets("A").get("A"));
        assertEquals(Integer.valueOf(3), graph.sources("A").get("A"));
    }

    // --- remove() tests ---

    @Test
    public void testRemoveNonExistentVertex() {
        Graph<String> graph = emptyInstance();
        assertFalse(graph.remove("X"));
        graph.add("A");
        assertFalse(graph.remove("B"));
        assertEquals(Collections.singleton("A"), graph.vertices());
    }

    @Test
    public void testRemoveVertexWithEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 2);
        graph.set("B", "C", 4);
        graph.set("A", "C", 7);

        assertTrue(graph.remove("B"));
        assertFalse(graph.vertices().contains("B"));
        assertTrue(graph.targets("A").containsKey("C"));
        assertFalse(graph.targets("A").containsKey("B"));
        assertFalse(graph.sources("C").containsKey("B"));
        assertEquals(Integer.valueOf(7), graph.targets("A").get("C"));
    }

    // --- sources() & targets() tests ---

    @Test
    public void testSourcesAndTargets() {
        Graph<String> graph = emptyInstance();
        graph.add("Isolated");
        graph.set("A", "B", 1);
        graph.set("C", "B", 3);
        graph.set("B", "D", 6);
        graph.set("B", "E", 8);

        assertEquals(Collections.emptyMap(), graph.sources("Isolated"));
        assertEquals(Collections.emptyMap(), graph.targets("Isolated"));
        assertEquals(Collections.emptyMap(), graph.sources("Unknown"));
        assertEquals(Collections.emptyMap(), graph.targets("Unknown"));

        Map<String, Integer> expectedSources = new HashMap<>();
        expectedSources.put("A", 1);
        expectedSources.put("C", 3);
        assertEquals(expectedSources, graph.sources("B"));

        Map<String, Integer> expectedTargets = new HashMap<>();
        expectedTargets.put("D", 6);
        expectedTargets.put("E", 8);
        assertEquals(expectedTargets, graph.targets("B"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testVerticesUnmodifiable() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.vertices().add("B");
    }
}