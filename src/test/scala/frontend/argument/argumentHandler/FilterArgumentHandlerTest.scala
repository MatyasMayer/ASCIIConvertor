package frontend.argument.argumentHandler

import backend.filter.Filter
import backend.image.Image
import backend.pixel.GreyScalePixel
import frontend.AppPipelineBuilder
import org.scalatest.funsuite.AnyFunSuite

class FilterArgumentHandlerTest extends AnyFunSuite {

  private class FilterBuilder extends AppPipelineBuilder {
    var filters: List[Filter] = List()
    override def addFilter(filter: Filter): Unit = filters =
      filters.appended(filter)
  }

  private val handler = FilterArgumentHandler()

  private val image: Image[GreyScalePixel] = Image(
    Vector(Vector(GreyScalePixel(100)))
  )

  private def handle(
    command: String,
    commandArgs: Seq[String]
  ): List[Filter] = {
    val builder = FilterBuilder()
    handler.handle(command, commandArgs, builder)
    builder.filters
  }

  test("knows --invert, --brightness and --scale") {
    assert(handler.command == Set("--invert", "--brightness", "--scale"))
  }

  test("--invert takes no value, --brightness and --scale take one") {
    assert(handler.commandArgsCount("--invert") == 0)
    assert(handler.commandArgsCount("--brightness") == 1)
    assert(handler.commandArgsCount("--scale") == 1)
  }

  test("--invert adds invert filter") {
    val filters = handle("--invert", Seq())
    assert(filters.size == 1)
    assert(filters.head.filter(image).getPixel(0, 0) == GreyScalePixel(155))
  }

  test("--brightness with positive value") {
    val filters = handle("--brightness", Seq("20"))
    assert(filters.head.filter(image).getPixel(0, 0) == GreyScalePixel(120))
  }

  test("--brightness with negative value") {
    val filters = handle("--brightness", Seq("-20"))
    assert(filters.head.filter(image).getPixel(0, 0) == GreyScalePixel(80))
  }

  test("--brightness with plus sign") {
    val filters = handle("--brightness", Seq("+20"))
    assert(filters.head.filter(image).getPixel(0, 0) == GreyScalePixel(120))
  }

  test("--brightness with text is rejected") {
    assertThrows[IllegalArgumentException](handle("--brightness", Seq("abc")))
  }

  test("--brightness with decimal number is rejected") {
    assertThrows[IllegalArgumentException](handle("--brightness", Seq("1.5")))
  }

  test("--scale 4 makes the image bigger") {
    val filters = handle("--scale", Seq("4"))
    assert(filters.head.filter(image).width == 2)
  }

  test("--scale 0.25 is accepted") {
    val filters = handle("--scale", Seq("0.25"))
    assert(filters.head.filter(image).width == 1)
  }

  test("--scale with text is rejected") {
    assertThrows[IllegalArgumentException](handle("--scale", Seq("abc")))
  }

  test("--scale with unsupported value is rejected") {
    assertThrows[IllegalArgumentException](handle("--scale", Seq("2")))
  }
}
