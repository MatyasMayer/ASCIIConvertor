package backend.filter

import backend.image.Image
import backend.pixel.GreyScalePixel

/** Inverts every pixel: 255 - grey. */
class InvertFilter extends Filter {
  override def filter(image: Image[GreyScalePixel]): Image[GreyScalePixel] =
    image.map(pixel => GreyScalePixel(255 - pixel.grey))
}
