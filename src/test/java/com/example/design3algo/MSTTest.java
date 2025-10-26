package com.example.design3algo;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class MSTTest {

    Graph simpleGraph;
    Graph disconnectedGraph;

    @BeforeEach
    void setup() {
        simpleGraph = new Graph();
        simpleGraph.addNode("A");
        simpleGraph.addNode("B");
        simpleGraph.addNode("C");
        simpleGraph.addEdge("A", "B", 1);
        simpleGraph.addEdge("B", "C", 2);
        simpleGraph.addEdge("A", "C", 3);

        disconnectedGraph = new Graph();
        disconnectedGraph.addNode("A");
        disconnectedGraph.addNode("B");
        disconnectedGraph.addNode("C");
        disconnectedGraph.addNode("D");
        disconnectedGraph.addEdge("A", "B", 1);
        disconnectedGraph.addEdge("C", "D", 2);
    }

    @Test
    void testPrimAndKruskalCostEqual() {
        Prim.Result prim = Prim.compute(simpleGraph);
        Kruskal.Result kruskal = Kruskal.compute(simpleGraph);
        assertEquals(prim.totalCost, kruskal.totalCost);
    }

    @Test
    void testMSTEdgeCount() {
        Prim.Result prim = Prim.compute(simpleGraph);
        Kruskal.Result kruskal = Kruskal.compute(simpleGraph);
        assertEquals(simpleGraph.nodes.size() - 1, prim.mst.size());
        assertEquals(simpleGraph.nodes.size() - 1, kruskal.mst.size());
    }

    @Test
    void testMSTConnectivity() {
        Prim.Result prim = Prim.compute(simpleGraph);
        Set<String> nodes = new HashSet<>();
        for (Edge e : prim.mst) {
            nodes.add(e.from);
            nodes.add(e.to);
        }
        assertEquals(simpleGraph.nodes.size(), nodes.size());
    }

    @Test
    void testNoCyclesInKruskal() {
        Kruskal.Result kruskal = Kruskal.compute(simpleGraph);
        Map<String,String> parent = new HashMap<>();
        for(String n : simpleGraph.nodes) parent.put(n,n);

        for (Edge e : kruskal.mst) {
            String root1 = find(parent, e.from);
            String root2 = find(parent, e.to);
            assertNotEquals(root1, root2);
            parent.put(root1, root2);
        }
    }

    @Test
    void testDisconnectedGraphHandled() {
        Prim.Result prim = Prim.compute(disconnectedGraph);
        Kruskal.Result kruskal = Kruskal.compute(disconnectedGraph);
        assertTrue(prim.mst.size() < disconnectedGraph.nodes.size() - 1);
        assertTrue(kruskal.mst.size() < disconnectedGraph.nodes.size() - 1);
    }

    @Test
    void testReproducibility() {
        Prim.Result prim1 = Prim.compute(simpleGraph);
        Prim.Result prim2 = Prim.compute(simpleGraph);
        Kruskal.Result kruskal1 = Kruskal.compute(simpleGraph);
        Kruskal.Result kruskal2 = Kruskal.compute(simpleGraph);
        assertEquals(prim1.totalCost, prim2.totalCost);
        assertEquals(kruskal1.totalCost, kruskal2.totalCost);
    }

    private String find(Map<String,String> p, String x) {
        if (!p.get(x).equals(x)) p.put(x, find(p, p.get(x)));
        return p.get(x);
    }
}
