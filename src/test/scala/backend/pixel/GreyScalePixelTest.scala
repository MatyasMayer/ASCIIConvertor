package backend.pixel

import org.scalatest.funsuite.AnyFunSuite

class GreyScalePixelTest extends AnyFunSuite {
  test("stores grey value") {
    assert(GreyScalePixel(128).grey == 128)
  }

  test("accepts 0") {
    assert(GreyScalePixel(0).grey == 0)
  }

  test("accepts  255") {
    assert(GreyScalePixel(255).grey == 255)
  }

  test("rejects -1") {
    assertThrows[IllegalArgumentException](GreyScalePixel(-1))
  }

  test("rejects 256") {
    assertThrows[IllegalArgumentException](GreyScalePixel(256))
  }
}
