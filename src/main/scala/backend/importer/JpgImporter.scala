package backend.importer

import java.nio.file.Path

/** Loads .jpg and .jpeg files. */
class JpgImporter(path: Path) extends FileImporter(path) {
  override protected def supportedFormats: Set[String] = Set("jpg", "jpeg")
}
