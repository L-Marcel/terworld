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
  //@ ensures this.collisions == collisions;
  //@ pure
  public ContactResolver(CollisionMap collisions) {
    this.collisions = collisions;
  }

  //@ public normal_behavior
  //@ ensures \result == (
  //@   !body.freeIsPending
  //@   && !(body instanceof Player && ((Player) body).levelCompleted)
  //@ );
  //@ spec_pure helper
  public boolean canContinue(Body2D body) {
    return !body.isFreePending()
      && !(body instanceof Player player && player.hasCompletedLevel());
  }

  //@ public normal_behavior
  //@ ensures \result == this.canContinue(body);
  //@ ensures !\old(this.canContinue(body)) ==> !\result;
  //@ ensures \result ==> \invariant_for(this.collisions);
  //@ {|
  //@   requires !(body instanceof Player) || !this.canContinue(body);
  //@   assignable \nothing;
  //@   also
  //@   requires body instanceof Player && this.canContinue(body);
  //@   assignable \everything;
  //@ |}
  public boolean resolveAt(Body2D body, Vector2 position) {
    if (!this.canContinue(body))
      return false;

    if (body instanceof Player player) {
      //@ loop_invariant 0 <= \count;
      //@ loop_invariant this.canContinue(body);
      //@ loop_invariant this.collisions == \old(this.collisions);
      //@ loop_invariant \invariant_for(this.collisions);
      //@ loop_invariant Vector2.ZERO != null && Vector2.ZERO.x() == 0 && Vector2.ZERO.y() == 0;
      //@ loop_invariant player.health != null;
      //@ loop_assignable \everything;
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
