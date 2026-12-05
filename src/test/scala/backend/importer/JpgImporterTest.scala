package backend.importer

import backend.image.Image
import backend.pixel.RGBPixel
import org.scalatest.funsuite.AnyFunSuite

import java.io.IOException
import java.nio.file.{Files, Path, Paths, StandardCopyOption}

class JpgImporterTest extends AnyFunSuite {
  // Same picture as colorTest.png, but JPEG compression shifted the colors(A LOT).
  private val jpg: Path =
    Paths.get(getClass.getResource("/importer/colorTest.jpg").toURI)
  private val png: Path =
    Paths.get(getClass.getResource("/importer/colorTest.png").toURI)

  private def copy(format: String): Path = {
    val path = Files.createTempFile("test", format)
    path.toFile.deleteOnExit()
    Files.copy(jpg, path, StandardCopyOption.REPLACE_EXISTING)
    path
  }

  private def get(): Image[RGBPixel] = JpgImporter(jpg).importImage()

  test("loads dimensions 3x3") {
    val image = get()
    assert(image.width == 3)
    assert(image.height == 3)
  }

  test("top left is somewhat green") {
    assert(get().getPixel(0, 0) == RGBPixel(109, 178, 111))
  }

  test("top right is somewhat red") {
    assert(get().getPixel(2, 0) == RGBPixel(169, 36, 41))
  }

  test("bottom right is somewhat blue") {
    assert(get().getPixel(2, 2) == RGBPixel(6, 0, 255))
  }

  test("center compressed grey is r:60,g:129,b:62") {
    assert(get().getPixel(1, 1) == RGBPixel(60, 129, 62))
  }

  test("bottom left is almost white") {
    assert(get().getPixel(0, 2) == RGBPixel(251, 255, 255))
  }

  test("accepts .jpeg extension") {
    assert(JpgImporter(copy(".jpeg")).importImage().width == 3)
  }

  test("accepts uppercase .JPG extension") {
    assert(JpgImporter(copy(".JPG")).importImage().width == 3)
  }

  test(".png extension is rejected") {
    assertThrows[IllegalArgumentException](JpgImporter(png).importImage())
  }

  test("non-existent file throws IOException") {
    val path = Paths.get("does-not-exist", "missing.jpg")
    assertThrows[IOException](JpgImporter(path).importImage())
  }

  test("corrupted file with .jpg extension is rejected") {
    val path = Files.createTempFile("not-an-image", ".jpg")
    path.toFile.deleteOnExit()
    Files.writeString(path, "HI!")
    assertThrows[IllegalArgumentException](JpgImporter(path).importImage())
  }
}
