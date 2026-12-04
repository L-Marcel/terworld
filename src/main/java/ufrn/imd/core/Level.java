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
  //@  ensures \result <==> (
  //@    Integer.MIN_VALUE + 6 <= player.position.x <= Integer.MAX_VALUE - 6
  //@    && Integer.MIN_VALUE + 6 <= player.position.y <= Integer.MAX_VALUE - 6
  //@    && (\forall \bigint i; 0 <= i < nodes.values.length;
  //@      nodes.values[i] != null && nodes.values[i] instanceof Node)
  //@    && (\forall \bigint i; 0 <= i < nodes.values.length;
  //@      nodes.values[i] instanceof Enemy ==>
  //@        Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.x <= Integer.MAX_VALUE - 6
  //@        && Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.y <= Integer.MAX_VALUE - 6)
  //@    );
  //@ public model strictly_pure boolean canCopy() {
  //@  return Integer.MIN_VALUE + 6 <= player.position.x <= Integer.MAX_VALUE - 6
  //@    && Integer.MIN_VALUE + 6 <= player.position.y <= Integer.MAX_VALUE - 6
  //@    && (\forall \bigint i; 0 <= i < nodes.values.length;
  //@      nodes.values[i] != null && nodes.values[i] instanceof Node)
  //@    && (\forall \bigint i; 0 <= i < nodes.values.length;
  //@      nodes.values[i] instanceof Enemy ==>
  //@        Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.x <= Integer.MAX_VALUE - 6
  //@        && Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.y <= Integer.MAX_VALUE - 6);
  //@ }

  //@ public normal_behavior
  //@  ensures \result == this.content.width;
  //@ pure
  public int width() {
    return this.content.getWidth();
  }

  //@ public normal_behavior
  //@  ensures \result == this.content.cells.length;
  //@ pure
  public int height() {
    return this.content.getHeight();
  }

  //@ public normal_behavior
  //@  requires canCopy();
  //@  ensures \result.width() == width();
  //@  ensures \result.height() == height();
  //@  ensures \fresh(\result.player);
  //@  ensures \result.player.position == \old(player.position);
  //@  ensures \fresh(\result.nodes);
  //@  ensures \result.nodes.size() == nodes.size();
  //@  ensures \forall \bigint i; 0 <= i < \result.nodes.values.length;
  //@    \result.nodes.values[i] != null && \result.nodes.values[i] instanceof Node;
  //@  ensures \fresh(\result.content);
  //@  ensures \invariant_for(\result.content);
  //@  ensures \fresh(\result);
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
    //@  this.nodes.get(i) == \old(this.nodes.get(i));
    //@ loop_invariant \forall int i; 0 <= i < this.nodes.size();
    //@  this.nodes.get(i) instanceof Enemy ==>
    //@    Integer.MIN_VALUE + 6 <= ((Enemy) this.nodes.get(i)).position.x <= Integer.MAX_VALUE - 6
    //@    && Integer.MIN_VALUE + 6 <= ((Enemy) this.nodes.get(i)).position.y <= Integer.MAX_VALUE - 6;
    //@ loop_invariant \forall \bigint i; 0 <= i < nodes.values.length;
    //@  nodes.values[i] != null && nodes.values[i] instanceof Node;
    //@ loop_assignable nodes.values;
    //@ decreases this.nodes.size() - \count;
    for (Node node : this.nodes) {
      // Eu quero deixar claro e anotado que esse código só está 
      // com muitos ifs porque o OpenJML não entende bem switch 
      // com pattern matching. Downgrade.

      //@ assert node == this.nodes.get(\count);
      if (node instanceof Player)
        nodes.add(player);
      else if (node instanceof Enemy enemy)
        nodes.add(new Enemy(enemy.getPosition()));
      else if (node instanceof Spike spike)
        nodes.add(new Spike(spike.getPosition()));
      else if (node instanceof EndOfLevel end)
        nodes.add(new EndOfLevel(end.getPosition()));
      else if (node instanceof Block block)
        nodes.add(new Block(block.getPosition()));
      else
        nodes.add(node);
    }

    return new Level(
      this.content.copy(),
      player,
      nodes
    );
  }

  //@ public normal_behavior
  //@  ensures \result.width() == 0;
  //@  ensures \result.height() == 0;
  //@  ensures \fresh(\result.player);
  //@  ensures \result.player.position == Vector2.ZERO;
  //@  ensures \result.canCopy();
  //@  ensures \fresh(\result.nodes);
  //@  ensures \result.nodes.isEmpty();
  //@  ensures \fresh(\result.content);
  //@  ensures \invariant_for(\result.content);
  //@  ensures \fresh(\result);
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
