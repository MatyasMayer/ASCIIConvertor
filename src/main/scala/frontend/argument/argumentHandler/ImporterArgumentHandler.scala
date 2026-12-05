package frontend.argument.argumentHandler

import backend.importer.{JpgImporter, PngImporter, RngImporter}
import frontend.AppPipelineBuilder

import java.nio.file.{Path, Paths}

/** Handles --image and --image-rando. Importer for --image is chosen by file
  * extension.
  */
class ImporterArgumentHandler extends ArgumentHandler {
  private val argsCount: Map[String, Int] =
    Map(("--image", 1), ("--image-random", 0))

  override def command: Set[String] = argsCount.keySet

  override def commandArgsCount(command: String): Int = argsCount(command)

  override def handle(
    command: String,
    commandArgs: Seq[String],
    builder: AppPipelineBuilder
  ): Unit =
    command match {
      case "--image" =>
        val path: Path = Paths.get(commandArgs.head)
        val fileFormat: String = path.getFileName.toString
          .substring(path.getFileName.toString.lastIndexOf('.') + 1)
          .toLowerCase

        if fileFormat == "png" then builder.setImporter(PngImporter(path))
        else if fileFormat == "jpg" || fileFormat == "jpeg" then
          builder.setImporter(JpgImporter(path))
        else
          throw new IllegalArgumentException(
            "Unsupported image format"
          )

      case "--image-random" =>
        builder.setImporter(RngImporter(System.currentTimeMillis()))
    }
}
