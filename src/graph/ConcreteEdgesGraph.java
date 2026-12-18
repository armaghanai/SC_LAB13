/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph using a set of vertices and a list of Edge objects.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    /*
     * Abstraction function:
     *   AF(vertices, edges) = a weighted directed graph whose vertices are the strings
     *   in `vertices` and whose directed edges are the (source, target, weight) triples
     *   represented by each Edge in `edges`.
     *
     * Representation invariant:
     *   - `vertices` != null and contains no null elements.
     *   - `edges` != null and contains no null elements.
     *   - For every edge e in `edges`:
     *       - `vertices` contains e.getSource() and e.getTarget().
     *       - e.getWeight() > 0.
     *   - No two edges in `edges` have the same (source, target) pair.
     *
     * Safety from rep exposure:
     *   - All fields (`vertices`, `edges`) are private and final.
     *   - `Edge` is immutable, and `String` is immutable.
     *   - `vertices()` returns an unmodifiable view via Collections.unmodifiableSet.
     *   - `sources()` and `targets()` return freshly allocated HashMaps.
     */

    /** Create an empty ConcreteEdgesGraph. */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    /** Check that the representation invariant holds. */
    private void checkRep() {
        assert vertices != null;
        assert edges != null;
        for (String v : vertices) {
            assert v != null;
        }
        Set<String> seenPairs = new HashSet<>();
        for (Edge e : edges) {
            assert e != null;
            assert vertices.contains(e.getSource());
            assert vertices.contains(e.getTarget());
            assert e.getWeight() > 0;
            String pair = e.getSource() + "\0" + e.getTarget();
            assert seenPairs.add(pair) : "duplicate edge found";
        }
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex cannot be null");
        }
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("source and target must be non-null, weight must be >= 0");
        }

        // Check if edge already exists
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                int oldWeight = e.getWeight();
                it.remove();
                if (weight > 0) {
                    edges.add(new Edge(source, target, weight));
                }
                checkRep();
                return oldWeight;
            }
        }

        // Edge does not exist
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return 0;
    }

    @Override
    public boolean remove(String vertex) {
        if (!vertices.remove(vertex)) {
            return false;
        }
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(vertices);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertices: ").append(vertices).append("\nEdges:\n");
        for (Edge e : edges) {
            sb.append("  ").append(e.toString()).append("\n");
        }
        return sb.toString();
    }
}

/**
 * Immutable directed weighted edge between two String-labeled vertices.
 * This class is internal to the rep of ConcreteEdgesGraph.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    /*
     * Abstraction function:
     *   AF(source, target, weight) = a directed edge from `source` to `target`
     *   with non-negative weight `weight`.
     *
     * Representation invariant:
     *   - source != null
     *   - target != null
     *   - weight >= 0
     *
     * Safety from rep exposure:
     *   - All fields are private and final.
     *   - String and int are immutable types.
     */

    /**
     * Initializes an edge with a source vertex, a target vertex, and a non-negative weight.
     * 
     * @param source the source vertex label (must be non-null)
     * @param target the target vertex label (must be non-null)
     * @param weight the weight of the edge (must be >= 0)
     * @throws IllegalArgumentException if source is null, target is null, or weight < 0
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("source and target must be non-null, and weight must be >= 0");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    private void checkRep() {
        assert source != null;
        assert target != null;
        assert weight >= 0;
    }

    /** @return the source vertex of the edge */
    public String getSource() {
        return source;
    }

    /** @return the target vertex of the edge */
    public String getTarget() {
        return target;
    }

    /** @return the weight of the edge */
    public int getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}