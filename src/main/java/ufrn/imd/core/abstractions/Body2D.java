package ufrn.imd.core.abstractions;

import ufrn.imd.core.Controls;
import ufrn.imd.core.components.MovementComponent;
import ufrn.imd.core.physics.Physics;
import ufrn.imd.core.physics.Vector2;

public abstract class Body2D extends Node2D {
  //@ public model \datagroup horizontalMovement; //@ in processState;
  //@ public model \datagroup verticalMovement; //@ in processState;

  //@ spec_public
  private final MovementComponent movement;
  //@ maps movement.horizontalSpeed \into horizontalMovement;
  //@ maps movement.horizontalDelay \into horizontalMovement;
  //@ maps movement.verticalSpeed \into verticalMovement;

  //@ public invariant Integer.MIN_VALUE + 6 <= this.position.x() <= Integer.MAX_VALUE - 6;
  //@ public invariant Integer.MIN_VALUE + 6 <= this.position.y() <= Integer.MAX_VALUE - 6;

  //@ protected normal_behavior
  //@  requires Integer.MIN_VALUE + 6 <= position.x() <= Integer.MAX_VALUE - 6;
  //@  requires Integer.MIN_VALUE + 6 <= position.y() <= Integer.MAX_VALUE - 6;
  //@  ensures this.position == position;
  //@  ensures this.layer == layer;
  //@  ensures !freeIsPending;
  //@  ensures children.size() == 0;
  //@  ensures \fresh(children);
  //@  ensures parent == null;
  //@  ensures \fresh(this.movement);
  //@  ensures this.movement.horizontalSpeed == 0.0;
  //@  ensures this.movement.verticalSpeed == 0.0;
  //@  ensures this.movement.horizontalDelay == 0.0;
  //@ pure
  protected Body2D(Vector2 position, int layer) {
    super(position, layer);
    this.movement = new MovementComponent();
  }

  //@ protected normal_behavior
  //@  ensures this.movement.verticalSpeed == ufrn.imd.core.constants.Forces.JUMP_SPEED;
  //@  assignable this.verticalMovement;
  protected final void jump() {
    this.movement.jump();
  }

  //@ protected normal_behavior
  //@  ensures (\old(this.movement.verticalSpeed) > ufrn.imd.core.constants.Forces.DROP_SPEED) ==>
  //@    this.movement.verticalSpeed == \old(this.movement.verticalSpeed);
  //@  ensures (\old(this.movement.verticalSpeed) <= ufrn.imd.core.constants.Forces.DROP_SPEED) ==>
  //@    this.movement.verticalSpeed == ufrn.imd.core.constants.Forces.DROP_SPEED;
  //@  assignable this.verticalMovement;
  protected final void drop() {
    this.movement.drop();
  }

  //@ private normal_behavior
  //@  ensures -1 <= \result.x() <= 1;
  //@  ensures -1 <= \result.y() <= 1;
  //@  ensures (\result.y() == 0) <==> (this.movement.verticalSpeed == 0.0);
  //@  assignable this.horizontalMovement, this.verticalMovement;
  private Vector2 stepMovement(boolean grounded) {
    return this.movement.step(grounded);
  }

  //@ private normal_behavior
  //@  ensures this.movement.verticalSpeed == 0.0;
  //@  assignable this.verticalMovement;
  private void stopVertical() {
    this.movement.stopVertical();
  }

  //@ also
  //@  public normal_behavior
  //@    ensures \old(this.position.x()) - 1 <= this.position.x() <= \old(this.position.x()) + 1;
  //@    ensures \old(this.position.y()) - 1 <= this.position.y() <= \old(this.position.y()) + 1;
  //@    ensures (!this.freeIsPending && this.position.y() == \old(this.position.y())) ==>
  //@      this.movement.verticalSpeed == 0.0;
  //@    assignable this.processState;
  @Override
  public void process(Controls controls, Physics physics) {
    Vector2 displacement = this.stepMovement(physics.isGrounded(this));
    Vector2 previous = this.position;
    this.position = physics.move(this, displacement);

    if (this.isFreePending())
      return;

    if (this.position.y() - previous.y() != displacement.y()
      || physics.isGrounded(this) && this.getVerticalSpeed() >= 0)
      this.stopVertical();
  }

  //@ protected normal_behavior
  //@  requires -Double.MAX_VALUE <= speed <= Double.MAX_VALUE;
  //@  ensures this.movement.horizontalSpeed == speed;
  //@  assignable this.horizontalMovement;
  protected final void setHorizontalSpeed(double speed) {
    this.movement.setHorizontalSpeed(speed);
  }

  //@ public normal_behavior
  //@  ensures \result == this.movement.verticalSpeed;
  //@ pure
  public final double getVerticalSpeed() {
    return this.movement.getVerticalSpeed();
  }
}
