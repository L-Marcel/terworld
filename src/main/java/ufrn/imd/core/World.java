package ufrn.imd.core;

import ufrn.imd.core.abstractions.Fighter;
import ufrn.imd.core.abstractions.Node;
import ufrn.imd.core.nodes.Player;
import ufrn.imd.core.physics.CollisionMap;
import ufrn.imd.core.physics.Physics;
import ufrn.imd.core.rendering.Render;
import ufrn.imd.core.rendering.Window;
import ufrn.imd.core.resolvers.CombatResolver;

public class World {
  //@ spec_public
  private final Player player;
  //@ spec_public
  private final Scene scene;
  //@ spec_public
  private final Physics physics;
  //@ spec_public
  private final Render render;
  //@ spec_public
  private final CombatResolver combat;

  //@ public invariant \invariant_for(this.scene);

  //@ public normal_behavior
  //@  requires initialLevel.canCopy();
  //@  ensures \fresh(this.player);
  //@  ensures \fresh(this.scene);
  //@  ensures \fresh(this.physics);
  //@  ensures \fresh(this.combat);
  //@  ensures \fresh(this.render);
  //@  ensures this.player.position == initialLevel.player().position;
  //@ pure
  public World(Level initialLevel) {
    Level level = initialLevel.copy();
    this.player = level.player();
    this.scene = new Scene(level.nodes());

    CollisionMap collisions = new CollisionMap(level, this.scene);
    this.physics = new Physics(collisions);
    this.combat = new CombatResolver(collisions);

    this.render = new Render(level, this.scene);
  }

  //@ public behavior
  //@  assignable \everything;
  //@  signals_only RuntimeException;
  public void process(Controls controls) {
    //@ loop_invariant 0 <= \count;
    //@ loop_invariant \invariant_for(this.scene);
    //@ loop_invariant \invariant_for(this.physics);
    //@ loop_assignable \everything;
    for (Node node : this.scene.getNodes()) {
      if (node instanceof Fighter fighter)
        fighter.beginTick();
    }

    this.scene.processRoots(controls, this.physics);
    this.scene.processChildren(controls, this.physics);
    this.combat.resolve(this.scene);
    this.scene.removeQueued();
  }

  //@ public normal_behavior
  //@  assignable this.render.map;
  public void redraw() {
    this.render.redraw();
  }

  //@ public normal_behavior
  //@  ensures \result == this.player.isDead();
  //@ spec_pure
  public boolean isDead() {
    return this.player.isDead();
  }

  //@ public normal_behavior
  //@  ensures \result == this.player.levelCompleted;
  //@ spec_pure
  public boolean isCompleted() {
    return this.player.hasCompletedLevel();
  }

  //@ public normal_behavior
  //@  requires 0 <= this.render.level.player().position.x() <= Integer.MAX_VALUE;
  //@  requires 0 <= this.render.level.player().position.y() <= Integer.MAX_VALUE;
  //@  ensures (columns <= 0 || rows <= 0) ==> (
  //@    \result.columns() == 0 && \result.rows() == 0 && \result.content().size() == 0
  //@    );
  //@  ensures (columns > 0 && rows > 0) ==> (
  //@    \result.columns() == columns && \result.rows() == rows
  //@    );
  //@ pure
  public Window getWindow(int columns, int rows, boolean won) {
    return this.render.getWindow(columns, rows, won);
  }
}
