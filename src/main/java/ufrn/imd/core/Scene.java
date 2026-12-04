package ufrn.imd.core;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import ufrn.imd.core.abstractions.Node;
import ufrn.imd.core.physics.Physics;

public class Scene {
  //@ spec_public
  private final List<Node> roots;

  //@ public invariant \forall \bigint i; 0 <= i < roots.values.length;
  //@  roots.values[i] != null && roots.values[i] instanceof Node;

  //@ public normal_behavior
  //@  requires \forall \bigint i; 0 <= i < roots.values.length;
  //@    roots.values[i] != null && roots.values[i] instanceof Node;
  //@  ensures \fresh(this.roots);
  //@  ensures this.roots.values == roots.values;
  //@  ensures this.roots.size() == roots.size();
  //@ pure
  public Scene(List<Node> roots) {
    this.roots = new ArrayList<>(roots);
  }

  //@ public normal_behavior
  //@  ensures \invariant_for(physics);
  //@  assignable \everything;
  public void processRoots(Controls controls, Physics physics) {
    //@ loop_invariant 0 <= \count;
    //@ loop_invariant \invariant_for(this);
    //@ loop_invariant \invariant_for(physics);
    //@ loop_assignable \everything;
    for (Node node : this.roots) {
      if (!node.isFreePending())
        node.process(controls, physics);
    }
  }

  //@ public normal_behavior
  //@  ensures \invariant_for(physics);
  //@  assignable \everything;
  public void processChildren(Controls controls, Physics physics) {
    //@ loop_invariant 0 <= \count;
    //@ loop_invariant \invariant_for(this);
    //@ loop_invariant \invariant_for(physics);
    //@ loop_assignable \everything;
    for (Node node : this.roots) {
      if (!node.isFreePending()) {
        //@ loop_invariant 0 <= \count;
        //@ loop_invariant \invariant_for(this);
        //@ loop_invariant \invariant_for(physics);
        //@ loop_assignable \everything;
        for (Node child : node.getChildren())
          this.process(child, controls, physics);
      }
    }
  }

  //@ private normal_behavior
  //@  ensures \invariant_for(physics);
  //@  assignable \everything;
  private void process(Node node, Controls controls, Physics physics) {
    if (node.isFreePending())
      return;

    node.process(controls, physics);
    //@ loop_invariant 0 <= \count;
    //@ loop_invariant \invariant_for(this);
    //@ loop_invariant \invariant_for(physics);
    //@ loop_assignable \everything;
    for (Node child : node.getChildren())
      this.process(child, controls, physics);
  }

  //@ public behavior
  //@  assignable \everything;
  //@  signals_only RuntimeException;
  public void removeQueued() {
    Iterator<Node> nodes = this.roots.iterator();
    //@ loop_invariant \invariant_for(this);
    //@ loop_assignable \everything;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      this.removeQueuedChildren(node);
      if (node.isFreePending())
        nodes.remove();
    }
  }

  //@ private normal_behavior
  //@  assignable \everything;
  private void removeQueuedChildren(Node node) {
    //@ loop_invariant 0 <= \count;
    //@ loop_invariant \invariant_for(this);
    //@ loop_assignable \everything;
    for (Node child : new ArrayList<>(node.getChildren())) {
      this.removeQueuedChildren(child);
      if (child.isFreePending())
        node.removeChild(child);
    }
  }

  //@ public normal_behavior
  //@  ensures this.roots.values.length == 0 ==> \result.values.length == 0;
  //@  ensures \forall \bigint i; 0 <= i < \result.values.length;
  //@    \result.values[i] != null && \result.values[i] instanceof Node
  //@    && !((Node) \result.values[i]).freeIsPending;
  //@  ensures \forall \bigint i; 0 <= i < this.roots.values.length;
  //@    !((Node) this.roots.values[i]).freeIsPending ==> (
  //@      \exists \bigint j; 0 <= j < \result.values.length;
  //@        \result.values[j] == this.roots.values[i]
  //@    );
  //@ spec_pure
  public List<Node> getNodes() {
    List<Node> nodes = new ArrayList<>();
    //@ loop_invariant 0 <= \count;
    //@ loop_invariant \count == 0 || \count <= this.roots.values.length;
    //@ loop_invariant \count == 0 ==> nodes.values.length == 0;
    //@ loop_invariant \fresh(nodes);
    //@ loop_invariant nodes != this.roots;
    //@ loop_invariant \forall \bigint i; 0 <= i < nodes.values.length;
    //@  nodes.values[i] != null && nodes.values[i] instanceof Node
    //@  && !((Node) nodes.values[i]).freeIsPending;
    //@ loop_invariant \forall \bigint i; 0 <= i < \count;
    //@  !((Node) this.roots.values[i]).freeIsPending ==> (
    //@    \exists \bigint j; 0 <= j < nodes.values.length;
    //@      nodes.values[j] == this.roots.values[i]
    //@  );
    //@ loop_assignable nodes.values;
    //@ decreases this.roots.values.length - \count;
    for (Node root : this.roots)
      this.collect(root, nodes);
    return List.copyOf(nodes);
  }

  //@ private normal_behavior
  //@  requires \forall \bigint i; 0 <= i < nodes.values.length;
  //@    nodes.values[i] != null && nodes.values[i] instanceof Node
  //@    && !((Node) nodes.values[i]).freeIsPending;
  //@  ensures nodes.values.length >= \old(nodes.values.length);
  //@  ensures \forall \bigint i; 0 <= i < \old(nodes.values.length);
  //@    nodes.values[i] == \old(nodes.values[i]);
  //@  ensures \forall \bigint i; 0 <= i < nodes.values.length;
  //@    nodes.values[i] != null && nodes.values[i] instanceof Node
  //@    && !((Node) nodes.values[i]).freeIsPending;
  //@  ensures node.freeIsPending ==> nodes.values == \old(nodes.values);
  //@  ensures !node.freeIsPending ==> (
  //@    nodes.values.length > \old(nodes.values.length)
  //@    && nodes.values[\old(nodes.values.length)] == node
  //@    );
  //@  assignable nodes.values;
  //@ helper
  private void collect(Node node, List<Node> nodes) {
    if (node.isFreePending())
      return;

    nodes.add(node);
    //@ ghost int children = node.children.size();
    //@ loop_invariant 0 <= \count;
    //@ loop_invariant \count == 0 || \count <= children;
    //@ loop_invariant nodes.values.length > \old(nodes.values.length);
    //@ loop_invariant \forall \bigint i; 0 <= i < \old(nodes.values.length);
    //@  nodes.values[i] == \old(nodes.values[i]);
    //@ loop_invariant nodes.values[\old(nodes.values.length)] == node;
    //@ loop_invariant \forall \bigint i; 0 <= i < nodes.values.length;
    //@  nodes.values[i] != null && nodes.values[i] instanceof Node
    //@  && !((Node) nodes.values[i]).freeIsPending;
    //@ loop_assignable nodes.values;
    //@ decreases children - \count;
    for (Node child : node.getChildren())
      this.collect(child, nodes);
  }
}
