package backend.transformationTable

import backend.pixel.{AsciiPixel, GreyScalePixel}
import org.scalatest.funsuite.AnyFunSuite

class BourkeTransformationTableTest extends AnyFunSuite {
  private val table = BourkeTransformationTable()

  private def transform(grey: Int): AsciiPixel =
    table.transform(GreyScalePixel(grey))

  test("0 maps to space") {
    assert(transform(0) == AsciiPixel(' '))
  }

  test("255 maps to $") {
    assert(transform(255) == AsciiPixel('$'))
  }

  test("first char changes after 4 values") {
    assert(transform(3) == AsciiPixel(' '))
    assert(transform(4) == AsciiPixel('.'))
  }

  test("middle values map to middle chars") {
    assert(transform(127) == AsciiPixel('x'))
    assert(transform(128) == AsciiPixel('n'))
  }

  test("254 maps to $") {
    assert(transform(254) == AsciiPixel('$'))
  }
}
