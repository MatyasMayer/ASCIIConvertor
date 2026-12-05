package backend.exporter

import backend.image.Image
import backend.pixel.AsciiPixel
import org.scalatest.funsuite.AnyFunSuite

import java.io.ByteArrayOutputStream

class ConsoleExporterTest extends AnyFunSuite {

  private val wide: Image[AsciiPixel] = Image(
    Vector(
      Vector(AsciiPixel('a'), AsciiPixel('b'), AsciiPixel('c')),
      Vector(AsciiPixel('d'), AsciiPixel('e'), AsciiPixel('f'))
    )
  )

  private val tall: Image[AsciiPixel] = Image(
    Vector(
      Vector(AsciiPixel('a')),
      Vector(AsciiPixel('b')),
      Vector(AsciiPixel('c'))
    )
  )

  private val onePixel: Image[AsciiPixel] = Image(
    Vector(Vector(AsciiPixel('x')))
  )

  test("one pixel is one char and a newline") {
    val output = new ByteArrayOutputStream()
    ConsoleExporter(output).exportImage(onePixel)
    assert(output.toString == "x\n")
  }

  test("wide is exported row by row") {
    val output = new ByteArrayOutputStream()
    ConsoleExporter(output).exportImage(wide)
    assert(output.toString == "abc\ndef\n")
  }

  test("tall is exported row by row") {
    val output = new ByteArrayOutputStream()
    ConsoleExporter(output).exportImage(tall)
    assert(output.toString == "a\nb\nc\n")
  }

  test("spaces are exported") {
    val spaces =
      Image(Vector(Vector(AsciiPixel(' '), AsciiPixel('.'), AsciiPixel(' '))))
    val output = new ByteArrayOutputStream()
    ConsoleExporter(output).exportImage(spaces)
    assert(output.toString == " . \n")
  }

  test("stream stays open") {
    val output = new ByteArrayOutputStream()
    val exporter = ConsoleExporter(output)
    exporter.exportImage(onePixel)
    exporter.exportImage(wide)
    assert(output.toString == "x\nabc\ndef\n")
  }
}
