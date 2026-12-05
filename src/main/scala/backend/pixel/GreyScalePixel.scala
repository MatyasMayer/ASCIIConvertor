package backend.pixel

/** Pixel with grey channel 0-255 range. */
case class GreyScalePixel private (grey: Int) extends Pixel {}

object GreyScalePixel {
  def apply(grey: Int): GreyScalePixel =
    if grey >= 0 && grey <= 255 then new GreyScalePixel(grey)
    else
      throw new IllegalArgumentException(
        "Value of GreyScalePixel has to be between 0 to 255"
      )
}
