package backend.exporter

import backend.image.Image
import backend.pixel.AsciiPixel
import org.scalatest.funsuite.AnyFunSuite

import java.io.IOException
import java.nio.file.{Files, Path, Paths}

class FileExporterTest extends AnyFunSuite {
  // 3 columns x 2 rows
  private val image: Image[AsciiPixel] = Image(
    Vector(
      Vector(AsciiPixel('a'), AsciiPixel('b'), AsciiPixel('c')),
      Vector(AsciiPixel('d'), AsciiPixel('e'), AsciiPixel('f'))
    )
  )

  private def tempFile(): Path = {
    val path = Files.createTempFile("exporter-test", ".txt")
    path.toFile.deleteOnExit()
    path
  }

  test("outputs image row by row") {
    val path = tempFile()
    FileExporter(path).exportImage(image)
    assert(Files.readString(path) == "abc\ndef\n")
  }

  test("creates file") {
    val path = tempFile()
    Files.delete(path)
    FileExporter(path).exportImage(image)
    assert(Files.readString(path) == "abc\ndef\n")
  }

  test("overwrites file") {
    val path = tempFile()
    Files.writeString(path, "old content that is longer\n")
    FileExporter(path).exportImage(image)
    assert(Files.readString(path) == "abc\ndef\n")
  }

  test("file is closed after export") {
    val exporter = FileExporter(tempFile())
    exporter.exportImage(image)
    assertThrows[IOException](exporter.exportImage(image))
  }

  test("non-existent directory throws exception") {
    val path = Paths.get("does-not-exist", "out.txt")
    assertThrows[IOException](FileExporter(path))
  }
}
