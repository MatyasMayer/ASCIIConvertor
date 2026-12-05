package backend.exporter

import java.io.{BufferedOutputStream, FileOutputStream}
import java.nio.file.Path

/** Saves the image to a file. The file is opened when the exporter is created
  * and closed after export.
  * @throws java.io.IOException
  *   if the file cannot be created (e.g. directory does not exist)
  */
class FileExporter(path: Path)
    extends StreamExporter(
      new BufferedOutputStream(new FileOutputStream(path.toFile))
    ) {
  override def streamCleanUp(): Unit = {
    stream.flush()
    stream.close()
  }
}
