package ufrn.imd.core.nodes;

import ufrn.imd.core.Controls;
import ufrn.imd.core.abstractions.Fighter;
import ufrn.imd.core.components.AttackComponent;
import ufrn.imd.core.components.JumpComponent;
import ufrn.imd.core.constants.Attacks;
import ufrn.imd.core.constants.Forces;
import ufrn.imd.core.constants.Health;
import ufrn.imd.core.enums.Direction;
import ufrn.imd.core.physics.Physics;
import ufrn.imd.core.physics.Vector2;

public class Player extends Fighter {
  //@ spec_public
  private boolean levelCompleted = false; //@ in immune;
  //@ private represents immune = this.levelCompleted;

  //@ public model \datagroup jumpState; //@ in processState;

  //@ spec_public
  private final JumpComponent jump;
  //@ maps jump.bufferedSeconds \into jumpState;
  //@ maps jump.coyoteSeconds \into jumpState;

  //@ public initially !levelCompleted;
  //@ public constraint \old(levelCompleted) ==> levelCompleted;

  //@ public normal_behavior
  //@  requires Integer.MIN_VALUE + 6 <= position.x() <= Integer.MAX_VALUE - 6;
  //@  requires Integer.MIN_VALUE + 6 <= position.y() <= Integer.MAX_VALUE - 6;
  //@  ensures this.position == position;
  //@  ensures !this.levelCompleted;
  //@ pure
  public Player(Vector2 position) {
    super(
      position, 2,
      Health.PLAYER_MAX_HP, new AttackComponent(
        Attacks.PLAYER_PREPARATION_SECONDS, Attacks.PLAYER_ACTIVE_SECONDS, Attacks.PLAYER_RECOVERY_SECONDS
      )
    );
    this.jump = new JumpComponent();
  }

  //@ public normal_behavior
  //@  ensures \result == this.levelCompleted;
  //@ spec_pure
  public boolean hasCompletedLevel() {
    return this.levelCompleted;
  }

  //@ public normal_behavior
  //@  ensures !this.isDead() ==> this.levelCompleted == true;
  //@  ensures this.isDead() ==> this.levelCompleted == \old(this.levelCompleted);
  //@  assignable this.levelCompleted, this.immune;
  public void completeLevel() {
    if (!this.isDead())
      this.levelCompleted = true;
  }

  //@ also
  //@  public normal_behavior
  //@    requires this.levelCompleted;
  //@    ensures health.hp == \old(health.hp);
  //@    ensures health.hasProtection == \old(health.hasProtection);
  //@    ensures freeIsPending == \old(freeIsPending);
  //@    ensures this.levelCompleted == \old(this.levelCompleted);
  //@    assignable \nothing;
  //@ also
  //@  public normal_behavior
  //@    requires !this.levelCompleted;
  //@    ensures this.levelCompleted == \old(this.levelCompleted);
  //@    assignable this.state;
  @Override
  public void takeDamage() {
    if (!this.hasCompletedLevel())
      super.takeDamage();
  }

  //@ private normal_behavior
  //@  ensures (requested && grounded) ==> \result;
  //@  assignable this.jumpState;
  private boolean canJump(boolean requested, boolean grounded) {
    return this.jump.canJump(requested, grounded);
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
    this.setHorizontalSpeed(controls.horizontal() * Forces.PLAYER_SPEED);
    if (controls.horizontal() != 0)
      this.face(controls.horizontal() < 0 ? Direction.LEFT : Direction.RIGHT);

    boolean grounded = physics.isGrounded(this) && this.getVerticalSpeed() >= 0;
    if (this.canJump(controls.jump(), grounded))
      this.jump();
    if (controls.drop())
      this.drop();
    if (controls.attack())
      this.attack();

    super.process(controls, physics);
  }

  //@ also
  //@  public normal_behavior
  //@    ensures this.isProtected() ==> (\result == 'o');
  //@    ensures !this.isProtected() ==> (\result == 'O');
  //@ spec_pure
  @Override
  public char getShape() {
    return this.isProtected() ? 'o' : 'O';
  }
}
