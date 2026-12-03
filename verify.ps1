$ErrorActionPreference = 'Stop'

Push-Location $PSScriptRoot
try {
  $standaloneFiles = @(
    'src/main/java/ufrn/imd/core/Controls.java'
    'src/main/java/ufrn/imd/core/physics/Grid.java'
    'src/main/java/ufrn/imd/core/physics/Vector2.java'
    'src/main/java/ufrn/imd/core/components/HealthComponent.java'
    'src/main/java/ufrn/imd/core/components/JumpComponent.java'
    'src/main/java/ufrn/imd/core/constants/Health.java'
    'src/main/java/ufrn/imd/core/constants/Ticks.java'
    'src/main/java/ufrn/imd/core/constants/Attacks.java'
    'src/main/java/ufrn/imd/core/constants/Forces.java'
    'src/main/java/ufrn/imd/core/constants/Jumps.java'
    'src/main/java/ufrn/imd/core/constants/Levels.java'
    'src/main/java/ufrn/imd/core/constants/Rendering.java'
    'src/main/java/ufrn/imd/core/components/AttackComponent.java'
    'src/main/java/ufrn/imd/core/components/MovementComponent.java'
    'src/main/java/ufrn/imd/core/enums/AttackState.java'
    'src/main/java/ufrn/imd/core/rendering/Camera.java'
    'src/main/java/ufrn/imd/core/rendering/Window.java'
    'src/main/java/ufrn/imd/core/enums/Direction.java'
  )

  & openjml --esc --timeout=60 --smt-strings=false @standaloneFiles
  if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
  }

  $methods = @(
    'ufrn.imd.core.abstractions.Node[.].*'
    'ufrn.imd.core.abstractions.Node2D[.].*'
    'ufrn.imd.core.abstractions.Tile[.].*'
    'ufrn.imd.core.nodes.Block[.].*'
    'ufrn.imd.core.nodes.Spike[.].*'
    'ufrn.imd.core.nodes.EndOfLevel[.].*'
    'ufrn.imd.core.abstractions.Fighter[.].*'
    'ufrn.imd.core.nodes.Sword[.].*'
    'ufrn.imd.core.nodes.SwordTip[.].*'
    'ufrn.imd.core.abstractions.Body2D[.].*'
    'ufrn.imd.core.physics.Physics[.].*'
    'ufrn.imd.core.nodes.Player[.].*'
    'ufrn.imd.core.nodes.Enemy[.].*'
    'ufrn.imd.core.Level.width'
    'ufrn.imd.core.Level.height'
    'ufrn.imd.core.Level.empty'
    'ufrn.imd.core.Level.copy'
    'ufrn.imd.core.Scene.Scene'
    'ufrn.imd.core.Scene.collect'
    'ufrn.imd.core.Scene.getNodes'
    'ufrn.imd.core.Scene.removeQueued'
    'ufrn.imd.core.Scene.removeQueuedChildren'
    'ufrn.imd.core.physics.CollisionMap[.].*'
    'ufrn.imd.core.resolvers.ContactResolver[.].*'
    'ufrn.imd.core.resolvers.CombatResolver[.].*'
    'ufrn.imd.core.constants.Comparators[.].*'
    'ufrn.imd.core.rendering.Hud[.].*'
    'ufrn.imd.core.rendering.Render[.].*'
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
  )

  $files = @(
    'src/main/java/ufrn/imd/core/abstractions/Node.java'
    'src/main/java/ufrn/imd/core/abstractions/Node2D.java'
    'src/main/java/ufrn/imd/core/abstractions/Tile.java'
    'src/main/java/ufrn/imd/core/nodes/Block.java'
    'src/main/java/ufrn/imd/core/nodes/Spike.java'
    'src/main/java/ufrn/imd/core/nodes/EndOfLevel.java'
    'src/main/java/ufrn/imd/core/abstractions/Fighter.java'
    'src/main/java/ufrn/imd/core/nodes/Sword.java'
    'src/main/java/ufrn/imd/core/nodes/SwordTip.java'
    'src/main/java/ufrn/imd/core/abstractions/Body2D.java'
    'src/main/java/ufrn/imd/core/physics/Physics.java'
    'src/main/java/ufrn/imd/core/nodes/Player.java'
    'src/main/java/ufrn/imd/core/nodes/Enemy.java'
    'src/main/java/ufrn/imd/core/Level.java'
    'src/main/java/ufrn/imd/core/Scene.java'
    'src/main/java/ufrn/imd/core/physics/CollisionMap.java'
    'src/main/java/ufrn/imd/core/resolvers/ContactResolver.java'
    'src/main/java/ufrn/imd/core/resolvers/CombatResolver.java'
    'src/main/java/ufrn/imd/core/constants/Comparators.java'
    'src/main/java/ufrn/imd/core/rendering/Hud.java'
    'src/main/java/ufrn/imd/core/rendering/Render.java'
    'src/main/java/ufrn/imd/core/World.java'
    'src/main/java/ufrn/imd/core/Game.java'
  )

  $methodFilter = $methods -join ';'

  & openjml --esc --timeout=60 --smt-strings=false --source-path src/main/java "--method=$methodFilter" @files
  if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
  }
} finally {
  Pop-Location
}
