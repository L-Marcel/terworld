package ufrn.imd.core.abstractions;

import ufrn.imd.core.components.AttackComponent;
import ufrn.imd.core.components.HealthComponent;
import ufrn.imd.core.enums.Direction;
import ufrn.imd.core.nodes.Sword;
import ufrn.imd.core.physics.Vector2;

public abstract class Fighter extends Body2D {
  //@ public model \datagroup attackState; //@ in processState;
  //@ public model boolean immune; //@ in state;

  //@ spec_public
  private Direction facing; //@ in processState;

  //@ spec_public
  private final HealthComponent health;
  //@ maps health.hp \into state;
  //@ maps health.hasProtection \into state;

  //@ spec_public
  private final AttackComponent attack;
  //@ maps attack.bufferedSeconds \into attackState;
  //@ maps attack.state \into attackState;
  //@ maps attack.remainingSeconds \into attackState;

  //@ spec_public
  private final Sword sword;

  //@ protected normal_behavior
  //@  requires Integer.MIN_VALUE + 6 <= position.x() <= Integer.MAX_VALUE - 6;
  //@  requires Integer.MIN_VALUE + 6 <= position.y() <= Integer.MAX_VALUE - 6;
  //@  ensures this.position == position;
  //@  ensures this.layer == layer;
  //@  ensures this.facing == Direction.RIGHT;
  //@  ensures \fresh(this.health);
  //@  ensures \fresh(this.sword);
  //@  ensures \fresh(children);
  //@  ensures \fresh(movement);
  //@  ensures this.health.hp == Math.max(1, maxHp);
  //@  ensures this.health.maxHp == Math.max(1, maxHp);
  //@  ensures !this.health.hasProtection;
  //@  ensures this.attack == attack;
  //@  ensures this.sword.owner == this;
  //@  ensures children.size() == 1;
  //@  ensures children.get(0) == this.sword;
  //@  ensures this.sword.parent == this;
  //@  ensures parent == null;
  //@  ensures !freeIsPending;
  //@  ensures movement.horizontalSpeed == 0.0;
  //@  ensures movement.verticalSpeed == 0.0;
  //@  ensures movement.horizontalDelay == 0.0;
  //@ pure
  protected Fighter(Vector2 position, int layer, int maxHp, AttackComponent attack) {
    super(position, layer);
    this.facing = Direction.RIGHT;
    this.health = new HealthComponent(maxHp);
    this.attack = attack;
    this.sword = new Sword(this);
    this.addChild(this.sword);
  }

  //@ public normal_behavior
  //@  ensures \result == facing;
  //@ spec_pure
  public final Direction getFacing() {
    return this.facing;
  }

  //@ protected normal_behavior
  //@  ensures this.facing == facing;
  //@  assignable this.facing;
  protected final void face(Direction facing) {
    if (facing != null)
      this.facing = facing;
  }

  //@ protected normal_behavior
  //@  ensures !canAttack();
  //@  assignable this.attackState;
  protected final void attack() {
    this.attack.request();
  }

  //@ public normal_behavior
  //@  ensures \result == this.attack.isIdle();
  //@ spec_pure
  public final boolean canAttack() {
    return this.attack.isIdle();
  }

  //@ public normal_behavior
  //@  ensures \result == this.attack.isPreparing();
  //@ spec_pure
  public final boolean isPreparing() {
    return this.attack.isPreparing();
  }

  //@ public normal_behavior
  //@  ensures \result == this.attack.isAttacking();
  //@ spec_pure
  public final boolean isAttacking() {
    return this.attack.isAttacking();
  }

  //@ public normal_behavior
  //@  ensures \result == this.health.hp;
  //@ spec_pure
  public final int getHp() {
    return this.health.getHp();
  }

  //@ public normal_behavior
  //@  ensures \result == this.health.maxHp;
  //@ spec_pure
  public final int getMaxHp() {
    return this.health.getMaxHp();
  }

  //@ public normal_behavior
  //@  ensures \result == (this.health.hp == 0);
  //@ spec_pure helper
  public final boolean isDead() {
    return this.health.isDead();
  }

  //@ public normal_behavior
  //@  ensures \result == this.health.hasProtection;
  //@ spec_pure
  public final boolean isProtected() {
    return this.health.isProtected();
  }

  //@ public normal_behavior
  //@  assignable health.hasProtection, attack.bufferedSeconds, attack.state, attack.remainingSeconds;
  //@ helper
  public final void beginTick() {
    this.health.beginTick();
    this.attack.beginTick();
  }

  //@ public normal_behavior
  //@  requires freeIsPending || health.hp <= 0 || health.hasProtection;
  //@  ensures health.hp == \old(health.hp);
  //@  ensures health.hasProtection == \old(health.hasProtection);
  //@  assignable \nothing;
  //@ also
  //@  public normal_behavior
  //@    requires !immune;
  //@    requires !freeIsPending;
  //@    requires health.hp > 1;
  //@    requires !health.hasProtection;
  //@    ensures health.hp == \old(health.hp) - 1;
  //@    ensures health.hasProtection;
  //@    ensures !freeIsPending;
  //@    ensures immune == \old(immune);
  //@    assignable this.state;
  //@ also
  //@  public normal_behavior
  //@    requires !immune;
  //@    requires !freeIsPending;
  //@    requires health.hp == 1;
  //@    requires !health.hasProtection;
  //@    ensures health.hp == 0;
  //@    ensures freeIsPending;
  //@    ensures immune == \old(immune);
  //@    assignable this.state;
  //@ also
  //@  public normal_behavior
  //@    requires immune;
  //@    ensures immune == \old(immune);
  //@    assignable this.state;
  public void takeDamage() {
    if (this.isFreePending() || !this.health.takeDamage())
      return;

    if (this.isDead())
      this.queueFree();
  }
}
