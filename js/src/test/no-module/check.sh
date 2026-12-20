#!/usr/bin/env bash
set -eu

# Run from the repository root. These settings apply only to this sbt session.
# sbt 2's Bash launcher expects multiple commands in one semicolon-separated argument.
commands='set scoptJS / Compile / unmanagedSourceDirectories += file("js/src/test/no-module").getCanonicalFile'
commands+=' ; set scoptJS / scalaJSLinkerConfig ~= (_.withModuleKind(ModuleKind.NoModule))'
commands+=' ; set scoptJS / Compile / fastLinkJS / scalaJSLinkerOutputDirectory := file("js/target/no-module-smoke").getCanonicalFile'
commands+=' ; scoptJS / Compile / fastLinkJS'
sbt "$commands"

node js/src/test/no-module/run.cjs js/target/no-module-smoke/main.js
