package ufrn.imd.core.nodes;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import ufrn.imd.core.Controls;
import ufrn.imd.core.abstractions.Fighter;
import ufrn.imd.core.abstractions.Node2D;
import ufrn.imd.core.enums.Direction;
import ufrn.imd.core.physics.CollisionMap;
import ufrn.imd.core.physics.Physics;
import ufrn.imd.core.physics.Vector2;

public class Sword extends Node2D {
  //@ spec_public
  private final Fighter owner;

  private final SwordTip tip;

  //@ spec_public
  private final Set<Fighter> hitTargets;

  //@ spec_public
  private List<Vector2> cells;

  private boolean wasAttacking;

  //@ public invariant owner != null && \invariant_for(owner);

  //@ public normal_behavior
  //@ requires Integer.MIN_VALUE <= (
  //@   owner.position.x() + 2 * owner.facing.step()
  //@ ) <= Integer.MAX_VALUE;
  //@ ensures this.owner == owner;
  //@ ensures position.x() == owner.position.x() + owner.facing.step();
  //@ ensures position.y() == owner.position.y();
  //@ ensures layer == 0;
  //@ ensures \invariant_for(this);
  //@ ensures !freeIsPending;
  //@ ensures children.size() == 0;
  //@ ensures parent == null;
  //@ pure helper
  public Sword(Fighter owner) {
    super(owner.getPosition().sum(owner.getFacing().step(), 0));
    this.owner = owner;
    this.tip = new SwordTip(this);
    this.hitTargets = new HashSet<>();
    this.cells = List.of();
  }

  //@ public normal_behavior
  //@ ensures \result == this.owner;
  //@ pure
  public Fighter getOwner() {
    return this.owner;
  }

  //@ public normal_behavior
  //@ ensures \result == this.cells;
  //@ pure
  public List<Vector2> getCells() {
    return this.cells;
  }

  //@ public normal_behavior
  //@ ensures \result == !\old(this.hitTargets.contains(target));
  //@ ensures this.hitTargets.contains(target);
  //@ ensures !\result ==> this.hitTargets.values == \old(this.hitTargets.values);
  //@ ensures \result ==> this.hitTargets.values.length == \old(this.hitTargets.values.length) + 1;
  //@ assignable this.hitTargets.values;
  public boolean markHit(Fighter target) {
    return this.hitTargets.add(target);
  }

  @Override
  public void process(Controls controls, Physics physics) {
    this.position = this.owner.getPosition().sum(this.getFacing().step(), 0);
    boolean attacking = this.owner.isAttacking();
    if (attacking && !this.wasAttacking)
      this.hitTargets.clear();
    this.wasAttacking = attacking;
    this.cells = attacking ? this.reachableCells(physics.getCollisionMap()) : List.of();
    this.updateTip(this.cells);
  }

  private List<Vector2> reachableCells(CollisionMap collisions) {
    if (collisions.isSolid(this.position))
      return List.of();

    Vector2 tipPosition = this.position.sum(this.getFacing().step(), 0);
    if (collisions.isSolid(tipPosition))
      return List.of(this.position);

    return List.of(this.position, tipPosition);
  }

  private void updateTip(List<Vector2> cells) {
    this.removeChild(this.tip);
    this.tip.setPosition(this.position.sum(this.getFacing().step(), 0));
    if (cells.size() == 2)
      this.addChild(this.tip);
  }

  //@ public normal_behavior
  //@ requires \invariant_for(owner);
  //@ ensures \result == owner.facing;
  //@ spec_pure
  public Direction getFacing() {
    return this.owner.getFacing();
  }

  //@ also
  //@ public normal_behavior
  //@ ensures this.owner.isAttacking() ==> \result == '-';
  //@ ensures !this.owner.isAttacking() && this.getFacing() == Direction.LEFT ==> \result == '\\';
  //@ ensures !this.owner.isAttacking() && this.getFacing() == Direction.RIGHT ==> \result == '/';
  //@ pure
  @Override
  public char getShape() {
    if (this.owner.isAttacking())
      return '-';
    return this.getFacing() == Direction.LEFT ? '\\' : '/';
  }
}
