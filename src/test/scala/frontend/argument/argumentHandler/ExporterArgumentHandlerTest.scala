package frontend.argument.argumentHandler

import backend.exporter.{ConsoleExporter, Exporter, FileExporter}
import backend.image.Image
import backend.pixel.AsciiPixel
import frontend.AppPipelineBuilder
import org.scalatest.funsuite.AnyFunSuite

import java.io.IOException
import java.nio.file.{Files, Paths}

class ExporterArgumentHandlerTest extends AnyFunSuite {

  private class ExporterBuilder extends AppPipelineBuilder {
    var exporters: List[Exporter] = List()
    override def addExporter(exporter: Exporter): Unit = exporters =
      exporters.appended(exporter)
  }

  private val handler = ExporterArgumentHandler()

  private def handle(
    command: String,
    commandArgs: Seq[String]
  ): List[Exporter] = {
    val builder = ExporterBuilder()
    handler.handle(command, commandArgs, builder)
    builder.exporters
  }

  test("knows --output-console and --output-file") {
    assert(handler.command == Set("--output-console", "--output-file"))
  }

  test("--output-console takes no value, --output-file one") {
    assert(handler.commandArgsCount("--output-console") == 0)
    assert(handler.commandArgsCount("--output-file") == 1)
  }

  test("--output-console adds console exporter") {
    val exporters = handle("--output-console", Seq())
    assert(exporters.size == 1)
    assert(exporters.head.getClass == classOf[ConsoleExporter])
  }

  test("--output-file writes to the given file") {
    val path = Files.createTempFile("handler-test", ".txt")
    path.toFile.deleteOnExit()

    val exporters = handle("--output-file", Seq(path.toString))
    assert(exporters.head.getClass == classOf[FileExporter])

    exporters.head.exportImage(
      Image(Vector(Vector(AsciiPixel('a'), AsciiPixel('b'))))
    )
    assert(Files.readString(path) == "ab\n")
  }

  test("--output-file into non-existent directory is rejected") {
    val path = Paths.get("does-not-exist", "out.txt")
    assertThrows[IOException](handle("--output-file", Seq(path.toString)))
  }
}
