package backend.transformationTable

import backend.pixel.{AsciiPixel, GreyScalePixel}

/** Divides the greyscale range equally between the characters of table. */
class LinearTransformationTable private (table: String)
    extends TransformationTable {
  protected def index(table: String, greyScalePixel: GreyScalePixel): Int =
    (greyScalePixel.grey * table.length) / 256

  override def transform(greyScalePixel: GreyScalePixel): AsciiPixel =
    AsciiPixel(table(index(table, greyScalePixel)))
}

object LinearTransformationTable {
  def apply(table: String): LinearTransformationTable =
    if table.isEmpty then
      throw new IllegalArgumentException(
        "Empty transformation table is not permitted."
      )
    else new LinearTransformationTable(table)
}
