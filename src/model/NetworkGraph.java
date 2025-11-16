package com.simulator.model;

import java.util.ArrayList;
import java.util.List;

public class NetworkGraph {
    List<Router> routers;
    List<Link> links;

    public NetworkGraph() {
        this.routers = new ArrayList<>();
        this.links = new ArrayList<>();
    }

    public void addRouter(Router router) {
        routers.add(router);
    }

    public void addLink(Router r1, Router r2, int cost) {
        Link newLink = new Link(r1, r2, cost);
        links.add(newLink);
        
        // Add each router to the other's neighbor list
        r1.neighbors.put(r2, cost);
        r2.neighbors.put(r1, cost);

        // Update direct routes in routing tables so UI shows correct costs
        r1.ensureRouteToNeighbor(r2, cost);
        r2.ensureRouteToNeighbor(r1, cost);
    }
    
    // This is where your algorithm logic will go
    public void runDistanceVector() {
        // ... Logic for DV (see Part 3) ...
    }

    public void runLinkState() {
        // ... Logic for LS (see Part 3) ...
    }

    // Accessors for other packages
    public List<Router> getRouters() {
        return routers;
    }

    public List<Link> getLinks() {
        return links;
    }
}
