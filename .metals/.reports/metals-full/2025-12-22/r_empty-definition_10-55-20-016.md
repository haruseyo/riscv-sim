error id: file://<WORKSPACE>/build.sbt:`<none>`.
file://<WORKSPACE>/build.sbt
empty definition using pc, found symbol in pc: `<none>`.
empty definition using semanticdb
empty definition using fallback
non-local guesses:
	 -chiselVersion.
	 -chiselVersion#
	 -chiselVersion().
	 -scala/Predef.chiselVersion.
	 -scala/Predef.chiselVersion#
	 -scala/Predef.chiselVersion().
offset: 351
uri: file://<WORKSPACE>/build.sbt
text:
```scala
// See README.md for license details.

ThisBuild / scalaVersion     := "2.13.10"
ThisBuild / version          := "0.1.0"
ThisBuild / organization     := "%ORGANIZATION%"

val chiselVersion = "7.0.0"

lazy val root = (project in file("."))
  .settings(
    name := "%NAME%",
    libraryDependencies ++= Seq(
      "org.chipsalliance" %% "chisel" % chis@@elVersion,
      "org.scalatest" %% "scalatest" % "3.2.19" % "test",
    ),
    scalacOptions ++= Seq(
      "-language:reflectiveCalls",
      "-deprecation",
      "-feature",
      "-Xcheckinit",
      "-Ymacro-annotations",
    ),
    addCompilerPlugin("org.chipsalliance" % "chisel-plugin" % chiselVersion cross CrossVersion.full),
  )

```


#### Short summary: 

empty definition using pc, found symbol in pc: `<none>`.