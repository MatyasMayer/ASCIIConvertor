package backend.converter

import backend.pixel.{AsciiPixel, GreyScalePixel}
import backend.transformationTable.TransformationTable

/** Converts GreyScale to ASCII. */
class AsciiConverter(transformationTable: TransformationTable)
    extends Converter[GreyScalePixel, AsciiPixel] {
  override def convertPixel(greyScalePixel: GreyScalePixel): AsciiPixel =
    transformationTable.transform(greyScalePixel)
}
