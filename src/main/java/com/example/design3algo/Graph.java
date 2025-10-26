package com.example.design3algo;;

import java.util.*;

public class Graph {
    public int id;
    public Set<String> nodes = new HashSet<>();
    public List<Edge> edges = new ArrayList<>();

    public Graph() {}

    public Graph(int id, List<String> nodes, List<Edge> edges) {
        this.id = id;
        this.nodes.addAll(nodes);
        this.edges.addAll(edges);
    }

    public void addNode(String name) {
        nodes.add(name);
    }

    public void addEdge(String from, String to, int weight) {
        edges.add(new Edge(from, to, weight));
    }
}
