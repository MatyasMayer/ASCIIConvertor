package frontend.argument.argumentHandler

import backend.importer.{Importer, JpgImporter, PngImporter, RngImporter}
import backend.pixel.RGBPixel
import frontend.AppPipelineBuilder
import org.scalatest.funsuite.AnyFunSuite

import java.nio.file.Paths

class ImporterArgumentHandlerTest extends AnyFunSuite {

  private class ImporterBuilder extends AppPipelineBuilder {
    var importer: Option[Importer] = None
    override def setImporter(importer: Importer): Unit = this.importer = Some(
      importer
    )
  }

  private val handler = ImporterArgumentHandler()

  private val png: String =
    Paths.get(getClass.getResource("/importer/colorTest.png").toURI).toString
  private val jpg: String =
    Paths.get(getClass.getResource("/importer/colorTest.jpg").toURI).toString

  private def handle(command: String, commandArgs: Seq[String]): Importer = {
    val builder = ImporterBuilder()
    handler.handle(command, commandArgs, builder)
    builder.importer.getOrElse(fail("no importer was set"))
  }

  test("knows --image and --image-random") {
    assert(handler.command == Set("--image", "--image-random"))
  }

  test("--image takes one value, --image-random none") {
    assert(handler.commandArgsCount("--image") == 1)
    assert(handler.commandArgsCount("--image-random") == 0)
  }

  test("--image with .png loads the png file") {
    val importer = handle("--image", Seq(png))
    assert(importer.getClass == classOf[PngImporter])
    assert(importer.importImage().getPixel(0, 0) == RGBPixel(0, 255, 0))
  }

  test("--image with .jpg loads the jpg file") {
    val importer = handle("--image", Seq(jpg))
    assert(importer.getClass == classOf[JpgImporter])
    assert(importer.importImage().width == 3)
  }

  test("--image with .jpeg uses jpg importer") {
    assert(
      handle("--image", Seq("photo.jpeg")).getClass == classOf[JpgImporter]
    )
  }

  test("--image with uppercase .PNG uses png importer") {
    assert(handle("--image", Seq("photo.PNG")).getClass == classOf[PngImporter])
  }

  test("--image with relative path in folder") {
    assert(
      handle("--image", Seq("../images/photo.png")).getClass == classOf[
        PngImporter
      ]
    )
  }

  test("--image with .gif is rejected") {
    assertThrows[IllegalArgumentException](handle("--image", Seq("photo.gif")))
  }

  test("--image without extension is rejected") {
    assertThrows[IllegalArgumentException](handle("--image", Seq("photo")))
  }

  test("--image-random uses random generator") {
    val importer = handle("--image-random", Seq())
    assert(importer.getClass == classOf[RngImporter])
    val image = importer.importImage()
    assert(image.width >= 1 && image.width <= 400)
  }
}
