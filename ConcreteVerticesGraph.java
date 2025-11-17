/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

/**
 * An implementation of Graph.
 * 
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {
    
    private final List<Vertex> vertices = new ArrayList<>();
    
    // Abstraction function:
    //   Each Vertex object represents one vertex label and its outgoing edges.
    //   The abstract graph's vertex set is the set of labels of all Vertex objects
    //   in 'vertices'. For each Vertex v, its outgoing map from label -> weight
    //   represents directed edges (v.label -> targetLabel) with positive weight.
    // Representation invariant:
    //   - vertices list != null
    //   - no null Vertex objects
    //   - all vertex labels distinct & non-null
    //   - every outgoing edge has weight > 0 and target label refers to some Vertex in list
    // Safety from rep exposure:
    //   - vertices list is private
    //   - vertices() returns an unmodifiable defensive copy of labels
    //   - sources()/targets() return new unmodifiable maps
    //   - Vertex's outgoing map is never exposed directly (copies used)
    
    // Implicit constructor yields empty graph.
    
    private void checkRep() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null : "null vertex";
            assert v.label != null : "null label";
            assert !labels.contains(v.label) : "duplicate label";
            labels.add(v.label);
        }
        // verify targets refer to existing labels and weights positive
        for (Vertex v : vertices) {
            for (Map.Entry<String,Integer> e : v.outgoing.entrySet()) {
                String t = e.getKey();
                Integer w = e.getValue();
                assert t != null : "null target label";
                assert labels.contains(t) : "target label missing vertex object";
                assert w != null && w > 0 : "non-positive weight stored";
            }
        }
    }
    
    @Override public boolean add(String vertex) {
        if (vertex == null) throw new IllegalArgumentException("vertex label null");
        if (find(vertex) != null) return false;
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }
    
    @Override public int set(String source, String target, int weight) {
        if (source == null || target == null) throw new IllegalArgumentException("null endpoint");
        if (weight < 0) throw new IllegalArgumentException("negative weight");
        Vertex s = find(source);
        Vertex t = find(target);
        if (s == null) { s = new Vertex(source); vertices.add(s); }
        if (t == null) { t = new Vertex(target); vertices.add(t); }
        int previous = s.outgoing.getOrDefault(target, 0);
        if (weight == 0) {
            if (previous != 0) s.outgoing.remove(target);
            checkRep();
            return previous;
        }
        s.outgoing.put(target, weight);
        checkRep();
        return previous;
    }
    
    @Override public boolean remove(String vertex) {
        Vertex v = find(vertex);
        if (v == null) return false;
        // remove vertex object
        vertices.remove(v);
        // remove incoming edges from all other vertices
        for (Vertex other : vertices) {
            other.outgoing.remove(vertex);
        }
        checkRep();
        return true;
    }
    
    @Override public Set<String> vertices() {
        Set<String> set = new HashSet<>();
        for (Vertex v : vertices) set.add(v.label);
        return Collections.unmodifiableSet(set);
    }
    
    @Override public Map<String, Integer> sources(String target) {
        Map<String,Integer> map = new HashMap<>();
        for (Vertex v : vertices) {
            Integer w = v.outgoing.get(target);
            if (w != null) map.put(v.label, w);
        }
        return Collections.unmodifiableMap(map);
    }
    
    @Override public Map<String, Integer> targets(String source) {
        Vertex v = find(source);
        if (v == null) return Collections.unmodifiableMap(new HashMap<>());
        return Collections.unmodifiableMap(new HashMap<>(v.outgoing));
    }
    
    // TODO toString()
    @Override public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertices: ");
        sb.append(vertices());
        sb.append("; Edges: [");
        boolean first = true;
        for (Vertex v : vertices) {
            for (Map.Entry<String,Integer> e : v.outgoing.entrySet()) {
                if (!first) sb.append(", ");
                sb.append(v.label).append(" -> ").append(e.getKey()).append(" (").append(e.getValue()).append(")");
                first = false;
            }
        }
        sb.append(']');
        return sb.toString();
    }
    
    // helper: find vertex by label
    private Vertex find(String label) {
        if (label == null) return null;
        for (Vertex v : vertices) if (v.label.equals(label)) return v;
        return null;
    }
    
}

/**
 * TODO specification
 * Mutable.
 * This class is internal to the rep of ConcreteVerticesGraph.
 * 
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Vertex {
    
    final String label;
    final Map<String,Integer> outgoing = new HashMap<>(); // target -> weight (>0)
    
    // Abstraction function:
    //   Represents one vertex with label 'label' and its outgoing edges: for each
    //   (target, weight) in outgoing, an abstract edge (label -> target) of weight.
    // Representation invariant:
    //   - label != null
    //   - all outgoing weights > 0
    //   - no null target labels
    // Safety from rep exposure:
    //   - label immutable String; outgoing map private to this package class
    //   - ConcreteVerticesGraph never returns 'outgoing' directly; copies made.
    
    Vertex(String label) {
        if (label == null) throw new IllegalArgumentException("null label");
        this.label = label;
        checkRep();
    }
    
    void checkRep() {
        assert label != null;
        for (Map.Entry<String,Integer> e : outgoing.entrySet()) {
            assert e.getKey() != null;
            assert e.getValue() != null && e.getValue() > 0;
        }
    }
    
    @Override public String toString() {
        return label + outgoing.toString();
    }
    
    // (other operations accessed through enclosing graph)
    
}
