package com.simulator.model;

import java.util.HashMap;
import java.util.Map;

// Represents a single router
public class Router {
    public String name;
    public int x, y; // For GUI coordinates
    
    // Routing table: Destination Router -> {Cost, Next Hop Router}
    // We can use a nested Map or a custom class for the table entry
    public Map<Router, RoutingEntry> routingTable;

    // List of direct neighbors (adjacent links)
    public Map<Router, Integer> neighbors; // Neighbor -> Cost

    public Router(String name, int x, int y) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.routingTable = new HashMap<>();
        this.neighbors = new HashMap<>();
        
        // A router always knows the path to itself (cost 0)
        this.routingTable.put(this, new RoutingEntry(0, this));
    }

    // A helper class for a routing table entry
    public static class RoutingEntry {
        public int cost;
        public Router nextHop;

        public RoutingEntry(int cost, Router nextHop) {
            this.cost = cost;
            this.nextHop = nextHop;
        }
        
        @Override
        public String toString() {
            return "[Cost: " + cost + ", Next Hop: " + (nextHop != null ? nextHop.name : "N/A") + "]";
        }
    }
    
    // Getters, setters, and other methods as needed
    @Override
    public String toString() {
        return name;
    }

    // Placeholder: used in GUI updateOutputArea; resolve destination by scanning routingTable key
    public Router getDestinationForEntry(RoutingEntry entry) {
        for (Map.Entry<Router, RoutingEntry> e : routingTable.entrySet()) {
            if (e.getValue() == entry) return e.getKey();
        }
        return null;
    }

    // Ensure a routing table entry exists for a direct neighbor with given cost
    public void ensureRouteToNeighbor(Router neighbor, int cost) {
        RoutingEntry existing = routingTable.get(neighbor);
        if (existing == null || existing.cost > cost) {
            routingTable.put(neighbor, new RoutingEntry(cost, neighbor));
        }
    }
}