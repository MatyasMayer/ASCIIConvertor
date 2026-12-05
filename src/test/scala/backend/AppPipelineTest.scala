package backend

import backend.exporter.ConsoleExporter
import backend.filter.{BrightnessFilter, InvertFilter, ScaleFilter}
import backend.image.Image
import backend.importer.Importer
import backend.pixel.RGBPixel
import backend.transformationTable.LinearTransformationTable
import org.scalatest.funsuite.AnyFunSuite

import java.io.ByteArrayOutputStream

class AppPipelineTest extends AnyFunSuite {

  private class TempImporter(image: Image[RGBPixel]) extends Importer {
    override def importImage(): Image[RGBPixel] = image
  }

  private val importer = TempImporter(
    Image(Vector(Vector(RGBPixel(0, 0, 0), RGBPixel(255, 255, 255))))
  )

  private val table = LinearTransformationTable(".#")

  test(
    "without filters image goes through greyscale conversion and ascii conversion to the exporter"
  ) {
    val output = new ByteArrayOutputStream()
    AppPipeline(importer, List(), table, List(ConsoleExporter(output))).run()
    assert(output.toString == ".#\n")
  }

  test("filter is applied") {
    val output = new ByteArrayOutputStream()
    AppPipeline(
      importer,
      List(InvertFilter()),
      table,
      List(ConsoleExporter(output))
    ).run()
    assert(output.toString == "#.\n")
  }

  test("filters are applied in the given order") {
    val invertFirst = new ByteArrayOutputStream()
    AppPipeline(
      importer,
      List(InvertFilter(), BrightnessFilter(-200)),
      table,
      List(ConsoleExporter(invertFirst))
    ).run()

    val brightnessFirst = new ByteArrayOutputStream()
    AppPipeline(
      importer,
      List(BrightnessFilter(-200), InvertFilter()),
      table,
      List(ConsoleExporter(brightnessFirst))
    ).run()

    assert(invertFirst.toString == "..\n")
    assert(brightnessFirst.toString == "##\n")
  }

  test("filter that change size is applied") {
    val output = new ByteArrayOutputStream()
    AppPipeline(
      importer,
      List(ScaleFilter(4)),
      table,
      List(ConsoleExporter(output))
    ).run()
    assert(output.toString == "..##\n..##\n")
  }

  test("image is sent to every exporter") {
    val first = new ByteArrayOutputStream()
    val second = new ByteArrayOutputStream()
    AppPipeline(
      importer,
      List(),
      table,
      List(ConsoleExporter(first), ConsoleExporter(second))
    ).run()
    assert(first.toString == ".#\n")
    assert(second.toString == ".#\n")
  }

  test("runs without exporters") {
    AppPipeline(importer, List(), table, List()).run()
  }
}
