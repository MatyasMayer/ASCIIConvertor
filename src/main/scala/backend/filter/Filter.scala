package backend.filter

import backend.image.Image
import backend.pixel.GreyScalePixel

/** Modifies an greyscale image and returns a new one with filter applied. */
trait Filter {
  def filter(image: Image[GreyScalePixel]): Image[GreyScalePixel]
}
