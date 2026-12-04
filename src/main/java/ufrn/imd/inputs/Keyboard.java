package ufrn.imd.inputs;

import ufrn.imd.core.Controls;

public class Keyboard {
  //@ spec_public
  private boolean left;

  //@ spec_public
  private boolean right;

  //@ spec_public
  private boolean down;

  //@ spec_public
  private int lastDirection;

  //@ spec_public
  private long leftExpires;

  //@ spec_public
  private long rightExpires;

  //@ spec_public
  private long downExpires;

  //@ spec_public
  private boolean jump;

  //@ spec_public
  private boolean attack;

  //@ spec_public
  private boolean exit;

  //@ public invariant -1 <= this.lastDirection <= 1;
  //@ public initially !this.exit;
  //@ public constraint \old(this.exit) ==> this.exit;

  //@ public normal_behavior
  //@  requires now <= Long.MAX_VALUE - Keys.MOVEMENT_PULSE_NANOS;
  //@  ensures (key.code() == 3 && key.event() != KeyEvent.RELEASE) ==> this.exit;
  //@  assignable this.left, this.right, this.down, this.lastDirection,
  //@    this.leftExpires, this.rightExpires, this.downExpires,
  //@    this.jump, this.attack, this.exit;
  public void accept(Key key, long now) {
    boolean released = key.event() == KeyEvent.RELEASE;
    long expires = key.event() == KeyEvent.TEXT ? now + Keys.MOVEMENT_PULSE_NANOS : Long.MAX_VALUE;

    if (key.is(3) && !released)
      this.exit = true;

    switch (key.code()) {
      case 'a':
        this.left = !released;
        this.leftExpires = expires;
        if (!released)
          this.lastDirection = -1;
        break;
      case 'd':
        this.right = !released;
        this.rightExpires = expires;
        if (!released)
          this.lastDirection = 1;
        break;
      case 's':
        this.down = !released;
        this.downExpires = expires;
        break;
      case 'k':
        if (!released && key.event() != KeyEvent.REPEAT)
          this.jump = true;
        break;
      case 'j':
        if (!released)
          this.attack = true;
        break;
      default:
        break;
    }
  }

  //@ public normal_behavior
  //@  ensures -1 <= \result.horizontal() <= 1;
  //@  ensures \result.jump() == \old(this.jump);
  //@  ensures \result.attack() == \old(this.attack);
  //@  ensures !this.jump;
  //@  ensures !this.attack;
  //@  assignable this.left, this.right, this.down, this.jump, this.attack;
  public Controls poll(long now) {
    this.left &= now < this.leftExpires;
    this.right &= now < this.rightExpires;
    this.down &= now < this.downExpires;

    int horizontal = this.left && this.right ? this.lastDirection : this.left ? -1 : this.right ? 1 : 0;
    Controls controls = new Controls(horizontal, this.jump, this.attack, this.down);

    this.jump = false;
    this.attack = false;
    return controls;
  }

  public Controls read(KeyListener listener) {
    long now = System.nanoTime();

    for (Key key = listener.poll(); key.isValid(); key = listener.poll())
      this.accept(key, now);

    return this.poll(now);
  }

  //@ public normal_behavior
  //@  ensures \result == this.exit;
  //@ spec_pure
  public boolean isExitRequested() {
    return this.exit;
  }
}
