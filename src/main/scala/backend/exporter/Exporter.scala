package backend.exporter

import backend.image.Image
import backend.pixel.AsciiPixel

import javax.imageio.stream.ImageOutputStream

/** Destination of an ASCII image. Only exports, does not convert. */
trait Exporter {
  def exportImage(image: Image[AsciiPixel]): Unit
}
