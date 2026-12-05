package backend.transformationTable

import backend.pixel.{AsciiPixel, GreyScalePixel}

/** Maps greyscale to characters nonlinearly. */
class NonLinearTransformationTable extends TransformationTable {
  val table: List[(Int, Char)] = List(
    (60, ' '),
    (140, '.'),
    (170, '-'),
    (190, '='),
    (205, '+'),
    (220, '*'),
    (235, '#'),
    (245, '%'),
    (255, '@')
  )

  override def transform(greyScalePixel: GreyScalePixel): AsciiPixel = {
    val grey: Int = greyScalePixel.grey

    val result: Char = table
      .find((threshold, _) => grey <= threshold)
      .map((_, result) => result)
      .getOrElse(
        throw new IllegalArgumentException(
          "Value " + grey + " is not in non linear transformation table."
        )
      )
    AsciiPixel(result)
  }
}
