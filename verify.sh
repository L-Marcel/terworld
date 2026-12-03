#!/bin/bash

set -euo pipefail

jline_jar="$HOME/.m2/repository/org/jline/jline/4.4.3/jline-4.4.3.jar"

mapfile -t files < <(
  find src/main/java/ufrn/imd/core src/main/java/ufrn/imd/inputs src/main/java/ufrn/imd/outputs -name '*.java' ! -name 'KeyListener.java' | sort
  printf '%s\n' \
    src/main/java/ufrn/imd/Clock.java \
    src/main/java/ufrn/imd/Loader.java
)

methods=(
  'ufrn.imd.core.abstractions[.].*'
  'ufrn.imd.core.components[.].*'
  'ufrn.imd.core.constants[.].*'
  'ufrn.imd.core.enums[.].*'
  'ufrn.imd.core.nodes[.].*'
  'ufrn.imd.core.physics[.].*'
  'ufrn.imd.core.rendering[.].*'
  'ufrn.imd.core.resolvers[.].*'
  'ufrn.imd.core.Controls[.].*'
  'ufrn.imd.core.Level[.].*'
  'ufrn.imd.core.Scene.Scene'
  'ufrn.imd.core.Scene.collect'
  'ufrn.imd.core.Scene.getNodes'
  'ufrn.imd.core.Scene.removeQueued'
  'ufrn.imd.core.Scene.removeQueuedChildren'
  'ufrn.imd.core.World.World'
  'ufrn.imd.core.World.redraw'
  'ufrn.imd.core.World.isDead'
  'ufrn.imd.core.World.isCompleted'
  'ufrn.imd.core.World.getWindow'
  'ufrn.imd.core.Game.Game'
  'ufrn.imd.core.Game.nextLevel'
  'ufrn.imd.core.Game.restartLevel'
  'ufrn.imd.core.Game.getWindow'
  'ufrn.imd.core.Game.isWon'
  'ufrn.imd.core.Game.setLevels'
  'ufrn.imd.inputs.KeyEvent[.].*'
  'ufrn.imd.inputs.Keys[.].*'
  'ufrn.imd.inputs.Key[.].*'
  'ufrn.imd.inputs.KeyDecoder.KeyDecoder'
  'ufrn.imd.inputs.KeyDecoder.accept'
  'ufrn.imd.inputs.KeyDecoder.number'
  'ufrn.imd.inputs.KeyDecoder.reset'
  'ufrn.imd.inputs.Keyboard.Keyboard'
  'ufrn.imd.inputs.Keyboard.accept'
  'ufrn.imd.inputs.Keyboard.poll'
  'ufrn.imd.inputs.Keyboard.isExitRequested'
  'ufrn.imd.Clock.Clock'
  'ufrn.imd.Clock.isTick'
  'ufrn.imd.Loader.loadBlocks'
  'ufrn.imd.outputs.Screen[.].*'
)

openjml --esc --timeout=60 \
  --smt-strings=false \
  --class-path "$jline_jar" \
  --source-path src/main/java \
  --method="$(IFS=';'; printf '%s' "${methods[*]}")" \
  "${files[@]}"
