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
    'ufrn.imd.core.nodes.Sword.Sword'
    'ufrn.imd.core.nodes.Sword.getOwner'
    'ufrn.imd.core.nodes.Sword.getCells'
    'ufrn.imd.core.nodes.Sword.markHit'
    'ufrn.imd.core.nodes.Sword.getFacing'
    'ufrn.imd.core.nodes.SwordTip.SwordTip'
    'ufrn.imd.core.nodes.SwordTip.setPosition'
    'ufrn.imd.core.abstractions.Body2D[.].*'
    'ufrn.imd.core.physics.Physics[.].*'
    'ufrn.imd.core.nodes.Player.Player'
    'ufrn.imd.core.nodes.Player.hasCompletedLevel'
    'ufrn.imd.core.nodes.Player.completeLevel'
    'ufrn.imd.core.nodes.Player.canJump'
    'ufrn.imd.core.nodes.Player.process'
    'ufrn.imd.core.nodes.Enemy.Enemy'
    'ufrn.imd.core.nodes.Enemy.patrol'
    'ufrn.imd.core.nodes.Enemy.attackIfPlayerInRange'
    'ufrn.imd.core.nodes.Enemy.process'
    'ufrn.imd.core.Level.width'
    'ufrn.imd.core.Level.height'
    'ufrn.imd.core.Level.empty'
    'ufrn.imd.core.Level.copy'
    'ufrn.imd.core.Scene.Scene'
    'ufrn.imd.core.Scene.collect'
    'ufrn.imd.core.Scene.getNodes'
    'ufrn.imd.core.physics.CollisionMap[.].*'
    'ufrn.imd.core.resolvers.ContactResolver[.].*'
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
  )

  $methodFilter = $methods -join ';'

  & openjml --esc --timeout=60 --smt-strings=false --source-path src/main/java "--method=$methodFilter" @files
  if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
  }
} finally {
  Pop-Location
}
