package com.example.design3algo;
import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class Main {

 public static void main(String[] args) {

  String[] inputFiles = {
          "dataset_small.json",
          "dataset_medium.json",
          "dataset_large.json"
  };


  String[] outputFiles = {
          "output/output_small.json",
          "output/output_medium.json",
          "output/output_large.json"
  };

  for (int i = 0; i < inputFiles.length; i++) {
   processFile(inputFiles[i], outputFiles[i]);
  }
 }

 private static void processFile(String inputFile, String outputFile) {
  try {

   InputStream input = Main.class.getClassLoader().getResourceAsStream(inputFile);
   if (input == null) throw new FileNotFoundException(inputFile + " not found in resources");

   String jsonStr = new String(input.readAllBytes(), StandardCharsets.UTF_8);
   JsonObject inputJson = JsonParser.parseString(jsonStr).getAsJsonObject();
   JsonArray graphsJson = inputJson.getAsJsonArray("graphs");

   JsonArray results = new JsonArray();

   for (JsonElement ge : graphsJson) {
    JsonObject gObj = ge.getAsJsonObject();
    Graph g = new Graph();

    for (JsonElement n : gObj.getAsJsonArray("nodes"))
     g.addNode(n.getAsString());

    for (JsonElement e : gObj.getAsJsonArray("edges")) {
     JsonObject eo = e.getAsJsonObject();
     g.addEdge(
             eo.get("from").getAsString(),
             eo.get("to").getAsString(),
             eo.get("weight").getAsInt()
     );
    }


    long start = System.currentTimeMillis();
    Prim.Result prim = Prim.compute(g);
    prim.operations = prim.mst.size(); // считаем операции
    prim.timeMs = System.currentTimeMillis() - start;

    start = System.currentTimeMillis();
    Kruskal.Result kruskal = Kruskal.compute(g);
    kruskal.operations = kruskal.mst.size(); // считаем операции
    kruskal.timeMs = System.currentTimeMillis() - start;

    JsonObject out = buildOutputForGraph(g, kruskal, prim);
    results.add(out);
   }


   JsonObject finalOut = new JsonObject();
   finalOut.add("results", results);

   File outFile = new File(outputFile);
   outFile.getParentFile().mkdirs(); // создаём папку, если нет
   try (Writer w = new FileWriter(outFile)) {
    new GsonBuilder().setPrettyPrinting().create().toJson(finalOut, w);
   }

   System.out.println("Done. Results written to " + outputFile);

  } catch (Exception e) {
   e.printStackTrace();
  }
 }

 private static JsonObject buildOutputForGraph(Graph g, Kruskal.Result kr, Prim.Result pr) {
  JsonObject obj = new JsonObject();
  obj.addProperty("graph_id", g.id);

  JsonObject inputStats = new JsonObject();
  inputStats.addProperty("vertices", g.nodes.size());
  inputStats.addProperty("edges", g.edges.size());
  obj.add("input_stats", inputStats);


  JsonObject krObj = new JsonObject();
  JsonArray krEdges = new JsonArray();
  for (Edge e : kr.mst) {
   JsonObject eo = new JsonObject();
   eo.addProperty("from", e.from);
   eo.addProperty("to", e.to);
   eo.addProperty("weight", e.weight);
   krEdges.add(eo);
  }
  krObj.add("mst_edges", krEdges);
  krObj.addProperty("total_cost", kr.totalCost);
  krObj.addProperty("operations_count", kr.operations);
  krObj.addProperty("execution_time_ms", kr.timeMs);
  obj.add("kruskal", krObj);


  JsonObject prObj = new JsonObject();
  JsonArray prEdges = new JsonArray();
  for (Edge e : pr.mst) {
   JsonObject eo = new JsonObject();
   eo.addProperty("from", e.from);
   eo.addProperty("to", e.to);
   eo.addProperty("weight", e.weight);
   prEdges.add(eo);
  }
  prObj.add("mst_edges", prEdges);
  prObj.addProperty("total_cost", pr.totalCost);
  prObj.addProperty("operations_count", pr.operations);
  prObj.addProperty("execution_time_ms", pr.timeMs);
  obj.add("prim", prObj);

  return obj;
 }
}
