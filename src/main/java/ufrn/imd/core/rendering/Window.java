package ufrn.imd.core.rendering;

import java.util.List;

public record Window(
  int columns,
  int rows,
  List<String> content
) {
  //@ public invariant columns >= 0;
  //@ public invariant rows >= 0;

  //@ public normal_behavior
  //@  requires columns >= 0;
  //@  requires rows >= 0;
  //@  ensures this.columns == columns;
  //@  ensures this.rows == rows;
  //@  ensures this.content == content;
  //@ pure
  public Window {}
}
