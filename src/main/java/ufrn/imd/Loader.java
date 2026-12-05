package ufrn.imd;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.stream.Stream;
import ufrn.imd.core.Level;
import ufrn.imd.core.abstractions.Node;
import ufrn.imd.core.nodes.Block;
import ufrn.imd.core.nodes.EndOfLevel;
import ufrn.imd.core.nodes.Enemy;
import ufrn.imd.core.nodes.Player;
import ufrn.imd.core.nodes.Spike;
import ufrn.imd.core.physics.Grid;
import ufrn.imd.core.physics.Vector2;

public class Loader {
  public Queue<Level> load() throws IOException, URISyntaxException {
    Path location = Path.of(
      Loader.class.getProtectionDomain()
        .getCodeSource()
        .getLocation()
        .toURI()
    );

    if (Files.isDirectory(location))
      return this.loadDirectory(location);

    try (FileSystem jar = FileSystems.newFileSystem(location)) {
      return this.loadDirectory(jar.getPath("/"));
    }
  }

  private Queue<Level> loadDirectory(Path directory) throws IOException {
    List<Path> files;

    try (Stream<Path> entries = Files.list(directory)) {
      files = entries.filter(Files::isRegularFile)
        .filter(path -> path.getFileName().toString().endsWith("_level.txt"))
        .sorted(Comparator.comparing(path -> path.getFileName().toString()))
        .toList();
    }

    Queue<Level> levels = new LinkedList<>();

    for (Path file : files) {
      levels.add(this.loadLevel(file));
    }

    return levels;
  }

  private Level loadLevel(Path file) throws IOException {
    return this.parseLevel(Files.readAllLines(file));
  }

  //@ public normal_behavior
  //@  requires 0 <= lines.values.length <= Integer.MAX_VALUE - 6;
  //@  requires \forall \bigint i; 0 <= i < lines.values.length;
  //@    lines.values[i] != null && lines.values[i] instanceof String
  //@    && ((String) lines.values[i]).length() <= Integer.MAX_VALUE - 6;
  //@  ensures \fresh(\result);
  //@  ensures \fresh(\result.content);
  //@  ensures \fresh(\result.player);
  //@  ensures \fresh(\result.nodes);
  //@  ensures \result.height() == lines.size();
  //@  ensures \result.canCopy();
  //@ pure
  public Level parseLevel(List<String> lines) {
    //@ assert ufrn.imd.core.enums.Direction.RIGHT.step == 1;
    List<Node> nodes = new ArrayList<>();
    Player player = new Player(Vector2.ZERO);

    int width = maxWidth(lines);
    int height = lines.size();

    Grid content = new Grid(width, height);

    //@ loop_invariant 0 <= row <= height;
    //@ loop_invariant \fresh(nodes);
    //@ loop_invariant \typeof(nodes) == \type(ArrayList<Node>);
    //@ loop_invariant \fresh(player);
    //@ loop_invariant \invariant_for(content);
    //@ loop_invariant Integer.MIN_VALUE + 6 <= player.position.x <= Integer.MAX_VALUE - 6;
    //@ loop_invariant Integer.MIN_VALUE + 6 <= player.position.y <= Integer.MAX_VALUE - 6;
    //@ loop_invariant \forall \bigint i; 0 <= i < nodes.values.length;
    //@  nodes.values[i] != null && nodes.values[i] instanceof Node;
    //@ loop_invariant \forall \bigint i; 0 <= i < nodes.values.length;
    //@  nodes.values[i] instanceof Enemy ==> (
    //@    Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.x <= Integer.MAX_VALUE - 6
    //@    && Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.y <= Integer.MAX_VALUE - 6
    //@  );
    //@ loop_assignable row, player, nodes.values, content.cells[*][*];
    //@ decreases height - row;
    for (int row = 0; row < height; row++)
      player = this.parseRow(row, lines.get(row), content, nodes, player);

    this.addBlocks(content, nodes);

    return new Level(
      content,
      player,
      nodes
    );
  }

