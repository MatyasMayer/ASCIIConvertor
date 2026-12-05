package frontend.argument.argumentHandler

import backend.transformationTable.{
  BourkeTransformationTable,
  LinearTransformationTable,
  NonLinearTransformationTable,
  TransformationTable
}
import frontend.AppPipelineBuilder

/** Handles --table and --custom-table. */
class TransformationTableArgumentHandler extends ArgumentHandler {
  private val argsCount: Map[String, Int] =
    Map(("--table", 1), ("--custom-table", 1))

  private val tables: Map[String, TransformationTable] = Map(
    ("bourke", BourkeTransformationTable()),
    ("nonlinear", NonLinearTransformationTable())
  )

  override def command: Set[String] = argsCount.keySet

  override def commandArgsCount(command: String): Int = argsCount(command)

  override def handle(
    command: String,
    commandArgs: Seq[String],
    builder: AppPipelineBuilder
  ): Unit =
    command match {
      case "--table" =>
        val table = tables
          .getOrElse(
            commandArgs.head,
            throw new IllegalArgumentException(
              "Unknown table " + commandArgs.head
            )
          )
        builder.setTransformationTable(table)

      case "--custom-table" =>
        builder.setTransformationTable(
          LinearTransformationTable(commandArgs.head)
        )
    }
}
