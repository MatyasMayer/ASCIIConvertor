package backend.exporter

import backend.image.Image
import backend.pixel.AsciiPixel

import java.io.OutputStream

/** Writes the image row by row into a stream, each row ends with a newline.
  * Subclasses decide what happens with the stream after export.
  */
abstract class StreamExporter(protected val stream: OutputStream)
    extends Exporter {

  protected def streamCleanUp(): Unit

  override def exportImage(image: Image[AsciiPixel]): Unit =
    try
      for i <- 0 until image.height do {
        for j <- 0 until image.width do stream.write(image.getPixel(j, i).char)
        stream.write('\n')
      }
    finally
      streamCleanUp()

}
