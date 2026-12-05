package backend.pixel

import org.scalatest.funsuite.AnyFunSuite

class RGBPixelTest extends AnyFunSuite {

  test("stores values") {
    val pixel = RGBPixel(10, 20, 30)
    assert(pixel.r == 10)
    assert(pixel.g == 20)
    assert(pixel.b == 30)
  }

  test("accepts 0") {
    val pixel = RGBPixel(0, 0, 0)
    assert(pixel.r == 0 && pixel.g == 0 && pixel.b == 0)
  }

  test("accepts 255") {
    val pixel = RGBPixel(255, 255, 255)
    assert(pixel.r == 255 && pixel.g == 255 && pixel.b == 255)
  }

  test("rejects -1") {
    assertThrows[IllegalArgumentException](RGBPixel(-1, 0, 0))
    assertThrows[IllegalArgumentException](RGBPixel(0, -1, 0))
    assertThrows[IllegalArgumentException](RGBPixel(0, 0, -1))
  }

  test("rejects 256") {
    assertThrows[IllegalArgumentException](RGBPixel(256, 0, 0))
    assertThrows[IllegalArgumentException](RGBPixel(0, 256, 0))
    assertThrows[IllegalArgumentException](RGBPixel(0, 0, 256))
  }

}
