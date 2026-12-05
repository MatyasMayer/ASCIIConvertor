package backend.importer

import backend.image.Image
import backend.pixel.RGBPixel

/** Source of an RGB image. Does not have to be a file (e.g. random generator).
  */
trait Importer {
  def importImage(): Image[RGBPixel]
}
