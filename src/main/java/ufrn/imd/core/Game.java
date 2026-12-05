package ufrn.imd.core;

import java.util.LinkedList;
import java.util.Queue;
import ufrn.imd.core.constants.Levels;
import ufrn.imd.core.constants.Ticks;
import ufrn.imd.core.rendering.Window;

public class Game {
  //@ spec_public
  private boolean won = false;

  //@ spec_public
  private Queue<Level> levels;

  //@ spec_public
  private Level initialLevel;

  //@ spec_public
  private World world;

  //@ spec_public
  private double transitionSeconds;

  //@ public invariant this.initialLevel.canCopy();
  //@ public invariant 0 <= this.levels.values.length <= Integer.MAX_VALUE;
  //@ public invariant this.levels.isEmpty() <==> this.levels.values.length == 0;
  //@ public invariant \forall int i; 0 <= i < this.levels.values.length;
  //@  this.levels.values[i] != null
  //@  && this.levels.values[i] instanceof Level
  //@  && ((Level) this.levels.values[i]).canCopy();
  //@ public invariant 0.0 <= this.transitionSeconds;

  //@ public normal_behavior
  //@  ensures !this.won;
  //@  ensures this.levels.isEmpty();
  //@  ensures this.transitionSeconds == 0.0;
  //@ pure
  public Game() {
    this.initialLevel = Level.empty();
    this.levels = new LinkedList<>();
    this.world = new World(this.initialLevel);
  }

  //@ public normal_behavior
  //@  requires this.levels.isEmpty();
  //@  ensures this.won;
  //@  assignable this.won;
  //@ also
  //@  public normal_behavior
  //@    requires !this.levels.isEmpty();
  //@    ensures this.levels.size() == \old(this.levels.size()) - 1;
  //@    ensures this.transitionSeconds == 0.0;
  //@    ensures \fresh(this.world);
  //@    assignable this.levels.values, this.initialLevel, this.world, this.transitionSeconds;
  public void nextLevel() {
    if (this.levels.isEmpty()) {
      this.won = true;
      return;
    }

    this.initialLevel = this.levels.poll();
    this.world = new World(this.initialLevel);
    this.transitionSeconds = 0;
  }

  public void process(Controls controls) {
    if (this.won)
      return;

    if (this.world.isDead() || this.world.isCompleted())
      this.processTransition();
    else
      this.world.process(controls);

    this.world.redraw();
  }

  //@ private normal_behavior
  //@  requires this.world.isDead();
  //@  ensures this.transitionSeconds == 0.0 ==> \fresh(this.world);
  //@  ensures this.transitionSeconds > 0.0 ==> this.world == \old(this.world);
  //@  assignable this.world, this.transitionSeconds;
  //@ also
  //@  private normal_behavior
  //@    requires !this.world.isDead();
  //@    requires this.levels.isEmpty();
  //@    ensures this.world == \old(this.world);
  //@    ensures this.transitionSeconds >= \old(this.transitionSeconds);
  //@    assignable this.won, this.transitionSeconds;
  //@ also
  //@  private normal_behavior
  //@    requires !this.world.isDead();
  //@    requires !this.levels.isEmpty();
  //@    ensures this.transitionSeconds == 0.0 ==> \fresh(this.world);
  //@    ensures this.transitionSeconds == 0.0 ==> this.levels.size() == \old(this.levels.size()) - 1;
  //@    ensures this.transitionSeconds > 0.0 ==> this.world == \old(this.world);
  //@    ensures this.transitionSeconds > 0.0 ==> this.levels.values == \old(this.levels.values);
  //@    assignable this.levels.values, this.initialLevel, this.world, this.transitionSeconds;
  private void processTransition() {
    this.transitionSeconds += Ticks.STEP_SECONDS;
    double delay = this.world.isDead() ? Levels.DEFEAT_DELAY_SECONDS : Levels.COMPLETION_DELAY_SECONDS;
    if (this.transitionSeconds + Ticks.TIME_EPSILON >= delay) {
      if (this.world.isDead())
        this.restartLevel();
      else
        this.nextLevel();
    }
  }

  //@ private normal_behavior
  //@  ensures \fresh(this.world);
  //@  ensures this.transitionSeconds == 0.0;
  //@  assignable this.world, this.transitionSeconds;
  private void restartLevel() {
    this.world = new World(this.initialLevel);
    this.transitionSeconds = 0;
  }

  //@ public normal_behavior
  //@  requires this.world.render.level.player().position.x() >= 0;
  //@  requires this.world.render.level.player().position.y() >= 0;
  //@  ensures (columns <= 0 || rows <= 0) ==> (
  //@    \result.columns() == 0 && \result.rows() == 0 && \result.content().size() == 0
  //@    );
  //@  ensures (columns > 0 && rows > 0) ==> (
  //@    \result.columns() == columns && \result.rows() == rows
  //@    );
  //@ pure
  public Window getWindow(int columns, int rows) {
    return this.world.getWindow(columns, rows, this.won);
  }

  //@ public normal_behavior
  //@  ensures \result == this.won;
  //@ spec_pure
  public boolean isWon() {
    return this.won;
  }

  //@ public normal_behavior
  //@  requires 0 <= levels.values.length <= Integer.MAX_VALUE;
  //@  requires levels.isEmpty() <==> levels.values.length == 0;
  //@  requires \forall int i; 0 <= i < levels.values.length;
  //@    levels.values[i] != null
  //@    && levels.values[i] instanceof Level
  //@    && ((Level) levels.values[i]).canCopy();
  //@  ensures this.levels == levels;
  //@  ensures !this.won;
  //@  assignable this.levels, this.won;
  public void setLevels(Queue<Level> levels) {
    this.levels = levels;
    this.won = false;
  }
}
