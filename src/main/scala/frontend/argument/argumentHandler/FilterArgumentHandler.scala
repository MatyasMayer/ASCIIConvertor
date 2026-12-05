package frontend.argument.argumentHandler

import backend.filter.{BrightnessFilter, InvertFilter, ScaleFilter}
import frontend.AppPipelineBuilder

/** Handles --invert, --brightness and --scale */
class FilterArgumentHandler extends ArgumentHandler {
  private val argsCount: Map[String, Int] =
    Map(("--invert", 0), ("--brightness", 1), ("--scale", 1))

  override def command: Set[String] = argsCount.keySet

  override def commandArgsCount(command: String): Int = argsCount(command)

  override def handle(
    command: String,
    commandArgs: Seq[String],
    builder: AppPipelineBuilder
  ): Unit =
    command match {
      case "--invert" =>
        builder.addFilter(InvertFilter())

      case "--brightness" =>
        val value = commandArgs.head.toIntOption
          .getOrElse(
            throw new IllegalArgumentException(
              "Brightness must be a whole number"
            )
          )
        builder.addFilter(BrightnessFilter(value))

      case "--scale" =>
        val value = commandArgs.head.toDoubleOption
          .getOrElse(
            throw new IllegalArgumentException("Scale must be a 0.25, 1 or 4")
          )
        builder.addFilter(ScaleFilter(value))
    }
}