  //@ private normal_behavior
  //@  requires \typeof(nodes) == \type(ArrayList<Node>);
  //@  requires \forall \bigint i; 0 <= i < nodes.values.length;
  //@    nodes.values[i] != null && nodes.values[i] instanceof Node;
  //@  requires \forall \bigint i; 0 <= i < nodes.values.length;
  //@    nodes.values[i] instanceof Enemy ==> (
  //@      Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.x <= Integer.MAX_VALUE - 6
  //@      && Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.y <= Integer.MAX_VALUE - 6
  //@    );
  //@  ensures \forall \bigint i; 0 <= i < nodes.values.length;
  //@    nodes.values[i] != null && nodes.values[i] instanceof Node;
  //@  ensures \forall \bigint i; 0 <= i < nodes.values.length;
  //@    nodes.values[i] instanceof Enemy ==> (
  //@      Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.x <= Integer.MAX_VALUE - 6
  //@      && Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.y <= Integer.MAX_VALUE - 6
  //@    );
  //@  assignable nodes.values;
  private void addBlocks(Grid content, List<Node> nodes) {
    List<Block> blocks = this.loadBlocks(content);
    //@ loop_invariant 0 <= \count <= blocks.values.length;
    //@ loop_invariant (Object) nodes != blocks;
    //@ loop_invariant \typeof(nodes) == \type(ArrayList<Node>);
    //@ loop_invariant \forall \bigint i; 0 <= i < nodes.values.length;
    //@  nodes.values[i] != null && nodes.values[i] instanceof Node;
    //@ loop_invariant \forall \bigint i; 0 <= i < nodes.values.length;
    //@  nodes.values[i] instanceof Enemy ==> (
    //@    Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.x <= Integer.MAX_VALUE - 6
    //@    && Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.y <= Integer.MAX_VALUE - 6
    //@  );
    //@ loop_assignable nodes.values;
    //@ decreases blocks.values.length - \count;
    for (Block block : blocks) {
      //@ assert block != null && block instanceof Block;
      nodes.add(block);
    }
  }

  //@ private normal_behavior
  //@  requires 0 <= row < content.cells.length;
  //@  requires line.length() <= content.width;
  //@  requires \typeof(nodes) == \type(ArrayList<Node>);
  //@  requires Integer.MIN_VALUE + 6 <= player.position.x <= Integer.MAX_VALUE - 6;
  //@  requires Integer.MIN_VALUE + 6 <= player.position.y <= Integer.MAX_VALUE - 6;
  //@  requires \forall \bigint i; 0 <= i < nodes.values.length;
  //@    nodes.values[i] != null && nodes.values[i] instanceof Node;
  //@  requires \forall \bigint i; 0 <= i < nodes.values.length;
  //@    nodes.values[i] instanceof Enemy ==> (
  //@      Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.x <= Integer.MAX_VALUE - 6
  //@      && Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.y <= Integer.MAX_VALUE - 6
  //@    );
  //@  ensures \result == player || \fresh(\result);
  //@  ensures Integer.MIN_VALUE + 6 <= \result.position.x <= Integer.MAX_VALUE - 6;
  //@  ensures Integer.MIN_VALUE + 6 <= \result.position.y <= Integer.MAX_VALUE - 6;
  //@  ensures \forall \bigint i; 0 <= i < nodes.values.length;
  //@    nodes.values[i] != null && nodes.values[i] instanceof Node;
  //@  ensures \forall \bigint i; 0 <= i < nodes.values.length;
  //@    nodes.values[i] instanceof Enemy ==> (
  //@      Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.x <= Integer.MAX_VALUE - 6
  //@      && Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.y <= Integer.MAX_VALUE - 6
  //@    );
  //@  assignable nodes.values, content.cells[row][*];
  private Player parseRow(int row, String line, Grid content, List<Node> nodes, Player player) {
    //@ assert ufrn.imd.core.enums.Direction.RIGHT.step == 1;
    Player current = player;

    //@ loop_invariant 0 <= column <= line.length();
    //@ loop_invariant current == player || \fresh(current);
    //@ loop_invariant Integer.MIN_VALUE + 6 <= current.position.x <= Integer.MAX_VALUE - 6;
    //@ loop_invariant Integer.MIN_VALUE + 6 <= current.position.y <= Integer.MAX_VALUE - 6;
    //@ loop_invariant \forall \bigint i; 0 <= i < nodes.values.length;
    //@  nodes.values[i] != null && nodes.values[i] instanceof Node;
    //@ loop_invariant \forall \bigint i; 0 <= i < nodes.values.length;
    //@  nodes.values[i] instanceof Enemy ==> (
    //@    Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.x <= Integer.MAX_VALUE - 6
    //@    && Integer.MIN_VALUE + 6 <= ((Enemy) nodes.values[i]).position.y <= Integer.MAX_VALUE - 6
    //@  );
    //@ loop_assignable column, current, nodes.values, content.cells[row][*];
    //@ decreases line.length() - column;
    for (int column = 0; column < line.length(); column++) {
      char character = line.charAt(column);
      Vector2 position = new Vector2(column, row);

      if (character == 'O') {
        current = new Player(position);
        nodes.add(current);
      } else if (character == 'E') {
        nodes.add(new Enemy(position));
      } else if (character == '!') {
        nodes.add(new Spike(position));
      } else if (character == '?') {
        nodes.add(new EndOfLevel(position));
      } else {
        content.put(position, character);
      }
    }

    return current;
  }

