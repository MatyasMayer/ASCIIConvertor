package frontend.argument.argumentHandler

import frontend.AppPipelineBuilder

/** Handles arguments from console. */
trait ArgumentHandler {
  def command: Set[String]
  def commandArgsCount(command: String): Int

  def handle(
    command: String,
    commandArgs: Seq[String],
    builder: AppPipelineBuilder
  ): Unit
}
