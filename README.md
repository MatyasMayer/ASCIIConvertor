# ASCIIConvertor

<p align="center">
  <img src="docs/banner.png" alt="ASCII Converter banner made of ASCII characters" width="100%">
</p>

<p align="center"><sub>The banner above is real output of this tool, colored afterwards.</sub></p>

A Scala 3 command-line tool that turns images into ASCII art. It is written as an exercise in object-oriented design: small classes, each with one job, connected through narrow interfaces, so that new formats, filters or outputs can be added without changing existing code.

## Features

- **Input:** PNG and JPG/JPEG files, or a randomly generated image
- **Filters:** invert, brightness adjustment, scaling (0.25×, 1×, 4×), applied in the order given
- **Character tables:** Paul Bourke's 70-character ramp, a non-linear table, or your own custom set of characters
- **Output:** the console, a file, or both at once

## Usage

```sh
sbt "run --image photo.png --scale 0.25 --invert --table bourke --output-console"
```

| Argument | Description |
| --- | --- |
| `--image <path>` | Load a `.png`, `.jpg` or `.jpeg` file |
| `--image-random` | Generate a random image instead |
| `--invert` | Invert brightness |
| `--brightness <int>` | Add or subtract brightness |
| `--scale <0.25\|1\|4>` | Scale the image area |
| `--table <bourke\|nonlinear>` | Pick a predefined character table |
| `--custom-table <chars>` | Use your own characters, ordered from dark to light |
| `--output-console` | Print the result to standard output |
| `--output-file <path>` | Write the result to a file |

Exactly one image source and at least one output are required. Filters and outputs can be repeated.

## Design

Each conversion runs through a fixed pipeline:

```
Importer -> GreyScaleConverter -> Filter* -> AsciiConverter(TransformationTable) -> Exporter*
```

Every stage is an abstraction with interchangeable implementations:

| Abstraction | Implementations |
| --- | --- |
| `Importer` | `PngImporter`, `JpgImporter`, `RngImporter` |
| `Filter` | `InvertFilter`, `BrightnessFilter`, `ScaleFilter` |
| `TransformationTable` | `LinearTransformationTable`, `NonLinearTransformationTable`, `BourkeTransformationTable` |
| `Exporter` | `ConsoleExporter`, `FileExporter` (both build on `StreamExporter`) |

`Image[P <: Pixel]` is an immutable, generic container, so the type system tracks which stage an image is at (`RGBPixel`, then `GreyScalePixel`, then `AsciiPixel`).

The `frontend` package handles the command line separately from the conversion logic. `ArgumentValidator` checks the argument list as a whole, `ArgumentParser` sends each flag to the `ArgumentHandler` responsible for it, and the handlers configure an `AppPipelineBuilder`. To support a new flag, you add one handler.

## Development

```sh
sbt test                               # run the test suite
sbt clean coverage test coverageReport # tests with coverage
sbt scalafmtAll                        # format sources
sbt assembly                           # build a fat JAR
```

The project uses [ScalaTest](https://www.scalatest.org/), [ScalaCheck](https://scalacheck.org/) and Mockito for tests, [WartRemover](https://www.wartremover.org/) for linting, and [Scalafmt](https://scalameta.org/scalafmt/) for formatting.

## Project structure

```
src/main/scala/
  Main.scala
  backend/    pipeline, importers, converters, filters, tables, exporters, image model
  frontend/   argument validation, parsing and pipeline construction
src/test/scala/  tests mirroring the main source tree
```
