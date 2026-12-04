package ufrn.imd;

import java.util.concurrent.locks.LockSupport;
import ufrn.imd.core.constants.Ticks;

public class Clock {
  //@ spec_public
  private final long intervalNanos;

  //@ spec_public
  private long nextTick;

  //@ public invariant this.intervalNanos >= 1;

  //@ public normal_behavior
  //@  requires !Double.isNaN(ticksPerSecond);
  //@  ensures this.intervalNanos >= 1;
  //@  assignable System.nanoTime;
  //@ code_java_math
  public Clock(double ticksPerSecond) {
    this.intervalNanos = Math.max(
      1,
      Math.round(
        1_000_000_000.0 /
          Math.max(1, ticksPerSecond)
      )
    );

    this.nextTick = System.nanoTime();
  }

  //@ public normal_behavior
  //@  ensures !\result ==> this.nextTick == \old(this.nextTick);
  //@  assignable this.nextTick, System.nanoTime;
  //@ code_java_math
  public boolean isTick() {
    long now = System.nanoTime();
    if (now < this.nextTick)
      return false;

    if (now - this.nextTick > this.intervalNanos * Ticks.MAX_CATCH_UP_STEPS)
      this.nextTick = now;

    this.nextTick += this.intervalNanos;
    return true;
  }

  public void awaitNextTick() {
    while (!Thread.currentThread().isInterrupted()) {
      long remaining = this.nextTick - System.nanoTime();
      if (remaining <= 0)
        return;
      LockSupport.parkNanos(remaining);
    }
  }
}
