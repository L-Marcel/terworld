package ufrn.imd;

import java.util.concurrent.locks.LockSupport;
import ufrn.imd.core.constants.Ticks;

public class Clock {
  //@ spec_public
  private final long intervalNanos;

  //@ spec_public
  private long nextTick;

  //@ public invariant 1 <= this.intervalNanos <= 1_000_000_000L;

  //@ public normal_behavior
  //@  requires !Double.isNaN(ticksPerSecond);
  //@  ensures 1 <= this.intervalNanos <= 1_000_000_000L;
  //@  assignable System.nanoTime;
  public Clock(double ticksPerSecond) {
    this.intervalNanos = Math.min(
      1_000_000_000L,
      Math.max(
        1L,
        Math.round(
          1_000_000_000.0 /
            Math.max(1, ticksPerSecond)
        )
      )
    );

    this.nextTick = System.nanoTime();
  }

  //@ public normal_behavior
  //@  ensures !\result ==> this.nextTick == \old(this.nextTick);
  //@  assignable this.nextTick, System.nanoTime;
  public boolean isTick() {
    long now = System.nanoTime();
    if (now < this.nextTick)
      return false;

    long maxCatchUp = this.intervalNanos * Ticks.MAX_CATCH_UP_STEPS;
    if (this.nextTick < Long.MAX_VALUE - maxCatchUp && now > this.nextTick + maxCatchUp)
      this.nextTick = now;

    if (this.nextTick <= Long.MAX_VALUE - this.intervalNanos)
      this.nextTick += this.intervalNanos;
    else
      this.nextTick = Long.MAX_VALUE;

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
