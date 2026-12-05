package backend.transformationTable

import backend.pixel.{AsciiPixel, GreyScalePixel}

/** Maps a greyscale value to an ASCII char. */
trait TransformationTable {
  def transform(greyScalePixel: GreyScalePixel): AsciiPixel
}
