package backend.pixel

import org.scalatest.funsuite.AnyFunSuite

class AsciiPixelTest extends AnyFunSuite {
  test("stores char") {
    assert(AsciiPixel('@').char == '@')
  }

  test("pixels with same char are equal") {
    assert(AsciiPixel('#') == AsciiPixel('#'))
  }

}
