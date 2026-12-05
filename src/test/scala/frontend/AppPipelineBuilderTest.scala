package frontend

import backend.exporter.ConsoleExporter
import backend.filter.{BrightnessFilter, InvertFilter}
import backend.image.Image
import backend.importer.Importer
import backend.pixel.RGBPixel
import backend.transformationTable.LinearTransformationTable
import org.scalatest.funsuite.AnyFunSuite

import java.io.ByteArrayOutputStream

class AppPipelineBuilderTest extends AnyFunSuite {

  private class TempImporter(image: Image[RGBPixel]) extends Importer {
    override def importImage(): Image[RGBPixel] = image
  }

  private val black = TempImporter(Image(Vector(Vector(RGBPixel(0, 0, 0)))))
  private val white = TempImporter(
    Image(Vector(Vector(RGBPixel(255, 255, 255))))
  )

  test("build without importer is rejected") {
    assertThrows[IllegalArgumentException](AppPipelineBuilder().build())
  }

  test("without table the default bourke table is used") {
    val output = new ByteArrayOutputStream()
    val builder = AppPipelineBuilder()
    builder.setImporter(white)
    builder.addExporter(ConsoleExporter(output))
    builder.build().run()
    assert(output.toString == "$\n")
  }

  test("given table is used") {
    val output = new ByteArrayOutputStream()
    val builder = AppPipelineBuilder()
    builder.setImporter(white)
    builder.setTransformationTable(LinearTransformationTable(".#"))
    builder.addExporter(ConsoleExporter(output))
    builder.build().run()
    assert(output.toString == "#\n")
  }

  test("last set importer is used") {
    val output = new ByteArrayOutputStream()
    val builder = AppPipelineBuilder()
    builder.setImporter(white)
    builder.setImporter(black)
    builder.setTransformationTable(LinearTransformationTable(".#"))
    builder.addExporter(ConsoleExporter(output))
    builder.build().run()
    assert(output.toString == ".\n")
  }

  test("filters keep the order they were added in") {
    // black: invert -> 255, then -200 -> 55 -> '.'
    val invertFirst = new ByteArrayOutputStream()
    val first = AppPipelineBuilder()
    first.setImporter(black)
    first.setTransformationTable(LinearTransformationTable(".#"))
    first.addFilter(InvertFilter())
    first.addFilter(BrightnessFilter(-200))
    first.addExporter(ConsoleExporter(invertFirst))
    first.build().run()

    // black: -200 -> 0, then invert -> 255 -> '#'
    val brightnessFirst = new ByteArrayOutputStream()
    val second = AppPipelineBuilder()
    second.setImporter(black)
    second.setTransformationTable(LinearTransformationTable(".#"))
    second.addFilter(BrightnessFilter(-200))
    second.addFilter(InvertFilter())
    second.addExporter(ConsoleExporter(brightnessFirst))
    second.build().run()

    assert(invertFirst.toString == ".\n")
    assert(brightnessFirst.toString == "#\n")
  }

  test("every added exporter gets the image") {
    val firstOutput = new ByteArrayOutputStream()
    val secondOutput = new ByteArrayOutputStream()
    val builder = AppPipelineBuilder()
    builder.setImporter(white)
    builder.setTransformationTable(LinearTransformationTable(".#"))
    builder.addExporter(ConsoleExporter(firstOutput))
    builder.addExporter(ConsoleExporter(secondOutput))
    builder.build().run()
    assert(firstOutput.toString == "#\n")
    assert(secondOutput.toString == "#\n")
  }
}
