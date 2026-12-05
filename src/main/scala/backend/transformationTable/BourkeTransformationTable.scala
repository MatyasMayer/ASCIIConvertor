package backend.transformationTable

import backend.pixel.{AsciiPixel, GreyScalePixel}

/** Paul Bourke´s linear table */
class BourkeTransformationTable extends TransformationTable {
  private val table: LinearTransformationTable = LinearTransformationTable(
    """ .'`^",:;Il!i<>~+_-?][}{1)(|\/tfjrxnuvczXYUJCLQ0OZmwqpdbkhao*#MW&8%B@$"""
  )

  override def transform(greyScalePixel: GreyScalePixel): AsciiPixel =
    table.transform(greyScalePixel)
}
