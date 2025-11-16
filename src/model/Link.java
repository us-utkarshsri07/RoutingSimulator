package com.simulator.model;

//Represents a link between two routers
public class Link {
 public Router router1;
 public Router router2;
 public int cost;

 public Link(Router router1, Router router2, int cost) {
     this.router1 = router1;
     this.router2 = router2;
     this.cost = cost;
 }
}