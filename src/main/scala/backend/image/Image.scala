package backend.image

import backend.pixel.Pixel

/** Immutable 2D image made of pixels. x is the column, y is the row */
class Image[T <: Pixel] private (pixels: Vector[Vector[T]]) {
  val width: Int = pixels.head.size
  val height: Int = pixels.size

  def getPixel(x: Int, y: Int): T = {
    if x < 0 || x >= width then
      throw new IllegalArgumentException("Addressed non existant pixel.")
    else if y < 0 || y >= height then
      throw new IllegalArgumentException("Addressed non existant pixel.")
    pixels(y)(x)
  }

  def map[S <: Pixel](f: T => S): Image[S] =
    new Image(pixels.map(_.map(f)))
}

object Image {
  def apply[T <: Pixel](pixels: Vector[Vector[T]]): Image[T] =
    if !(pixels.nonEmpty && pixels.forall(_.nonEmpty)) then
      throw new IllegalArgumentException("Empty image cannot exist")
    else if !pixels.forall(_.size == pixels.head.size) then
      throw new IllegalArgumentException("Image must have all rows same size")
    else new Image(pixels)
}
