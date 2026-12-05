package frontend.argument.argumentHandler

import backend.exporter.{ConsoleExporter, FileExporter}
import frontend.AppPipelineBuilder

import java.nio.file.Paths

/** Handles --output-console and --output-file */
class ExporterArgumentHandler extends ArgumentHandler {
  private val argsCount: Map[String, Int] =
    Map(("--output-console", 0), ("--output-file", 1))

  override def command: Set[String] = argsCount.keySet

  override def commandArgsCount(command: String): Int = argsCount(command)

  override def handle(
    command: String,
    commandArgs: Seq[String],
    builder: AppPipelineBuilder
  ): Unit =
    command match {
      case "--output-console" =>
        builder.addExporter(ConsoleExporter())

      case "--output-file" =>
        builder.addExporter(FileExporter(Paths.get(commandArgs.head)))
    }
}
