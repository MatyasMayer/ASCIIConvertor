package backend.transformationTable

import backend.pixel.{AsciiPixel, GreyScalePixel}
import org.scalatest.funsuite.AnyFunSuite

class LinearTransformationTableTest extends AnyFunSuite {
  private val table = LinearTransformationTable("abcd")

  private def transform(t: TransformationTable, grey: Int): AsciiPixel =
    t.transform(GreyScalePixel(grey))

  test("0 maps to a") {
    assert(transform(table, 0) == AsciiPixel('a'))
  }

  test("255 maps tod") {
    assert(transform(table, 255) == AsciiPixel('d'))
  }

  test("range is split equally") {
    assert(transform(table, 63) == AsciiPixel('a'))
    assert(transform(table, 64) == AsciiPixel('b'))
    assert(transform(table, 127) == AsciiPixel('b'))
    assert(transform(table, 128) == AsciiPixel('c'))
    assert(transform(table, 191) == AsciiPixel('c'))
    assert(transform(table, 192) == AsciiPixel('d'))
  }

  test("single char table returns that char") {
    val single = LinearTransformationTable("#")
    assert(transform(single, 0) == AsciiPixel('#'))
    assert(transform(single, 128) == AsciiPixel('#'))
    assert(transform(single, 255) == AsciiPixel('#'))
  }

  test("256 char table maps every grey value to its assigned char") {
    val chars = (0 until 256).map(_.toChar).mkString
    val full = LinearTransformationTable(chars)
    (0 to 255).foreach(g => assert(transform(full, g) == AsciiPixel(g.toChar)))
  }

  test("table longer than 256 chars does not go out of bounds") {
    val long = LinearTransformationTable("x" * 299 + "y")
    assert(transform(long, 0) == AsciiPixel('x'))
    assert(transform(long, 255) == AsciiPixel('x'))
  }

  test("empty table rejected") {
    assertThrows[IllegalArgumentException](LinearTransformationTable(""))
  }
}
