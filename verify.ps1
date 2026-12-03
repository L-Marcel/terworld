$ErrorActionPreference = 'Stop'

Push-Location $PSScriptRoot
try {
  $files = Get-ChildItem -Path 'src/main/java/ufrn/imd/core' -Filter '*.java' -Recurse |
    Sort-Object FullName |
    ForEach-Object { $_.FullName }

  $methods = @(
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
  )

  $methodFilter = $methods -join ';'

  & openjml --esc --timeout=60 --smt-strings=false --source-path src/main/java "--method=$methodFilter" @files
  if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
  }
} finally {
  Pop-Location
}
