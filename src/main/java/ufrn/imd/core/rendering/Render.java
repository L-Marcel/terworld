package ufrn.imd.core.rendering;

import java.util.ArrayList;
import java.util.List;
import ufrn.imd.core.Level;
import ufrn.imd.core.Scene;
import ufrn.imd.core.abstractions.Node;
import ufrn.imd.core.abstractions.Node2D;
import ufrn.imd.core.constants.Comparators;
import ufrn.imd.core.physics.Grid;

public class Render {
  //@ spec_public
  private final Level level;

  //@ spec_public
  private final Scene scene;

  //@ spec_public
  private final Camera camera;

  //@ spec_public
  private final Hud hud;

  //@ spec_public
  private Grid map;

  //@ public invariant \invariant_for(this.level.content);
  //@ public invariant \invariant_for(this.map);
  //@ public invariant this.map.width == this.level.content.width;
  //@ public invariant this.map.cells.length == this.level.content.cells.length;

  //@ public normal_behavior
  //@  requires \invariant_for(level.content);
  //@  ensures this.level == level;
  //@  ensures this.scene == scene;
  //@  ensures \fresh(this.camera);
  //@  ensures \fresh(this.hud);
  //@  ensures \fresh(this.map);
  //@ pure
  public Render(Level level, Scene scene) {
    this.level = level;
    this.scene = scene;
    this.camera = new Camera();
    this.hud = new Hud();
    this.reset();
  }

  //@ public normal_behavior
  //@  ensures \fresh(this.map);
  //@  assignable this.map;
  public void redraw() {
    this.reset();
    List<Node2D> visible = new ArrayList<>();

    //@ loop_invariant 0 <= \count;
    //@ loop_invariant \fresh(visible);
    //@ loop_invariant \forall \bigint i; 0 <= i < visible.values.length;
    //@  visible.values[i] != null && visible.values[i] instanceof Node2D;
    //@ loop_assignable visible.values;
    for (Node node : this.scene.getNodes()) {
      if (node instanceof Node2D node2d)
        visible.add(node2d);
    }

    visible.sort(Comparators.BY_LAYER);
    //@ loop_invariant 0 <= \count <= visible.values.length;
    //@ loop_invariant \invariant_for(this.map);
    //@ loop_assignable this.map.cells[*][*];
    //@ decreases visible.values.length - \count;
    for (Node2D node : visible)
      this.map.put(node.getPosition(), node.getShape());
  }

  //@ private normal_behavior
  //@  requires \invariant_for(this.level.content);
  //@  ensures \fresh(this.map);
  //@  ensures \fresh(this.map.cells);
  //@  ensures \forall int i; 0 <= i < this.map.cells.length;
  //@    \fresh(this.map.cells[i]);
  //@  ensures \invariant_for(this.map);
  //@  ensures this.map.width == this.level.content.width;
  //@  ensures this.map.cells.length == this.level.content.cells.length;
  //@  assignable this.map;
  //@ helper
  private void reset() {
    this.map = this.level.content().copy();
  }

  //@ public normal_behavior
  //@  requires this.level.player.position.x() >= 0;
  //@  requires this.level.player.position.y() >= 0;
  //@  ensures (columns <= 0 || rows <= 0) ==> (
  //@    \result.columns() == 0 && \result.rows() == 0 && \result.content().size() == 0
  //@    );
  //@  ensures (columns > 0 && rows > 0) ==> (
  //@    \result.columns() == columns && \result.rows() == rows
  //@    );
  //@ pure
  public Window getWindow(int columns, int rows, boolean won) {
    if (columns <= 0 || rows <= 0)
      return new Window(0, 0, List.of());

    List<String> lines = new ArrayList<>(rows);

    lines.add(
      this.hud.render(
        this.level.player(),
        won,
        columns
      )
    );

    lines.addAll(
      this.camera.capture(
        this.map,
        this.level.player().getPosition(),
        columns,
        rows - 1
      )
    );

    return new Window(columns, rows, lines);
  }
}