  //@ private normal_behavior
  //@  requires 0 <= lines.values.length <= Integer.MAX_VALUE - 6;
  //@  requires \forall \bigint i; 0 <= i < lines.values.length;
  //@    lines.values[i] != null && lines.values[i] instanceof String
  //@    && ((String) lines.values[i]).length() <= Integer.MAX_VALUE - 6;
  //@  ensures 0 <= \result <= Integer.MAX_VALUE - 6;
  //@  ensures \forall \bigint i; 0 <= i < lines.values.length;
  //@    ((String) lines.values[i]).length() <= \result;
  //@ pure
  private static int maxWidth(List<String> lines) {
    int width = 0;

    //@ loop_invariant 0 <= i <= lines.size();
    //@ loop_invariant 0 <= width <= Integer.MAX_VALUE - 6;
    //@ loop_invariant \forall int j; 0 <= j < i;
    //@  ((String) lines.values[j]).length() <= width;
    //@ loop_assignable i, width;
    //@ decreases lines.size() - i;
    for (int i = 0; i < lines.size(); i++)
      width = Math.max(width, lines.get(i).length());

    return width;
  }

  //@ public normal_behavior
  //@  ensures \fresh(\result);
  //@  ensures \result.values.length >= 0;
  //@  ensures \forall \bigint i; 0 <= i < \result.values.length;
  //@    \result.values[i] != null && \result.values[i] instanceof Block;
  //@ pure
  public List<Block> loadBlocks(Grid content) {
    List<Block> blocks = new ArrayList<>();

    //@ loop_invariant 0 <= row <= content.cells.length;
    //@ loop_invariant \fresh(blocks);
    //@ loop_invariant \forall \bigint i; 0 <= i < blocks.values.length;
    //@  blocks.values[i] != null && blocks.values[i] instanceof Block;
    //@ loop_assignable row, blocks.values;
    //@ decreases content.cells.length - row;
    for (int row = 0; row < content.getHeight(); row++) {
      //@ loop_invariant 0 <= column <= content.width;
      //@ loop_invariant \fresh(blocks);
      //@ loop_invariant \forall \bigint i; 0 <= i < blocks.values.length;
      //@  blocks.values[i] != null && blocks.values[i] instanceof Block;
      //@ loop_assignable column, blocks.values;
      //@ decreases content.width - column;
      for (int column = 0; column < content.getWidth(); column++) {
        Vector2 position = new Vector2(column, row);
        char character = content.get(position);

        if (character == '#') {
          int neighbors = 0;

          //@ loop_invariant -1 <= dy <= 2;
          //@ loop_invariant 0 <= neighbors <= 3 * (dy + 1);
          //@ loop_assignable dy, neighbors;
          //@ decreases 2 - dy;
          for (int dy = -1; dy <= 1; dy++) {
            //@ loop_invariant -1 <= dx <= 2;
            //@ loop_invariant 0 <= neighbors <= 3 * (dy + 1) + (dx + 1);
            //@ loop_assignable dx, neighbors;
            //@ decreases 2 - dx;
            for (int dx = -1; dx <= 1; dx++) {
              int nx = column + dx;
              int ny = row + dy;

              if (Math.abs(dx) == Math.abs(dy))
                continue;

              if (content.get(new Vector2(nx, ny)) == '#')
                neighbors++;
            }
          }

          if (neighbors < 4)
            blocks.add(new Block(position));
        }
      }
    }

    return blocks;
  }
}
