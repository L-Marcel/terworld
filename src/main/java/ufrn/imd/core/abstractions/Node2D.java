package ufrn.imd.core.abstractions;

import ufrn.imd.core.physics.Vector2;

public abstract class Node2D extends Node {
  //@ spec_public
  protected int layer;

  //@ spec_public
  protected Vector2 position; //@ in processState;

  //@ public represents canProcess =
  //@   Integer.MIN_VALUE + 3 <= this.position.x() <= Integer.MAX_VALUE - 3
  //@   && Integer.MIN_VALUE + 1 <= this.position.y() <= Integer.MAX_VALUE - 2;

  //@ protected normal_behavior
  //@ ensures this.position == position;
  //@ ensures this.layer == 0;
  //@ ensures !freeIsPending;
  //@ ensures children.size() == 0;
  //@ ensures \fresh(children);
  //@ ensures parent == null;
  //@ pure
  protected Node2D(Vector2 position) {
    this(position, 0);
  }

  //@ protected normal_behavior
  //@ ensures this.position == position;
  //@ ensures this.layer == layer;
  //@ ensures !freeIsPending;
  //@ ensures children.size() == 0;
  //@ ensures \fresh(children);
  //@ ensures parent == null;
  //@ pure
  protected Node2D(Vector2 position, int layer) {
    super();
    this.position = position;
    this.layer = layer;
  }

  //@ public normal_behavior
  //@ ensures \result == this.layer;
  //@ pure
  public int getLayer() {
    return this.layer;
  }

  //@ public normal_behavior
  //@ ensures \result == this.position;
  //@ pure helper
  public Vector2 getPosition() {
    return this.position;
  }

  //@ public normal_behavior
  //@ spec_pure
  public abstract char getShape();
}
