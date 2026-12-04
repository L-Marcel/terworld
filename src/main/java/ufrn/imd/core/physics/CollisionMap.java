package ufrn.imd.core.physics;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ufrn.imd.core.Level;
import ufrn.imd.core.Scene;
import ufrn.imd.core.abstractions.Body2D;
import ufrn.imd.core.abstractions.Node;
import ufrn.imd.core.abstractions.Node2D;
import ufrn.imd.core.nodes.Spike;

public class CollisionMap {
  //@ spec_public
  private final Grid content;

  //@ spec_public
  private final Scene scene;

  //@ public invariant \invariant_for(this.content);

  //@ public normal_behavior
  //@  ensures this.content == level.content();
  //@  ensures this.scene == scene;
  //@ pure
  public CollisionMap(Level level, Scene scene) {
    this.content = level.content();
    this.scene = scene;
  }

  //@ public normal_behavior
  //@  ensures \result == (!this.content.contains(position) || this.content.get(position) == '#');
  //@ spec_pure
  public boolean isSolid(Vector2 position) {
    return !this.content.contains(position) ||
      this.content.get(position) == '#';
  }

  //@ public normal_behavior
  //@  ensures this.isSolid(position) ==> \result;
  //@  ensures this.scene.roots.values.length == 0 ==> \result == this.isSolid(position);
  //@ pure
  public boolean isBlocked(Vector2 position, /*@ nullable */ Body2D ignored) {
    return this.isSolid(position) ||
      this.getBodyAt(position, ignored).isPresent();
  }

  //@ public normal_behavior
  //@  ensures this.scene.roots.values.length == 0 ==> !\result;
  //@ pure
  public boolean isDangerous(Vector2 position) {
    //@ loop_invariant 0 <= \count;
    //@ loop_assignable \nothing;
    for (Node2D node : this.getNodesAt(position)) {
      if (node instanceof Spike)
        return true;
    }

    return false;
  }

  //@ public normal_behavior
  //@  ensures this.scene.roots.values.length == 0 ==> !\result.isPresent();
  //@  ensures \result.isPresent() ==> \result.value != ignored;
  //@  ensures \result.isPresent() ==> \result.value instanceof Body2D;
  //@  ensures \result.isPresent() ==> !((Body2D) \result.value).freeIsPending;
  //@  ensures \result.isPresent() ==> \invariant_for(((Body2D) \result.value).position);
  //@  ensures \result.isPresent() ==> ((Body2D) \result.value).position.equals(position);
  //@  ensures \result.isPresent() && \result.value instanceof ufrn.imd.core.abstractions.Fighter ==>
  //@    ((ufrn.imd.core.abstractions.Fighter) \result.value).health != null;
  //@ pure
  public Optional<Body2D> getBodyAt(Vector2 position, /*@ nullable */ Body2D ignored) {
    //@ loop_invariant 0 <= \count;
    //@ loop_assignable \nothing;
    for (Node2D node : this.getNodesAt(position)) {
      if (node != ignored &&
        node instanceof Body2D body)
        return Optional.of(body);
    }

    return Optional.empty();
  }

  //@ public normal_behavior
  //@  ensures this.scene.roots.values.length == 0 ==> \result.values.length == 0;
  //@  ensures \forall \bigint i; 0 <= i < \result.values.length;
  //@    \result.values[i] != null && \result.values[i] instanceof Node2D
  //@    && !((Node2D) \result.values[i]).freeIsPending
  //@    && \invariant_for(((Node2D) \result.values[i]).position)
  //@    && ((Node2D) \result.values[i]).position.equals(position);
  //@ spec_pure
  public List<Node2D> getNodesAt(Vector2 position) {
    List<Node2D> nodes = new ArrayList<>();

    //@ loop_invariant 0 <= \count;
    //@ loop_invariant \fresh(nodes);
    //@ loop_invariant (Object) nodes != this.scene.roots;
    //@ loop_invariant \count == 0 ==> nodes.values.length == 0;
    //@ loop_invariant \forall \bigint i; 0 <= i < nodes.values.length;
    //@  nodes.values[i] != null && nodes.values[i] instanceof Node2D
    //@  && !((Node2D) nodes.values[i]).freeIsPending
    //@  && \invariant_for(((Node2D) nodes.values[i]).position)
    //@  && ((Node2D) nodes.values[i]).position.equals(position);
    //@ loop_assignable nodes.values;
    for (Node node : this.scene.getNodes()) {
      if (node instanceof Node2D node2d
        && node2d.getPosition().equals(position))
        nodes.add(node2d);
    }

    return List.copyOf(nodes);
  }
}
