package ufrn.imd.core.resolvers;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import ufrn.imd.core.Scene;
import ufrn.imd.core.abstractions.Body2D;
import ufrn.imd.core.abstractions.Fighter;
import ufrn.imd.core.abstractions.Node;
import ufrn.imd.core.nodes.Enemy;
import ufrn.imd.core.nodes.Player;
import ufrn.imd.core.nodes.Sword;
import ufrn.imd.core.physics.CollisionMap;
import ufrn.imd.core.physics.Vector2;

public class CombatResolver {
  //@ spec_public
  private final CollisionMap collisions;

  //@ public normal_behavior
  //@ ensures this.collisions == collisions;
  //@ pure
  public CombatResolver(CollisionMap collisions) {
    this.collisions = collisions;
  }

  //@ public normal_behavior
  //@ assignable \everything;
  public void resolve(Scene scene) {
    List<Sword> swords = new ArrayList<>();

    //@ loop_invariant 0 <= \count;
    //@ loop_invariant \fresh(swords);
    //@ loop_invariant \forall \bigint i; 0 <= i < swords.values.length;
    //@   swords.values[i] != null ==> swords.values[i] instanceof Sword;
    //@ loop_assignable swords.values;
    for (Node node : scene.getNodes()) {
      if (node instanceof Sword sword)
        swords.add(sword);
    }

    //@ loop_invariant 0 <= \count;
    //@ loop_invariant \invariant_for(this.collisions);
    //@ loop_invariant \invariant_for(this.collisions.content);
    //@ loop_invariant Vector2.ZERO.x() == 0 && Vector2.ZERO.y() == 0;
    //@ loop_assignable \everything;
    for (Sword sword : swords) {
      if (sword.getOwner() instanceof Player)
        this.resolve(sword);
    }

    //@ loop_invariant 0 <= \count;
    //@ loop_invariant \invariant_for(this.collisions);
    //@ loop_invariant \invariant_for(this.collisions.content);
    //@ loop_invariant Vector2.ZERO.x() == 0 && Vector2.ZERO.y() == 0;
    //@ loop_assignable \everything;
    for (Sword sword : swords) {
      if (!(sword.getOwner() instanceof Player))
        this.resolve(sword);
    }
  }

  //@ private normal_behavior
  //@ ensures \invariant_for(this.collisions);
  //@ ensures \invariant_for(this.collisions.content);
  //@ ensures Vector2.ZERO.x() == 0 && Vector2.ZERO.y() == 0;
  //@ assignable \everything;
  private void resolve(Sword sword) {
    if (sword.isFreePending() || sword.getOwner().isFreePending())
      return;

    Fighter owner = sword.getOwner();
    //@ loop_invariant 0 <= \count;
    //@ loop_invariant \invariant_for(this.collisions);
    //@ loop_invariant \invariant_for(this.collisions.content);
    //@ loop_invariant Vector2.ZERO.x() == 0 && Vector2.ZERO.y() == 0;
    //@ loop_invariant \invariant_for(owner);
    //@ loop_assignable \everything;
    for (Vector2 position : sword.getCells()) {
      Optional<Body2D> target = this.collisions.getBodyAt(position, owner);
      if (target.isEmpty() || !(target.get() instanceof Fighter fighter))
        continue;

      /* REMOVER DEPOIS */
      //@ assume \invariant_for(fighter);
      //@ assume fighter.health != null;

      boolean opponents = owner instanceof Player && fighter instanceof Enemy
        || owner instanceof Enemy && fighter instanceof Player;

      if (opponents && sword.markHit(fighter))
        fighter.takeDamage();
    }
  }
}