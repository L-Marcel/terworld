package ufrn.imd.core.physics;

import ufrn.imd.core.abstractions.Body2D;
import ufrn.imd.core.resolvers.ContactResolver;

public class Physics {
  //@ spec_public
  private final CollisionMap collisions;

  //@ spec_public
  private final ContactResolver contacts;

  //@ public invariant this.contacts.collisions == this.collisions;

  //@ public normal_behavior
  //@ ensures this.collisions == collisions;
  //@ ensures \fresh(this.contacts);
  //@ ensures this.contacts.collisions == collisions;
  //@ pure
  public Physics(CollisionMap collisions) {
    this.collisions = collisions;
    this.contacts = new ContactResolver(collisions);
  }

  //@ public normal_behavior
  //@ requires this.contacts.canContinue(body) ==>
  //@   Integer.MIN_VALUE <= body.position.x() + velocity.x() <= Integer.MAX_VALUE;
  //@ requires this.contacts.canContinue(body) ==>
  //@   Integer.MIN_VALUE <= body.position.y() + velocity.y() <= Integer.MAX_VALUE;
  //@ ensures !\old(this.contacts.canContinue(body)) ==> \result == \old(body.position);
  //@ ensures velocity.x() >= 0 ==>
  //@   \old(body.position.x()) <= \result.x() <= \old(body.position.x()) + velocity.x();
  //@ ensures velocity.x() <= 0 ==>
  //@   \old(body.position.x()) + velocity.x() <= \result.x() <= \old(body.position.x());
  //@ ensures velocity.y() >= 0 ==>
  //@   \old(body.position.y()) <= \result.y() <= \old(body.position.y()) + velocity.y();
  //@ ensures velocity.y() <= 0 ==>
  //@   \old(body.position.y()) + velocity.y() <= \result.y() <= \old(body.position.y());
  //@ {|
  //@   requires !this.contacts.canContinue(body);
  //@   assignable \nothing;
  //@   also
  //@   requires this.contacts.canContinue(body);
  //@   assignable \everything;
  //@ |}
  public Vector2 move(Body2D body, Vector2 velocity) {
    Vector2 position = body.getPosition();

    if (!this.contacts.resolveAt(body, position))
      return position;

    position = this.resolveAxis(body, position, velocity.x(), true);
    if (!this.contacts.canContinue(body))
      return position;

    return this.resolveAxis(body, position, velocity.y(), false);
  }

  //@ private normal_behavior
  //@ requires horizontal ==> Integer.MIN_VALUE <= position.x() + distance <= Integer.MAX_VALUE;
  //@ requires !horizontal ==> Integer.MIN_VALUE <= position.y() + distance <= Integer.MAX_VALUE;
  //@ ensures distance == 0 ==> \result == position;
  //@ ensures horizontal ==> \result.y() == position.y();
  //@ ensures horizontal && distance >= 0 ==> position.x() <= \result.x() <= position.x() + distance;
  //@ ensures horizontal && distance <= 0 ==> position.x() + distance <= \result.x() <= position.x();
  //@ ensures !horizontal ==> \result.x() == position.x();
  //@ ensures !horizontal && distance >= 0 ==> position.y() <= \result.y() <= position.y() + distance;
  //@ ensures !horizontal && distance <= 0 ==> position.y() + distance <= \result.y() <= position.y();
  //@ {|
  //@   requires distance == 0;
  //@   assignable \nothing;
  //@   also
  //@   requires distance != 0;
  //@   assignable \everything;
  //@ |}
  private Vector2 resolveAxis(Body2D body, Vector2 position, int distance, boolean horizontal) {
    if (distance == 0)
      return position;

    int step = Integer.signum(distance);

    //@ loop_invariant distance > 0 ==> 0 <= remaining <= distance;
    //@ loop_invariant distance < 0 ==> distance <= remaining <= 0;
    //@ loop_invariant this.collisions == \old(this.collisions);
    //@ loop_invariant this.contacts == \old(this.contacts);
    //@ loop_invariant this.contacts.collisions == this.collisions;
    //@ loop_invariant \invariant_for(this.collisions);
    //@ loop_invariant \invariant_for(this.contacts);
    //@ loop_invariant Vector2.ZERO != null && Vector2.ZERO.x() == 0 && Vector2.ZERO.y() == 0;
    //@ loop_assignable \everything;
    //@ decreases remaining >= 0 ? (\bigint) remaining : -(\bigint) remaining;
    for (int remaining = distance; remaining != 0; remaining -= step) {
      int offset = distance - remaining;
      Vector2 next = position.sum(horizontal ? offset + step : 0, horizontal ? 0 : offset + step);

      if (this.collisions.isBlocked(next, body))
        return offset == 0 ? position : position.sum(horizontal ? offset : 0, horizontal ? 0 : offset);

      if (!this.contacts.resolveAt(body, next))
        return next;
    }

    return position.sum(horizontal ? distance : 0, horizontal ? 0 : distance);
  }

  //@ public normal_behavior
  //@ requires !body.freeIsPending ==> Integer.MIN_VALUE <= body.position.y() + 1 <= Integer.MAX_VALUE;
  //@ ensures body.freeIsPending ==> !\result;
  //@ ensures !body.freeIsPending
  //@   && (body.position.x() < 0 || body.position.x() >= this.collisions.content.width
  //@       || body.position.y() + 1 < 0 || body.position.y() + 1 >= this.collisions.content.cells.length)
  //@   ==> \result;
  //@ pure
  public boolean isGrounded(Body2D body) {
    return !body.isFreePending() && this.collisions.isBlocked(body.getPosition().sum(0, 1), body);
  }

  //@ public normal_behavior
  //@ ensures \result == this.collisions;
  //@ pure
  public CollisionMap getCollisionMap() {
    return this.collisions;
  }
}
