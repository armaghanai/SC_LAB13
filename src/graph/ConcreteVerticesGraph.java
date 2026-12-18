/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph using a list of Vertex objects.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    /*
     * Abstraction function:
     *   AF(vertices) = a weighted directed graph whose vertices are the labels of
     *   each Vertex in `vertices`, and whose directed edges are the (v.label, target, weight)
     *   entries from each Vertex v's targets map.
     *
     * Representation invariant:
     *   - `vertices` != null and contains no null elements.
     *   - No two Vertex objects in `vertices` have the same label.
     *   - Every target referenced in any Vertex's targets map exists as a label
     *     in `vertices`.
     *
     * Safety from rep exposure:
     *   - `vertices` is private and final, and Vertex objects are never returned.
     *   - `vertices()` returns an unmodifiable Set of immutable Strings.
     *   - `sources()` and `targets()` return freshly constructed HashMaps.
     */

    /** Create an empty ConcreteVerticesGraph. */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null;
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null;
            assert labels.add(v.getLabel()) : "duplicate vertex label";
        }
        for (Vertex v : vertices) {
            for (String target : v.getTargets().keySet()) {
                assert labels.contains(target) : "edge points to missing vertex";
            }
        }
    }

    /** Helper to find a Vertex by label, or return null if absent. */
    private Vertex findVertex(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex cannot be null");
        }
        if (findVertex(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("source and target must be non-null, weight must be >= 0");
        }
        Vertex src = findVertex(source);
        Vertex tgt = findVertex(target);

        if (weight == 0) {
            if (src == null || tgt == null) {
                return 0;
            }
            int prev = src.removeTarget(target);
            checkRep();
            return prev;
        }

        if (src == null) {
            src = new Vertex(source);
            vertices.add(src);
        }
        if (tgt == null) {
            tgt = new Vertex(target);
            vertices.add(tgt);
        }
        int prev = src.setTarget(target, weight);
        checkRep();
        return prev;
    }

    @Override
    public boolean remove(String vertex) {
        Vertex v = findVertex(vertex);
        if (v == null) {
            return false;
        }
        vertices.remove(v);
        for (Vertex other : vertices) {
            other.removeTarget(vertex);
        }
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> result = new HashSet<>();
        for (Vertex v : vertices) {
            result.add(v.getLabel());
        }
        return Collections.unmodifiableSet(result);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            Integer weight = v.getTargets().get(target);
            if (weight != null) {
                result.put(v.getLabel(), weight);
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Vertex src = findVertex(source);
        if (src == null) {
            return new HashMap<>();
        }
        return src.getTargets();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Vertex v : vertices) {
            sb.append(v.toString()).append("\n");
        }
        return sb.toString();
    }
}

/**
 * Mutable vertex in a weighted directed graph, storing its outgoing edges.
 * This class is internal to the rep of ConcreteVerticesGraph.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();

    /*
     * Abstraction function:
     *   AF(label, targets) = a vertex named `label` with outgoing weighted edges
     *   to each key in `targets` with the associated positive integer weight.
     *
     * Representation invariant:
     *   - label != null
     *   - targets != null
     *   - Every key in `targets` is non-null and every value is > 0.
     *
     * Safety from rep exposure:
     *   - `label` is private, final, and immutable.
     *   - `targets` is private and final; `getTargets()` returns a defensive copy.
     */

    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label cannot be null");
        }
        this.label = label;
        checkRep();
    }

    private void checkRep() {
        assert label != null;
        assert targets != null;
        for (Map.Entry<String, Integer> entry : targets.entrySet()) {
            assert entry.getKey() != null;
            assert entry.getValue() != null && entry.getValue() > 0;
        }
    }

    public String getLabel() {
        return label;
    }

    public int setTarget(String target, int weight) {
        Integer prev = targets.put(target, weight);
        checkRep();
        return prev == null ? 0 : prev;
    }

    public int removeTarget(String target) {
        Integer prev = targets.remove(target);
        checkRep();
        return prev == null ? 0 : prev;
    }

    public Map<String, Integer> getTargets() {
        return new HashMap<>(targets);
    }

    @Override
    public String toString() {
        return label + " -> " + targets.toString();
    }
}