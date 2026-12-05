package backend.importer

import java.nio.file.Path

/** Loads .png files. */
class PngImporter(path: Path) extends FileImporter(path) {
  override protected def supportedFormats: Set[String] = Set("png")
}
