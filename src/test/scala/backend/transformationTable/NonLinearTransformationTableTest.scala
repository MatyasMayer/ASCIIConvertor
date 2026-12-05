package backend.transformationTable

import backend.pixel.{AsciiPixel, GreyScalePixel}
import backend.transformationTable.NonLinearTransformationTable
import org.scalatest.funsuite.AnyFunSuite

class NonLinearTransformationTableTest extends AnyFunSuite {
  private val table = NonLinearTransformationTable()

  private def transform(grey: Int): AsciiPixel =
    table.transform(GreyScalePixel(grey))

  test("0 maps to space") {
    assert(transform(0) == AsciiPixel(' '))
  }

  test("255 maps to @") {
    assert(transform(255) == AsciiPixel('@'))
  }

  test("threshold value returns right char") {
    assert(transform(60) == AsciiPixel(' '))
    assert(transform(140) == AsciiPixel('.'))
    assert(transform(245) == AsciiPixel('%'))
  }

  test("bands are not equal") {
    assert(transform(30) == AsciiPixel(' '))
    assert(transform(100) == AsciiPixel('.'))
    assert(transform(140) == AsciiPixel('.'))
    assert(transform(246) == AsciiPixel('@'))
    assert(transform(255) == AsciiPixel('@'))
  }

  test("every grey value maps") {
    (0 to 255).foreach(g => transform(g))
  }
}
