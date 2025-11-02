package graph.core;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

public final class GraphIO {

    private GraphIO() { /* no instances */ }

    public static DirectedGraph readJson(String path) throws IOException {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Input path must be non-empty.");
        }

        File file = new File(path);
        if (!file.exists()) {
            throw new FileNotFoundException("Input file not found: " + file.getAbsolutePath());
        }

        ObjectMapper mapper = new ObjectMapper();
        final JsonNode root;
        try {
            root = mapper.readTree(file);
        } catch (JsonParseException | JsonMappingException e) {
            throw new IllegalArgumentException("Invalid JSON format in: " + file.getAbsolutePath(), e);
        }

        if (root == null || !root.has("n") || !root.has("edges")) {
            throw new IllegalArgumentException("Invalid JSON: expected fields 'n' and 'edges'. File: " + file.getAbsolutePath());
        }

        JsonNode nNode = root.get("n");
        if (!nNode.isInt()) {
            throw new IllegalArgumentException("'n' must be an integer. Got: " + nNode);
        }
        int n = nNode.asInt();
        if (n < 0) throw new IllegalArgumentException("Invalid 'n': must be >= 0. Got: " + n);

        JsonNode edgesNode = root.get("edges");
        if (!edgesNode.isArray()) {
            throw new IllegalArgumentException("'edges' must be an array. Got: " + edgesNode.getNodeType());
        }

        DirectedGraph g = new DirectedGraph(n);

        int idx = 0;
        for (JsonNode e : edgesNode) {
            if (!e.isObject()) {
                throw new IllegalArgumentException("Edge #" + idx + " must be an object. Got: " + e.getNodeType());
            }

            int u = reqInt(e, "u", n, idx);
            int v = reqInt(e, "v", n, idx);
            double w = reqDouble(e, "w", idx);

            // DirectedGraph.addEdge() уже проверит границы и неотрицательность
            // но здесь даем раннее и понятное сообщение тоже:
            if (!Double.isFinite(w) || w < 0.0) {
                throw new IllegalArgumentException("Edge #" + idx + " invalid weight 'w': " + w + " (must be finite and >= 0)");
            }

            g.addEdge(u, v, w);
            idx++;
        }
        return g;
    }

    private static int reqInt(JsonNode node, String field, int nLimitExclusive, int edgeIdx) {
        JsonNode v = node.get(field);
        if (v == null || !v.isInt()) {
            throw new IllegalArgumentException("Edge #" + edgeIdx + " missing/int field '" + field + "' (must be integer). Got: " + v);
        }
        int val = v.asInt();
        if (val < 0 || (nLimitExclusive >= 0 && val >= nLimitExclusive)) {
            throw new IllegalArgumentException("Edge #" + edgeIdx + ": field '" + field + "' out of range [0.." + (nLimitExclusive - 1) + "], got: " + val);
        }
        return val;
    }

    private static double reqDouble(JsonNode node, String field, int edgeIdx) {
        JsonNode v = node.get(field);
        if (v == null || !v.isNumber()) {
            throw new IllegalArgumentException("Edge #" + edgeIdx + " missing/number field '" + field + "' (must be number). Got: " + v);
        }
        return v.asDouble();
    }
}
