package backend.filter

import backend.image.Image
import backend.pixel.GreyScalePixel
import org.scalatest.funsuite.AnyFunSuite

class BrightnessFilterTest extends AnyFunSuite {
  private val image: Image[GreyScalePixel] = Image(
    Vector(
      Vector(GreyScalePixel(0), GreyScalePixel(100), GreyScalePixel(255)),
      Vector(GreyScalePixel(5), GreyScalePixel(128), GreyScalePixel(250))
    )
  )

  test("positive value makes pixels brighter") {
    val result = BrightnessFilter(10).filter(image)
    assert(result.getPixel(1, 0) == GreyScalePixel(110))
    assert(result.getPixel(1, 1) == GreyScalePixel(138))
  }

  test("negative value makes pixels darker") {
    val result = BrightnessFilter(-10).filter(image)
    assert(result.getPixel(1, 0) == GreyScalePixel(90))
    assert(result.getPixel(1, 1) == GreyScalePixel(118))
  }

  test("zero keeps pixels the same") {
    val result = BrightnessFilter(0).filter(image)
    assert(result.getPixel(0, 0) == GreyScalePixel(0))
    assert(result.getPixel(1, 0) == GreyScalePixel(100))
    assert(result.getPixel(2, 0) == GreyScalePixel(255))
  }

  test("value above 255 maps to 255") {
    val result = BrightnessFilter(10).filter(image)
    assert(result.getPixel(2, 0) == GreyScalePixel(255))
    assert(result.getPixel(2, 1) == GreyScalePixel(255))
  }

  test("value below 0 maps to 0") {
    val result = BrightnessFilter(-10).filter(image)
    assert(result.getPixel(0, 0) == GreyScalePixel(0))
    assert(result.getPixel(0, 1) == GreyScalePixel(0))
  }

  test("big value makes everything white") {
    val result = BrightnessFilter(1000).filter(image)
    assert(result.getPixel(0, 0) == GreyScalePixel(255))
    assert(result.getPixel(1, 1) == GreyScalePixel(255))
  }

  test("small value makes everything black") {
    val result = BrightnessFilter(-1000).filter(image)
    assert(result.getPixel(2, 0) == GreyScalePixel(0))
    assert(result.getPixel(1, 1) == GreyScalePixel(0))
  }

  test("keeps dimensions of the image") {
    val result = BrightnessFilter(10).filter(image)
    assert(result.width == 3)
    assert(result.height == 2)
  }

  test("does not change the original image") {
    BrightnessFilter(50).filter(image)
    assert(image.getPixel(1, 0) == GreyScalePixel(100))
  }
}
