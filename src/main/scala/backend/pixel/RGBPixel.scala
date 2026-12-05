package backend.pixel

/** Pixel with red, green and blue channels 0-255 range. */
case class RGBPixel private (r: Int, g: Int, b: Int) extends Pixel {}

object RGBPixel {
  def apply(r: Int, g: Int, b: Int): RGBPixel =
    if r < 0 || r > 255 || b < 0 || b > 255 || g < 0 || g > 255 then
      throw new IllegalArgumentException(
        "Values of RGBPixel must be between 0 and 255"
      )
    else new RGBPixel(r, g, b)

}
