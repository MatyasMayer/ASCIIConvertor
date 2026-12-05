package backend.filter

import backend.image.Image
import backend.pixel.GreyScalePixel
import org.scalatest.funsuite.AnyFunSuite

class ScaleFilterTest extends AnyFunSuite {

  private val square: Image[GreyScalePixel] = Image(
    Vector(
      Vector(GreyScalePixel(10), GreyScalePixel(20)),
      Vector(GreyScalePixel(30), GreyScalePixel(40))
    )
  )

  private val rectangle: Image[GreyScalePixel] = Image(
    Vector(
      Vector(
        GreyScalePixel(1),
        GreyScalePixel(2),
        GreyScalePixel(3),
        GreyScalePixel(4)
      ),
      Vector(
        GreyScalePixel(5),
        GreyScalePixel(6),
        GreyScalePixel(7),
        GreyScalePixel(8)
      )
    )
  )

  test("scale 1 keeps the image the same") {
    val result = ScaleFilter(1).filter(square)
    assert(result.width == 2)
    assert(result.height == 2)
    assert(result.getPixel(0, 0) == GreyScalePixel(10))
    assert(result.getPixel(1, 1) == GreyScalePixel(40))
  }

  test("scale 4 doubles width and height") {
    val result = ScaleFilter(4).filter(rectangle)
    assert(result.width == 8)
    assert(result.height == 4)
  }

  test("scale 4 turns every pixel into 2x2 block") {
    val result = ScaleFilter(4).filter(square)
    assert(result.getPixel(0, 0) == GreyScalePixel(10))
    assert(result.getPixel(1, 0) == GreyScalePixel(10))
    assert(result.getPixel(0, 1) == GreyScalePixel(10))
    assert(result.getPixel(1, 1) == GreyScalePixel(10))
    assert(result.getPixel(2, 0) == GreyScalePixel(20))
    assert(result.getPixel(3, 1) == GreyScalePixel(20))
    assert(result.getPixel(0, 2) == GreyScalePixel(30))
    assert(result.getPixel(1, 3) == GreyScalePixel(30))
    assert(result.getPixel(2, 2) == GreyScalePixel(40))
    assert(result.getPixel(3, 3) == GreyScalePixel(40))
  }

  test("scale 4 on 1x1 image gives 2x2 image of the same pixel") {
    val result = ScaleFilter(4).filter(Image(Vector(Vector(GreyScalePixel(7)))))
    assert(result.width == 2)
    assert(result.height == 2)
    assert(result.getPixel(1, 1) == GreyScalePixel(7))
  }

  test("scale 0.25 halves width and height") {
    val result = ScaleFilter(0.25).filter(rectangle)
    assert(result.width == 2)
    assert(result.height == 1)
  }

  test("scale 0.25 takes top left pixel of every 2x2 block") {
    val result = ScaleFilter(0.25).filter(rectangle)
    assert(result.getPixel(0, 0) == GreyScalePixel(1))
    assert(result.getPixel(1, 0) == GreyScalePixel(3))
  }

  test("scale 0.25 on odd size drops the last row and column") {
    val odd = Image(
      Vector(
        Vector(GreyScalePixel(1), GreyScalePixel(2), GreyScalePixel(3)),
        Vector(GreyScalePixel(4), GreyScalePixel(5), GreyScalePixel(6)),
        Vector(GreyScalePixel(7), GreyScalePixel(8), GreyScalePixel(9))
      )
    )
    val result = ScaleFilter(0.25).filter(odd)
    assert(result.width == 1)
    assert(result.height == 1)
    assert(result.getPixel(0, 0) == GreyScalePixel(1))
  }

  test("scale 0.25 on 1x1 image keeps 1x1") {
    val result =
      ScaleFilter(0.25).filter(Image(Vector(Vector(GreyScalePixel(7)))))
    assert(result.width == 1)
    assert(result.height == 1)
    assert(result.getPixel(0, 0) == GreyScalePixel(7))
  }

  test("scale 4 then 0.25 gives the original image") {
    val result = ScaleFilter(0.25).filter(ScaleFilter(4).filter(rectangle))
    assert(result.width == 4)
    assert(result.height == 2)
    assert(result.getPixel(0, 0) == GreyScalePixel(1))
    assert(result.getPixel(3, 0) == GreyScalePixel(4))
    assert(result.getPixel(0, 1) == GreyScalePixel(5))
    assert(result.getPixel(3, 1) == GreyScalePixel(8))
  }

  test("does not change the original image") {
    ScaleFilter(4).filter(square)
    assert(square.width == 2)
    assert(square.getPixel(0, 0) == GreyScalePixel(10))
  }

  test("scale 2 is rejected") {
    assertThrows[IllegalArgumentException](ScaleFilter(2))
  }

  test("scale 0.5 is rejected") {
    assertThrows[IllegalArgumentException](ScaleFilter(0.5))
  }

  test("scale 0 is rejected") {
    assertThrows[IllegalArgumentException](ScaleFilter(0))
  }

  test("negative scale is rejected") {
    assertThrows[IllegalArgumentException](ScaleFilter(-4))
  }
}
