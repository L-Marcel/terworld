package ufrn.imd.core.abstractions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import ufrn.imd.core.Controls;
import ufrn.imd.core.physics.Physics;

public abstract class Node {
  //@ public model \datagroup processState;
  //@ public model \datagroup state; //@ in processState;

  //@ spec_public
  private final List<Node> children;

  //@ spec_public
  private boolean freeIsPending; //@ in state;

  //@ spec_public
  //@ nullable
  private Node parent;

  //@ private invariant children.size() >= 0;
  //@ private invariant \typeof(children) == \type(ArrayList<Node>);
  //@ public initially !freeIsPending;
  //@ public initially parent == null;
  //@ public constraint \old(freeIsPending) ==> freeIsPending;

  //@ protected normal_behavior
  //@  ensures freeIsPending == false;
  //@  ensures children.size() == 0;
  //@  ensures \fresh(children);
  //@  ensures parent == null;
  //@ pure
  protected Node() {
    this.freeIsPending = false;
    this.children = new ArrayList<>(0);
  }

  //@ public normal_behavior
  //@  ensures freeIsPending == true;
  //@  assignable this.freeIsPending;
  public final void queueFree() {
    this.freeIsPending = true;
  }

  //@ public normal_behavior
  //@  ensures \result == freeIsPending;
  //@ spec_pure helper
  public final boolean isFreePending() {
    return this.freeIsPending;
  }

  //@ public normal_behavior
  //@  requires node.parent != null;
  //@  requires \invariant_for(node.parent);
  //@  requires node.parent == this || node.parent.children != this.children;
  //@  ensures (\old(node.parent) != this) ==> (
  //@    !\exists int i; 0 <= i < \old(node.parent).children.size();
  //@      \old(node.parent).children.get(i) == node
  //@    );
  //@  ensures node.parent == this;
  //@  ensures children.size() > 0;
  //@  ensures this.children.get(this.children.size() - 1) == node;
  //@  assignable children.values,
  //@    node.parent, node.parent.children.values,
  //@    this.children.values;
  //@ also
  //@  public normal_behavior
  //@    requires node.parent == null;
  //@    ensures node.parent == this;
  //@    ensures children.size() > 0;
  //@    ensures children.size() == \old(children.size()) + 1;
  //@    ensures this.children.get(this.children.size() - 1) == node;
  //@    assignable children.values, node.parent,
  //@      this.children.values;
  public final void addChild(Node node) {
    if (node.parent != null)
      node.parent.removeChild(node);
    this.children.add(node);
    node.parent = this;
  }

  //@ public normal_behavior
  //@  ensures !this.children.contains(node);
  //@  ensures (
  //@    \exists int i; 0 <= i < \old(this.children.size());
  //@      \old(this.children.get(i)) == node
  //@    ) ==> node.parent == null;
  //@  ensures \forall \bigint i; 0 <= i < this.children.values.length;
  //@    \exists \bigint j; 0 <= j < \old(this.children.values.length);
  //@      this.children.values[i] == \old(this.children.values[j]);
  //@  assignable children.values, node.parent;
  public final void removeChild(Node node) {
    //@ ghost \bigint count = 0;
    //@ loop_invariant 0 <= count <= \old(this.children.size());
    //@ loop_invariant this.children.size() == \old(this.children.size()) - count;
    //@ loop_invariant (count > 0) ==> node.parent == null;
    //@ loop_invariant (count > 0) || (this.children.values == \old(this.children.values));
    //@ loop_invariant \forall \bigint i; 0 <= i < this.children.values.length;
    //@  \exists \bigint j; 0 <= j < \old(this.children.values.length);
    //@    this.children.values[i] == \old(this.children.values[j]);
    //@ loop_assignable this.children.values, 
    //@  node.parent, count;
    //@ decreases \old(this.children.size()) - count;
    while (this.children.remove(node)) {
      node.parent = null;
      //@ set count = count + 1;
    }
  }

  //@ public normal_behavior
  //@  ensures \fresh(\result);
  //@  ensures \result.value == this.parent;
  //@  assignable \nothing;
  public Optional<Node> getParent() {
    return Optional.ofNullable(this.parent);
  }

  //@ public normal_behavior
  //@  ensures \fresh(\result);
  //@  ensures \result.values == this.children.values;
  //@  ensures \result.size() == this.children.size();
  //@  ensures \forall int i; 0 <= i < \result.size();
  //@    \result.get(i) == this.children.get(i);
  //@ pure helper
  public List<Node> getChildren() {
    return Collections.unmodifiableList(this.children);
  }

  //@ public normal_behavior
  //@  assignable this.processState;
  public void process(Controls controls, Physics physics) {}
}
