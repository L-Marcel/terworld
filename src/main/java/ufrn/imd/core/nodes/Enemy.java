package ufrn.imd.core.nodes;

import java.util.Optional;
import ufrn.imd.core.Controls;
import ufrn.imd.core.abstractions.Body2D;
import ufrn.imd.core.abstractions.Fighter;
import ufrn.imd.core.components.AttackComponent;
import ufrn.imd.core.constants.Attacks;
import ufrn.imd.core.constants.Forces;
import ufrn.imd.core.constants.Health;
import ufrn.imd.core.enums.Direction;
import ufrn.imd.core.physics.CollisionMap;
import ufrn.imd.core.physics.Physics;
import ufrn.imd.core.physics.Vector2;

public class Enemy extends Fighter {
  //@ private represents immune = false;

  //@ public normal_behavior
  //@  requires Integer.MIN_VALUE + 6 <= position.x() <= Integer.MAX_VALUE - 6;
  //@  requires Integer.MIN_VALUE + 6 <= position.y() <= Integer.MAX_VALUE - 6;
  //@  ensures this.position == position;
  //@ pure
  public Enemy(Vector2 position) {
    super(
      position, 1,
      Health.ENEMY_MAX_HP,
      new AttackComponent(
        Attacks.ENEMY_PREPARATION_SECONDS,
        Attacks.ENEMY_ACTIVE_SECONDS,
        Attacks.ENEMY_RECOVERY_SECONDS
      )
    );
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
    if (!this.canAttack()) {
      this.setHorizontalSpeed(0);
      super.process(controls, physics);
      return;
    }

    CollisionMap collisions = physics.getCollisionMap();
    boolean attacking = this.attackIfPlayerInRange(collisions);
    this.patrol(physics, attacking);
    super.process(controls, physics);

    if (!attacking)
      this.attackIfPlayerInRange(collisions);
  }

  //@ private normal_behavior
  //@  requires Integer.MIN_VALUE + 1 <= this.position.x() <= Integer.MAX_VALUE - 1;
  //@  requires !this.freeIsPending ==> Integer.MIN_VALUE <= this.position.y() + 1 <= Integer.MAX_VALUE;
  //@  ensures attacking ==>
  //@    this.movement.horizontalSpeed == 0.0 && this.facing == \old(this.facing);
  //@  ensures this.freeIsPending ==>
  //@    this.movement.horizontalSpeed == 0.0 && this.facing == \old(this.facing);
  //@  assignable this.facing, this.horizontalMovement;
  private void patrol(Physics physics, boolean attacking) {
    double speed = 0;
    if (!attacking && physics.isGrounded(this)) {
      CollisionMap collisions = physics.getCollisionMap();
      Vector2 next = this.position.sum(this.getFacing().step(), 0);

      if (collisions.isBlocked(next, this)
        || collisions.isDangerous(next)
        || !collisions.isSolid(next.sum(0, 1)))
        this.face(this.getFacing().opposite());
      else
        speed = this.getFacing().step() * Forces.ENEMY_SPEED;
    }

    this.setHorizontalSpeed(speed);
  }

  //@ private normal_behavior
  //@  requires Integer.MIN_VALUE + 2 <= this.position.x() <= Integer.MAX_VALUE - 2;
  //@  ensures \result ==> !this.canAttack();
  //@  ensures !\result ==> this.facing == \old(this.facing);
  //@  assignable this.facing, this.attackState;
  private boolean attackIfPlayerInRange(CollisionMap collisions) {
    //@ loop_invariant 0 <= \count <= Direction.values().length;
    //@ loop_invariant this.facing == \old(this.facing);
    //@ loop_assignable this.facing, this.attackState;
    //@ decreases Direction.values().length - \count;
    for (Direction direction : Direction.values()) {
      //@ loop_invariant 1 <= distance <= 3;
      //@ loop_invariant this.facing == \old(this.facing);
      //@ loop_assignable distance, this.facing, this.attackState;
      //@ decreases 3 - distance;
      for (int distance = 1; distance <= 2; distance++) {
        Vector2 position = this.position.sum(direction.step() * distance, 0);

        if (collisions.isSolid(position))
          break;

        Optional<Body2D> target = collisions.getBodyAt(position, this);
        if (target.isPresent() && target.get() instanceof Player) {
          this.face(direction);
          this.attack();
          return true;
        }
      }
    }

    return false;
  }

  //@ also
  //@  public normal_behavior
  //@    ensures this.isPreparing() ==> \result == 'e';
  //@    ensures !this.isPreparing() ==> \result == 'E';
  //@ spec_pure
  @Override
  public char getShape() {
    return this.isPreparing() ? 'e' : 'E';
  }
}
