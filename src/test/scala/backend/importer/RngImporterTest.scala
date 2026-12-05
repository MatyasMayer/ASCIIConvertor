package backend.importer

import backend.image.Image
import backend.pixel.RGBPixel
import org.scalatest.funsuite.AnyFunSuite

class RngImporterTest extends AnyFunSuite {
  private def pixelsOf(image: Image[RGBPixel]): Vector[Vector[RGBPixel]] =
    Vector.tabulate(image.height, image.width)((y, x) => image.getPixel(x, y))

  test("same seed generates the same image") {
    val first = RngImporter(42L).importImage()
    val second = RngImporter(42L).importImage()
    assert(first.width == second.width)
    assert(first.height == second.height)
    assert(pixelsOf(first) == pixelsOf(second))
  }

  test("different seeds generate different images") {
    val first = RngImporter(1L).importImage()
    val second = RngImporter(2L).importImage()
    assert(pixelsOf(first) != pixelsOf(second))
  }

  test("dimensions are between 1 and 400") {
    (0L until 50L).foreach { seed =>
      val image = RngImporter(seed).importImage()
      assert(
        image.width >= 1 && image.width <= 400,
        s"width ${image.width} for seed $seed"
      )
      assert(
        image.height >= 1 && image.height <= 400,
        s"height ${image.height} for seed $seed"
      )
    }
  }
}
