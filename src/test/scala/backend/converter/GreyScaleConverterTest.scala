package backend.converter

import backend.image.Image
import backend.pixel.{GreyScalePixel, RGBPixel}
import org.scalatest.funsuite.AnyFunSuite

class GreyScaleConverterTest extends AnyFunSuite {
  private val converter = new GreyScaleConverter

  private def convert(pixel: RGBPixel): GreyScalePixel =
    converter.convertImage(Image(Vector(Vector(pixel)))).getPixel(0, 0)

  test("white converts to 255") {
    assert(convert(RGBPixel(255, 255, 255)) == GreyScalePixel(255))
  }

  test("black converts to 0") {
    assert(convert(RGBPixel(0, 0, 0)) == GreyScalePixel(0))
  }

  test("r:100,g:0,b:0 converts to 30") {
    assert(convert(RGBPixel(100, 0, 0)) == GreyScalePixel(30))
  }

  test("r:0,g:100,b:0 converts to 59") {
    assert(convert(RGBPixel(0, 100, 0)) == GreyScalePixel(59))
  }

  test("r:0,g:0,b:100 converts to 11") {
    assert(convert(RGBPixel(0, 0, 100)) == GreyScalePixel(11))
  }

  test("result is rounded to nearest") {
    assert(convert(RGBPixel(0, 255, 0)) == GreyScalePixel(150))
    assert(convert(RGBPixel(0, 0, 255)) == GreyScalePixel(28))
    assert(convert(RGBPixel(5, 0, 0)) == GreyScalePixel(2))
  }

  test("whole image keeps size and converts every pixel") {
    val image = Image(
      Vector(
        Vector(RGBPixel(0, 0, 0), RGBPixel(255, 255, 255)),
        Vector(RGBPixel(100, 0, 0), RGBPixel(0, 0, 100))
      )
    )
    val result = converter.convertImage(image)
    assert(result.width == 2)
    assert(result.height == 2)
    assert(result.getPixel(0, 0) == GreyScalePixel(0))
    assert(result.getPixel(1, 0) == GreyScalePixel(255))
    assert(result.getPixel(0, 1) == GreyScalePixel(30))
    assert(result.getPixel(1, 1) == GreyScalePixel(11))
  }
}
