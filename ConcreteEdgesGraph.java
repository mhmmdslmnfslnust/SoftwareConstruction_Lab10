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
 * An implementation of Graph.
 * 
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteEdgesGraph implements Graph<String> {
    
    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();
    
    // Abstraction function:
    //   vertices represents the set of vertex labels in the graph.
    //   edges is the multiset of directed weighted edges; each Edge (s,t,w)
    //     corresponds to an abstract edge from s to t with positive weight w.
    //   The abstract graph contains exactly the vertices in 'vertices' and
    //     exactly one edge (s,t) with weight w for each Edge object in 'edges'.
    // Representation invariant:
    //   - vertices != null; edges != null
    //   - no null labels in vertices
    //   - each Edge has non-null source & target in 'vertices'
    //   - each Edge weight > 0 (strictly positive; weight 0 is not stored)
    //   - at most one Edge with the same (source,target) pair
    // Safety from rep exposure:
    //   - vertices & edges are private, never exposed directly.
    //   - vertices() returns an unmodifiable defensive copy.
    //   - sources()/targets() return new unmodifiable maps.
    //   - Edge is immutable, fields are private & final; toString returns a String.
    
    // Trivial implicit constructor uses empty collections.
    
    // Assert the representation invariant.
    private void checkRep() {
        assert vertices != null : "vertices set null";
        assert edges != null : "edges list null";
        Set<String> seenPairs = new HashSet<>();
        for (String v : vertices) {
            assert v != null : "null vertex label";
        }
        for (Edge e : edges) {
            assert e != null : "null edge";
            assert vertices.contains(e.getSource()) : "edge source missing";
            assert vertices.contains(e.getTarget()) : "edge target missing";
            assert e.getWeight() > 0 : "non-positive stored weight";
            String key = e.getSource() + "->" + e.getTarget();
            assert !seenPairs.contains(key) : "duplicate edge pair";
            seenPairs.add(key);
        }
    }
    
    @Override public boolean add(String vertex) {
        if (vertex == null) throw new IllegalArgumentException("vertex label null");
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }
    
    @Override public int set(String source, String target, int weight) {
        if (source == null || target == null) throw new IllegalArgumentException("null endpoint");
        if (weight < 0) throw new IllegalArgumentException("negative weight");
        // add vertices if absent (even for weight==0 per spec; zero means remove edge if exists)
        vertices.add(source);
        vertices.add(target);
        int previous = 0;
        Edge existing = null;
        for (Edge e : edges) {
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                existing = e;
                previous = e.getWeight();
                break;
            }
        }
        if (weight == 0) {
            if (existing != null) {
                edges.remove(existing);
            }
            checkRep();
            return previous;
        }
        if (existing != null) {
            // replace existing edge with new weight (immutability of Edge)
            edges.remove(existing);
        }
        edges.add(new Edge(source, target, weight));
        checkRep();
        return previous;
    }
    
    @Override public boolean remove(String vertex) {
        if (vertex == null) throw new IllegalArgumentException("vertex label null");
        if (!vertices.contains(vertex)) return false;
        vertices.remove(vertex);
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return true;
    }
    
    @Override public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }
    
    @Override public Map<String, Integer> sources(String target) {
        Map<String,Integer> map = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                map.put(e.getSource(), e.getWeight());
            }
        }
        return Collections.unmodifiableMap(map);
    }
    
    @Override public Map<String, Integer> targets(String source) {
        Map<String,Integer> map = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                map.put(e.getTarget(), e.getWeight());
            }
        }
        return Collections.unmodifiableMap(map);
    }
    
    // TODO toString()
    @Override public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertices: ").append(vertices).append("; Edges: [");
        boolean first = true;
        for (Edge e : edges) {
            if (!first) sb.append(", ");
            sb.append(e.toString());
            first = false;
        }
        sb.append(']');
        return sb.toString();
    }
    
}

/**
 * TODO specification
 * Immutable.
 * This class is internal to the rep of ConcreteEdgesGraph.
 * 
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Edge {
    
    private final String source;
    private final String target;
    private final int weight; // weight > 0
    
    // Abstraction function:
    //   Represents a single directed edge from 'source' to 'target' with positive weight 'weight'.
    // Representation invariant:
    //   - source != null; target != null
    //   - weight > 0
    // Safety from rep exposure:
    //   - All fields are private & final; Strings are immutable; weight is primitive.
    //   - No mutators; getters return immutable data; toString creates new String.
    
    Edge(String source, String target, int weight) {
        if (source == null || target == null) throw new IllegalArgumentException("null endpoint");
        if (weight <= 0) throw new IllegalArgumentException("non-positive weight");
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }
    
    private void checkRep() {
        assert source != null; assert target != null; assert weight > 0; 
    }
    
    String getSource() { return source; }
    String getTarget() { return target; }
    int getWeight() { return weight; }
    
    @Override public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
    
}
