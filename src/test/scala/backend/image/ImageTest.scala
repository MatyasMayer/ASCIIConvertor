package backend.image

import backend.pixel.{AsciiPixel, GreyScalePixel}
import org.scalatest.funsuite.AnyFunSuite

class ImageTest extends AnyFunSuite {
  private def grey(value: Int): GreyScalePixel = GreyScalePixel(value)

  private val image: Image[GreyScalePixel] = Image(
    Vector(
      Vector(grey(0), grey(1), grey(2)),
      Vector(grey(10), grey(11), grey(12))
    )
  )

  test("width is number of columns, height is number of rows") {
    assert(image.width == 3)
    assert(image.height == 2)
  }

  test("getPixel returns correct pixels") {
    assert(image.getPixel(0, 0) == grey(0))
    assert(image.getPixel(2, 0) == grey(2))
    assert(image.getPixel(0, 1) == grey(10))
    assert(image.getPixel(2, 1) == grey(12))
  }

  test("empty image is rejected") {
    assertThrows[IllegalArgumentException](
      Image(Vector.empty[Vector[GreyScalePixel]])
    )
  }

  test("image with empty row is rejected") {
    assertThrows[IllegalArgumentException](
      Image(Vector(Vector.empty[GreyScalePixel]))
    )
  }

  test("different length rows are rejected") {
    assertThrows[IllegalArgumentException](
      Image(Vector(Vector(grey(0), grey(1)), Vector(grey(2))))
    )
  }

  test("getPixel with negative x is rejected") {
    assertThrows[IllegalArgumentException](image.getPixel(-1, 0))
  }

  test("getPixel with x equal to width is rejected") {
    assertThrows[IllegalArgumentException](image.getPixel(3, 0))
  }

  test("getPixel with negative y is rejected") {
    assertThrows[IllegalArgumentException](image.getPixel(0, -1))
  }

  test("getPixel with y equal to height is rejected") {
    assertThrows[IllegalArgumentException](image.getPixel(0, 2))
  }

  test("map keeps indexes and maps every pixel") {
    val mapped = image.map(p => AsciiPixel(('a' + p.grey).toChar))
    assert(mapped.width == 3)
    assert(mapped.height == 2)
    assert(mapped.getPixel(0, 0) == AsciiPixel('a'))
    assert(mapped.getPixel(2, 0) == AsciiPixel('c'))
    assert(mapped.getPixel(0, 1) == AsciiPixel('k'))
    assert(mapped.getPixel(2, 1) == AsciiPixel('m'))
  }

  test("image is immutable") {
    image.map(_ => grey(255))
    assert(image.getPixel(0, 0) == grey(0))
  }
}
