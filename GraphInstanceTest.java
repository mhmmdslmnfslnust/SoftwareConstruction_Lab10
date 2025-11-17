/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;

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
    
    // Testing strategy
    // Testing strategy for Graph<String> instance methods:
    // Partition the state of a graph by:
    //   Vertices: none; one; multiple; after duplicate add; after removal (removing existing vs non-existing)
    //   Edges via set():
    //       - adding edge where both vertices are new (implicit vertex creation)
    //       - adding edge where vertices already exist
    //       - updating existing edge weight (nonzero -> different nonzero)
    //       - removing edge by setting weight to 0 (existing edge vs non-existing edge)
    //       - self-loop edge (source == target)
    //   Effects of remove(vertex): removes outgoing edges, incoming edges, and self-loops.
    //   Observations through: vertices(), sources(target), targets(source)
    // Coverage rationale:
    //   Each test constructs a fresh emptyInstance() graph. Tests exercise all behaviors:
    //     creation, vertex addition & duplicate prevention, edge creation/update/removal,
    //     vertex removal cascading to edges, and query maps correctness (contents & absence).
    //   sources()/targets() checked for: empty when no edges; correct weights; absence after deletion.
    //   Self-loop ensures sources/targets properly record an edge with identical source & target.
    
    /**
     * Overridden by implementation-specific test classes.
     * 
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testInitialVerticesEmpty() {
        // TODO you may use, change, or remove this test
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }
    
    // Vertex addition and duplicate prevention
    @Test
    public void testAddVertexAndPreventDuplicate() {
        Graph<String> g = emptyInstance();
        assertTrue("adding new vertex should return true", g.add("A"));
        assertFalse("adding duplicate vertex should return false", g.add("A"));
        assertEquals("graph should have exactly one vertex", Collections.singleton("A"), g.vertices());
    }
    
    // set() should add vertices implicitly when they do not exist
    @Test
    public void testSetAddsVerticesImplicitly() {
        Graph<String> g = emptyInstance();
        int previous = g.set("A", "B", 5);
        assertEquals("no previous edge, expect 0", 0, previous);
        assertTrue("vertices should include A", g.vertices().contains("A"));
        assertTrue("vertices should include B", g.vertices().contains("B"));
        assertEquals("sources(B) should show A with weight 5", Integer.valueOf(5), g.sources("B").get("A"));
        assertEquals("targets(A) should show B with weight 5", Integer.valueOf(5), g.targets("A").get("B"));
    }
    
    // Update existing edge weight
    @Test
    public void testSetUpdatesEdgeWeight() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        int previous = g.set("A", "B", 7);
        assertEquals("previous weight should be 3", 3, previous);
        assertEquals("updated weight should be 7 in sources(B)", Integer.valueOf(7), g.sources("B").get("A"));
        assertEquals("updated weight should be 7 in targets(A)", Integer.valueOf(7), g.targets("A").get("B"));
    }
    
    // Remove edge by setting weight to 0
    @Test
    public void testSetRemovesEdgeWithZeroWeight() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        int previous = g.set("A", "B", 0); // remove
        assertEquals("previous weight should be 4", 4, previous);
        assertFalse("sources(B) should not contain A after removal", g.sources("B").containsKey("A"));
        assertFalse("targets(A) should not contain B after removal", g.targets("A").containsKey("B"));
    }
    
    // Removing a vertex that exists, with incoming and outgoing edges
    @Test
    public void testRemoveVertexWithEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5); // A->B
        g.set("C", "A", 2); // C->A incoming to A
        g.set("A", "D", 3); // A->D
        assertTrue("remove existing vertex A", g.remove("A"));
        assertFalse("A should no longer be in vertices", g.vertices().contains("A"));
        assertFalse("sources(B) should no longer contain A", g.sources("B").containsKey("A"));
        assertFalse("targets(C) should not list A after removal of A", g.targets("C").containsKey("A"));
        assertFalse("sources(D) should not list A after removal of A", g.sources("D").containsKey("A"));
    }
    
    // Removing a vertex that does not exist
    @Test
    public void testRemoveNonexistentVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse("removing non-existent vertex B should return false", g.remove("B"));
        assertTrue("A should still be present", g.vertices().contains("A"));
    }
    
    // sources() and targets() empty when vertex has no incident edges
    @Test
    public void testSourcesTargetsEmptyForIsolatedVertex() {
        Graph<String> g = emptyInstance();
        g.add("X");
        assertTrue("sources(X) should be empty", g.sources("X").isEmpty());
        assertTrue("targets(X) should be empty", g.targets("X").isEmpty());
    }
    
    // Multiple edges to same target and from same source
    @Test
    public void testMultipleSourcesAndTargets() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("C", "B", 2);
        g.set("A", "D", 3);
        assertEquals("sources(B) should have two entries", 2, g.sources("B").size());
        assertEquals("targets(A) should have two entries", 2, g.targets("A").size());
        assertEquals("weight A->B", Integer.valueOf(1), g.sources("B").get("A"));
        assertEquals("weight C->B", Integer.valueOf(2), g.sources("B").get("C"));
        assertEquals("weight A->D", Integer.valueOf(3), g.targets("A").get("D"));
    }
    
    // Self-loop edge behavior and removal via vertex deletion
    @Test
    public void testSelfLoopEdgeAndVertexRemoval() {
        Graph<String> g = emptyInstance();
        g.set("A", "A", 9); // self-loop
        assertEquals("sources(A) should contain A", Integer.valueOf(9), g.sources("A").get("A"));
        assertEquals("targets(A) should contain A", Integer.valueOf(9), g.targets("A").get("A"));
        assertTrue("remove vertex A with self-loop", g.remove("A"));
        assertFalse("graph should now have no vertices", g.vertices().contains("A"));
        assertTrue("sources(A) after removal should be empty (vertex gone)", g.sources("A").isEmpty());
        assertTrue("targets(A) after removal should be empty (vertex gone)", g.targets("A").isEmpty());
    }
    
    
}
