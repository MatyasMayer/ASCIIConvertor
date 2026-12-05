package backend.converter

import backend.image.Image
import backend.pixel.{AsciiPixel, GreyScalePixel}
import backend.transformationTable.{
  LinearTransformationTable,
  NonLinearTransformationTable
}
import org.scalatest.funsuite.AnyFunSuite

class AsciiConverterTest extends AnyFunSuite {

  private val image: Image[GreyScalePixel] = Image(
    Vector(
      Vector(GreyScalePixel(0), GreyScalePixel(255), GreyScalePixel(10)),
      Vector(GreyScalePixel(200), GreyScalePixel(127), GreyScalePixel(128))
    )
  )

  test("keeps dimensions of the image") {
    val result =
      AsciiConverter(LinearTransformationTable(".#")).convertImage(image)
    assert(result.width == 3)
    assert(result.height == 2)
  }

  test("converts every pixel") {
    val result =
      AsciiConverter(LinearTransformationTable(".#")).convertImage(image)
    assert(result.getPixel(0, 0) == AsciiPixel('.'))
    assert(result.getPixel(1, 0) == AsciiPixel('#'))
    assert(result.getPixel(2, 0) == AsciiPixel('.'))
    assert(result.getPixel(0, 1) == AsciiPixel('#'))
    assert(result.getPixel(1, 1) == AsciiPixel('.'))
    assert(result.getPixel(2, 1) == AsciiPixel('#'))
  }

  test("1x1 image converts to single char") {
    val result = AsciiConverter(LinearTransformationTable(".#")).convertImage(
      Image(Vector(Vector(GreyScalePixel(255))))
    )
    assert(result.getPixel(0, 0) == AsciiPixel('#'))
  }

  test("works with non-linear table") {
    val image = Image(
      Vector(
        Vector(GreyScalePixel(0), GreyScalePixel(100), GreyScalePixel(255))
      )
    )
    val result =
      AsciiConverter(NonLinearTransformationTable()).convertImage(image)
    assert(result.getPixel(0, 0) == AsciiPixel(' '))
    assert(result.getPixel(1, 0) == AsciiPixel('.'))
    assert(result.getPixel(2, 0) == AsciiPixel('@'))
  }

  test("does not change the original image") {
    AsciiConverter(LinearTransformationTable(".#")).convertImage(image)
    assert(image.getPixel(0, 0) == GreyScalePixel(0))
  }
}
