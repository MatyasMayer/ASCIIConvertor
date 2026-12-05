package backend.importer

import backend.image.Image
import backend.pixel.RGBPixel
import org.scalatest.funsuite.AnyFunSuite

import java.io.IOException
import java.nio.file.{Files, Path, Paths, StandardCopyOption}

class PngImporterTest extends AnyFunSuite {
  private val white = RGBPixel(255, 255, 255)

  private val png: Path =
    Paths.get(getClass.getResource("/importer/colorTest.png").toURI)
  private val jpg: Path =
    Paths.get(getClass.getResource("/importer/colorTest.jpg").toURI)

  private def copy(format: String): Path = {
    val path = Files.createTempFile("test", format)
    path.toFile.deleteOnExit()
    Files.copy(png, path, StandardCopyOption.REPLACE_EXISTING)
    path
  }

  private def get(): Image[RGBPixel] = PngImporter(png).importImage()

  test("loads dimensions 3x3") {
    val image = get()
    assert(image.width == 3)
    assert(image.height == 3)
  }

  test("top left is green") {
    assert(get().getPixel(0, 0) == RGBPixel(0, 255, 0))
  }

  test("top right is red") {
    assert(get().getPixel(2, 0) == RGBPixel(255, 0, 0))
  }

  test("bottom right is blue") {
    assert(get().getPixel(2, 2) == RGBPixel(0, 0, 255))
  }

  test("center is r:100,g:100,b:100") {
    assert(get().getPixel(1, 1) == RGBPixel(100, 100, 100))
  }

  test("other pixels are white") {
    val image = get()
    assert(image.getPixel(1, 0) == white)
    assert(image.getPixel(0, 1) == white)
    assert(image.getPixel(2, 1) == white)
    assert(image.getPixel(0, 2) == white)
    assert(image.getPixel(1, 2) == white)
  }

  test("accepts uppercase extension .PNG") {
    assert(PngImporter(copy(".PNG")).importImage().width == 3)
  }

  test("rejects file with .jpg extension") {
    assertThrows[IllegalArgumentException](PngImporter(jpg).importImage())
  }

  test("rejects file without extension") {
    assertThrows[IllegalArgumentException](PngImporter(copy("")).importImage())
  }

  test("non-existent file throws IOException") {
    val path = Paths.get("does-not-exist", "missing.png")
    assertThrows[IOException](PngImporter(path).importImage())
  }

  test("corrupted file with .png extension is rejected") {
    val path = Files.createTempFile("corrupted", ".png")
    path.toFile.deleteOnExit()
    Files.writeString(path, "this is not an image")
    assertThrows[IllegalArgumentException](PngImporter(path).importImage())
  }
}
