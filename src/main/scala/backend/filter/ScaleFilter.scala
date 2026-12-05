package backend.filter

import backend.image.Image
import backend.pixel.GreyScalePixel

/** Scales the image area by 0.25, 1 or 4 */
class ScaleFilter private (scale: Double) extends Filter {
  override def filter(image: Image[GreyScalePixel]): Image[GreyScalePixel] =
    scale match {
      case 0.25 => shrink(image)
      case 4    => enlarge(image)
      case _    => image
    }

  private def shrink(image: Image[GreyScalePixel]) = {
    val newPixels = Vector.tabulate(
      math.max(1, image.height / 2),
      math.max(1, image.width / 2)
    )((y, x) => image.getPixel(x * 2, y * 2))
    Image(newPixels)
  }

  private def enlarge(image: Image[GreyScalePixel]) = {
    val newPixels = Vector.tabulate(image.height * 2, image.width * 2)((y, x) =>
      image.getPixel(x / 2, y / 2)
    )
    Image(newPixels)
  }
}

object ScaleFilter {

  /** @throws IllegalArgumentException if scale is not 0.25, 1 or 4 */
  def apply(scale: Double): ScaleFilter = {
    if scale != 0.25 && scale != 1 && scale != 4 then
      throw new IllegalArgumentException("Scale argument must be 0.25, 1 or 4")

    new ScaleFilter(scale)
  }
}
