package ufrn.imd.core.components;

import ufrn.imd.core.constants.Jumps;
import ufrn.imd.core.constants.Ticks;

public class JumpComponent {
  //@ spec_public
  private double bufferedSeconds;

  //@ spec_public
  private double coyoteSeconds;

  //@ public invariant 0.0 <= bufferedSeconds <= Double.MAX_VALUE;
  //@ public invariant 0.0 <= coyoteSeconds <= Double.MAX_VALUE;

  //@ public normal_behavior
  //@  assignable this.bufferedSeconds, this.coyoteSeconds;
  //@  ensures (requested && grounded) ==> \result;
  //@  ensures this.bufferedSeconds >= 0.0;
  //@  ensures this.coyoteSeconds >= 0.0;
  public boolean canJump(
    boolean requested,
    boolean grounded
  ) {
    this.bufferedSeconds = requested ? Jumps.INPUT_BUFFER_SECONDS
      : Math.max(0.0, this.bufferedSeconds - Ticks.STEP_SECONDS);

    this.coyoteSeconds = grounded ? Jumps.COYOTE_SECONDS
      : Math.max(0.0, this.coyoteSeconds - Ticks.STEP_SECONDS);

    if (this.bufferedSeconds <= Ticks.TIME_EPSILON || this.coyoteSeconds <= Ticks.TIME_EPSILON)
      return false;

    this.bufferedSeconds = 0.0;
    this.coyoteSeconds = 0.0;
    return true;
  }
}
