package backend.converter

import backend.pixel.{GreyScalePixel, RGBPixel}

/** Converts RGB to GreyScale. */
class GreyScaleConverter extends Converter[RGBPixel, GreyScalePixel] {
  override def convertPixel(rgbPixel: RGBPixel): GreyScalePixel =
    GreyScalePixel(
      math
        .round((0.3 * rgbPixel.r) + (0.59 * rgbPixel.g) + (0.11 * rgbPixel.b))
        .toInt
    )
}
