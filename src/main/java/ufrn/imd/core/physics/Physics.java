package ufrn.imd.core.physics;

import ufrn.imd.core.abstractions.Body2D;
import ufrn.imd.core.resolvers.ContactResolver;

public class Physics {
  //@ spec_public
  private final CollisionMap collisions;

  //@ spec_public
  private final ContactResolver contacts;

  //@ public invariant this.contacts.collisions == this.collisions;
  //@ public invariant \invariant_for(this.collisions);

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
  //@ ensures \result == \old(body.position) || (
  //@   0 <= \result.x() < this.collisions.content.width
  //@   && 0 <= \result.y() < this.collisions.content.cells.length
  //@ );
  //@ {|
  //@   requires !this.contacts.canContinue(body);
  //@   assignable \nothing;
  //@   also
  //@   requires this.contacts.canContinue(body);
  //@   assignable body.state;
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
  //@ ensures \result == position || (
  //@   0 <= \result.x() < this.collisions.content.width
  //@   && 0 <= \result.y() < this.collisions.content.cells.length
  //@ );
  //@ assignable body.state;
  private Vector2 resolveAxis(Body2D body, Vector2 position, int distance, boolean horizontal) {
    int step = Integer.signum(distance);

    //@ loop_invariant distance >= 0 ==> 0 <= remaining <= distance;
    //@ loop_invariant distance <= 0 ==> distance <= remaining <= 0;
    //@ loop_invariant remaining == distance ==> position == \old(position);
    //@ loop_invariant position == \old(position) || (
    //@   0 <= position.x() < this.collisions.content.width
    //@   && 0 <= position.y() < this.collisions.content.cells.length
    //@ );
    //@ loop_invariant horizontal ==> position.y() == \old(position.y());
    //@ loop_invariant horizontal ==> position.x() + remaining == \old(position.x()) + distance;
    //@ loop_invariant !horizontal ==> position.x() == \old(position.x());
    //@ loop_invariant !horizontal ==> position.y() + remaining == \old(position.y()) + distance;
    //@ loop_assignable remaining, position, body.state;
    //@ decreases remaining >= 0 ? (\bigint) remaining : -(\bigint) remaining;
    for (int remaining = distance; remaining != 0; remaining -= step) {
      Vector2 next = position.sum(horizontal ? step : 0, horizontal ? 0 : step);

      if (this.collisions.isBlocked(next, body))
        break;

      position = next;
      if (!this.contacts.resolveAt(body, position))
        break;
    }

    return position;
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
