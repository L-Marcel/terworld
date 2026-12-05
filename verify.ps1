$ErrorActionPreference = 'Stop'

Push-Location $PSScriptRoot
try {
  $jlineJar = Join-Path $env:USERPROFILE '.m2/repository/org/jline/jline/4.4.3/jline-4.4.3.jar'

  $files = @(
    Get-ChildItem -Path 'src/main/java/ufrn/imd/core', 'src/main/java/ufrn/imd/inputs', 'src/main/java/ufrn/imd/outputs' -Filter '*.java' -Recurse |
      Where-Object { $_.Name -ne 'KeyListener.java' } |
      Sort-Object FullName |
      ForEach-Object { $_.FullName }
    'src/main/java/ufrn/imd/Clock.java'
    'src/main/java/ufrn/imd/Loader.java'
  )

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
    'ufrn.imd.core.Scene[.].*'
    'ufrn.imd.core.World[.].*'
    'ufrn.imd.core.Game.Game'
    'ufrn.imd.core.Game.nextLevel'
    'ufrn.imd.core.Game.processTransition'
    'ufrn.imd.core.Game.restartLevel'
    'ufrn.imd.core.Game.getWindow'
    'ufrn.imd.core.Game.isWon'
    'ufrn.imd.core.Game.setLevels'
    'ufrn.imd.inputs.KeyEvent[.].*'
    'ufrn.imd.inputs.Keys[.].*'
    'ufrn.imd.inputs.Key[.].*'
    'ufrn.imd.inputs.KeyDecoder[.].*'
    'ufrn.imd.inputs.Keyboard.Keyboard'
    'ufrn.imd.inputs.Keyboard.accept'
    'ufrn.imd.inputs.Keyboard.poll'
    'ufrn.imd.inputs.Keyboard.isExitRequested'
    'ufrn.imd.Clock.Clock'
    'ufrn.imd.Clock.isTick'
    'ufrn.imd.Loader.Loader'
    'ufrn.imd.Loader.parseLevel'
    'ufrn.imd.Loader.parseRow'
    'ufrn.imd.Loader.addBlocks'
    'ufrn.imd.Loader.maxWidth'
    'ufrn.imd.Loader.loadBlocks'
    'ufrn.imd.outputs.Screen[.].*'
  )

  $methodFilter = $methods -join ';'

  & openjml --esc --timeout=60 --smt-strings=false --class-path $jlineJar --source-path src/main/java "--method=$methodFilter" @files
  if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
  }
} finally {
  Pop-Location
}
