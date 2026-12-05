package backend.converter

import backend.image.Image
import backend.pixel.Pixel

/** Converts an image from pixel type T to S. */
trait Converter[T <: Pixel, S <: Pixel] {
  protected def convertPixel(pixel: T): S
  def convertImage(image: Image[T]): Image[S] = image.map(convertPixel)
}
