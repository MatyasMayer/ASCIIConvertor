package backend

import backend.converter.{AsciiConverter, GreyScaleConverter}
import backend.exporter.Exporter
import backend.filter.Filter
import backend.image.Image
import backend.importer.Importer
import backend.pixel.{AsciiPixel, GreyScalePixel}
import backend.transformationTable.TransformationTable

/** Runs the entire conversion: import -> greyscale -> filters (in given order)
  * -> ASCII -> every exporter
  */
class AppPipeline(
  importer: Importer,
  filters: List[Filter],
  transformationTable: TransformationTable,
  exporters: List[Exporter]
) {
  private val greyScaleConverter = GreyScaleConverter()
  private val asciiConverter = AsciiConverter(transformationTable)

  def run(): Unit = {
    val image = importer.importImage()

    val greyScaleImage = greyScaleConverter.convertImage(image)

    val filteredGreyScaleImage = applyFilters(greyScaleImage)

    val asciiImage = asciiConverter.convertImage(filteredGreyScaleImage)

    exportImage(asciiImage)
  }

  private def applyFilters(
    image: Image[GreyScalePixel]
  ): Image[GreyScalePixel] =
    filters.foldLeft(image)((currentImage, filter) =>
      filter.filter(currentImage)
    )

  private def exportImage(image: Image[AsciiPixel]): Unit =
    exporters.foreach(current => current.exportImage(image))
}
