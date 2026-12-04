package ufrn.imd.core.resolvers;

import ufrn.imd.core.abstractions.Body2D;
import ufrn.imd.core.abstractions.Node2D;
import ufrn.imd.core.nodes.EndOfLevel;
import ufrn.imd.core.nodes.Player;
import ufrn.imd.core.nodes.Spike;
import ufrn.imd.core.physics.CollisionMap;
import ufrn.imd.core.physics.Vector2;

public class ContactResolver {
  //@ spec_public
  private final CollisionMap collisions;

  //@ public normal_behavior
  //@  ensures this.collisions == collisions;
  //@ pure
  public ContactResolver(CollisionMap collisions) {
    this.collisions = collisions;
  }

  //@ public normal_behavior
  //@  ensures \result == (
  //@    !body.freeIsPending
  //@    && !(body instanceof Player && ((Player) body).levelCompleted)
  //@    );
  //@ spec_pure helper
  public boolean canContinue(Body2D body) {
    return !body.isFreePending()
      && !(body instanceof Player player && player.hasCompletedLevel());
  }

  //@ public normal_behavior
  //@  requires !(body instanceof Player) || !this.canContinue(body);
  //@  ensures \result == this.canContinue(body);
  //@  ensures !\old(this.canContinue(body)) ==> !\result;
  //@  assignable \nothing;
  //@ also
  //@  public normal_behavior
  //@    requires body instanceof Player;
  //@    requires this.canContinue(body);
  //@    ensures \result == this.canContinue(body);
  //@    assignable body.state;
  public boolean resolveAt(Body2D body, Vector2 position) {
    if (!this.canContinue(body))
      return false;

    if (body instanceof Player player) {
      //@ loop_invariant 0 <= \count;
      //@ loop_invariant this.canContinue(body);
      //@ loop_invariant player.health != null;
      //@ loop_assignable body.state;
      for (Node2D node : this.collisions.getNodesAt(position)) {
        if (node.isFreePending())
          continue;

        if (node instanceof Spike)
          player.takeDamage();
        else if (node instanceof EndOfLevel)
          player.completeLevel();

        if (!this.canContinue(body))
          return false;
      }
    }

    return true;
  }
}
