package backend.filter

import backend.image.Image
import backend.pixel.GreyScalePixel
import org.scalatest.funsuite.AnyFunSuite

class InvertFilterTest extends AnyFunSuite {

  private val image: Image[GreyScalePixel] = Image(
    Vector(
      Vector(GreyScalePixel(0), GreyScalePixel(255), GreyScalePixel(100)),
      Vector(GreyScalePixel(127), GreyScalePixel(128), GreyScalePixel(50))
    )
  )

  test("black becomes white") {
    assert(InvertFilter().filter(image).getPixel(0, 0) == GreyScalePixel(255))
  }

  test("white becomes black") {
    assert(InvertFilter().filter(image).getPixel(1, 0) == GreyScalePixel(0))
  }

  test("all pixels are inverted") {
    val result = InvertFilter().filter(image)
    assert(result.getPixel(0, 0) == GreyScalePixel(255))
    assert(result.getPixel(1, 0) == GreyScalePixel(0))
    assert(result.getPixel(2, 0) == GreyScalePixel(155))
    assert(result.getPixel(0, 1) == GreyScalePixel(128))
    assert(result.getPixel(1, 1) == GreyScalePixel(127))
    assert(result.getPixel(2, 1) == GreyScalePixel(205))
  }

  test("keeps dimensions of the image") {
    val result = InvertFilter().filter(image)
    assert(result.width == 3)
    assert(result.height == 2)
  }

  test("inverting twice gives the original image") {
    val result = InvertFilter().filter(InvertFilter().filter(image))
    assert(result.getPixel(0, 0) == GreyScalePixel(0))
    assert(result.getPixel(2, 0) == GreyScalePixel(100))
    assert(result.getPixel(2, 1) == GreyScalePixel(50))
  }

  test("does not change the original image") {
    InvertFilter().filter(image)
    assert(image.getPixel(0, 0) == GreyScalePixel(0))
  }
}
