package backend.importer

import backend.image.Image
import backend.pixel.RGBPixel

import java.awt.Color
import java.awt.image.BufferedImage
import java.nio.file.Path
import javax.imageio.ImageIO

/** Loads an image from a file on disk. Subclasses specify which file extensions
  * they accept.
  */
abstract class FileImporter(path: Path) extends Importer {
  protected def supportedFormats: Set[String]

  /** Reads the file at path and converts it to an RGB image.
    * @throws IllegalArgumentException
    *   if the file extension is not in supportedFormats or if the file cannot
    *   be read.
    */
  override def importImage(): Image[RGBPixel] = {
    val fileFormat: String = path.getFileName.toString
      .substring(path.getFileName.toString.lastIndexOf('.') + 1)
      .toLowerCase

    if !supportedFormats.contains(fileFormat) then
      throw new IllegalArgumentException("Unsupported file format.")

    val bufferedImage: BufferedImage = Option(ImageIO.read(path.toFile))
      .getOrElse(throw new IllegalArgumentException("File cannot be read."))

    // tabulate builds rows first meaning lambda get (roww, column)  getRGB expects (column, row)
    val imageVector: Vector[Vector[RGBPixel]] =
      Vector.tabulate(bufferedImage.getHeight, bufferedImage.getWidth()) {
        (y, x) =>
          val color = new Color(bufferedImage.getRGB(x, y))
          RGBPixel(color.getRed, color.getGreen, color.getBlue)
      }

    Image(imageVector)
  }
}
