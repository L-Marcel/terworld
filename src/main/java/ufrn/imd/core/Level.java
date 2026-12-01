package ufrn.imd.core;

import java.util.ArrayList;
import java.util.List;
import ufrn.imd.core.abstractions.Node;
import ufrn.imd.core.nodes.Block;
import ufrn.imd.core.nodes.EndOfLevel;
import ufrn.imd.core.nodes.Enemy;
import ufrn.imd.core.nodes.Player;
import ufrn.imd.core.nodes.Spike;
import ufrn.imd.core.physics.Grid;
import ufrn.imd.core.physics.Vector2;

public record Level(
  Grid content,
  Player player,
  List<Node> nodes
) {

  //@ public normal_behavior
  //@ ensures \result == this.content.width;
  //@ pure
  public int width() {
    return this.content.getWidth();
  }

  //@ public normal_behavior
  //@ ensures \result == this.content.cells.length;
  //@ pure
  public int height() {
    return this.content.getHeight();
  }

  //@ public normal_behavior
  //@ requires \isAllocated(this) && \isAllocated(nodes);
  //@ requires player.position instanceof Vector2 && \invariant_for(player.position);
  //@ requires Integer.MIN_VALUE <= player.position.xValue() + 2 * ufrn.imd.core.enums.Direction.RIGHT.step <= Integer.MAX_VALUE;
  //@ requires \forall int i; 0 <= i < nodes.size();
  //@   nodes.get(i) instanceof Node && \isAllocated(nodes.get(i));
  //@ requires \forall int i; 0 <= i < nodes.size();
  //@   nodes.get(i) instanceof Enemy ==>
  //@     ((Enemy) nodes.get(i)).position instanceof Vector2
  //@     && \invariant_for(((Enemy) nodes.get(i)).position)
  //@     && \isAllocated(((Enemy) nodes.get(i)).position) &&
  //@     Integer.MIN_VALUE <= ((Enemy) nodes.get(i)).position.xValue() + 2 * ufrn.imd.core.enums.Direction.RIGHT.step <= Integer.MAX_VALUE;
  //@ ensures \result.width() == width();
  //@ ensures \result.height() == height();
  //@ ensures \fresh(\result.player);
  //@ ensures \result.player.position == \old(player.position);
  //@ ensures \fresh(\result.nodes);
  //@ ensures \result.nodes.size() == nodes.size();
  //@ ensures \fresh(\result.content);
  //@ ensures \fresh(\result);
  //@ pure
  public Level copy() {
    //@ assert ufrn.imd.core.enums.Direction.RIGHT.step == 1;
    Player player = new Player(this.player.getPosition());
    List<Node> nodes = new ArrayList<>();

    //@ loop_invariant 0 <= \count;
    //@ loop_invariant \count == 0 || \count <= this.nodes.size();
    //@ loop_invariant nodes.size() == \count;
    //@ loop_invariant \fresh(nodes);
    //@ loop_invariant this.nodes.values == \old(this.nodes.values);
    //@ loop_invariant \forall int i; 0 <= i < this.nodes.size();
    //@   this.nodes.get(i) == \old(this.nodes.get(i));
    //@ loop_invariant \forall int i; 0 <= i < this.nodes.size();
    //@   this.nodes.get(i) instanceof Enemy ==>
    //@     Integer.MIN_VALUE <= ((Enemy) this.nodes.get(i)).position.xValue() + 2 * ufrn.imd.core.enums.Direction.RIGHT.step <= Integer.MAX_VALUE;
    //@ loop_assignable nodes.values;
    //@ decreases this.nodes.size() - \count;
    for (Node node : this.nodes) {
      //@ assert node == this.nodes.get(\count);
      nodes.add(switch (node) {
        case Player _ -> player;
        case Enemy enemy -> new Enemy(enemy.getPosition());
        case Spike spike -> new Spike(spike.getPosition());
        case EndOfLevel end -> new EndOfLevel(end.getPosition());
        case Block block -> new Block(block.getPosition());
        default -> node;
      });
    }

    return new Level(
      this.content.copy(),
      player,
      nodes
    );
  }

  //@ public normal_behavior
  //@ ensures \result.width() == 0;
  //@ ensures \result.height() == 0;
  //@ ensures \fresh(\result.player);
  //@ ensures \fresh(\result.nodes);
  //@ ensures \result.nodes.isEmpty();
  //@ ensures \fresh(\result.content);
  //@ ensures \fresh(\result);
  //@ pure
  public static Level empty() {
    //@ assert ufrn.imd.core.enums.Direction.RIGHT.step == 1;
    return new Level(
      new Grid(0, 0),
      new Player(Vector2.ZERO),
      new ArrayList<>()
    );
  }
}
