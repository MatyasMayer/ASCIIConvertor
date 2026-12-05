package backend.filter

import backend.image.Image
import backend.pixel.GreyScalePixel

/** Adds `argument` to every pixel. Result is clamped to 0-255. */
class BrightnessFilter(argument: Int) extends Filter {
  override def filter(image: Image[GreyScalePixel]): Image[GreyScalePixel] =
    image.map(pixel =>
      val value = (pixel.grey + argument) match {
        case v if v < 0   => 0
        case v if v > 255 => 255
        case v            => v
      }
      GreyScalePixel(value)
    )
}
