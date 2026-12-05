package backend.importer

import backend.image.Image
import backend.pixel.RGBPixel

import scala.util.Random

/** Generates a random image with random size (1-400). Same seed gives the same
  * image.
  */
class RngImporter(seed: Long) extends Importer {
  private val rand: Random = new Random(seed)
  private val maxSize: Int = 400
  override def importImage(): Image[RGBPixel] = {
    val width: Int = rand.nextInt(maxSize) + 1
    val height: Int = rand.nextInt(maxSize) + 1

    val pixels: Vector[Vector[RGBPixel]] =
      Vector.tabulate(height, width)((_, _) =>
        RGBPixel(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256))
      )
    Image(pixels)
  }
}
