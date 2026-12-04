package ufrn.imd.core.rendering;

import java.util.List;

public record Window(
  int columns,
  int rows,
  List<String> content
) {
  //@ public invariant 0 <= columns <= Integer.MAX_VALUE;
  //@ public invariant 0 <= rows <= Integer.MAX_VALUE;
  //@ public invariant content != null;

  //@ public normal_behavior
  //@  requires 0 <= columns <= Integer.MAX_VALUE;
  //@  requires 0 <= rows <= Integer.MAX_VALUE;
  //@  requires content != null;
  //@  ensures this.columns == columns;
  //@  ensures this.rows == rows;
  //@  ensures this.content != null;
  //@  ensures this.content == content;
  //@ pure
  public Window {}
}
