package backend.exporter

import java.io.OutputStream

/** Prints the image to the console. The stream is only flushed, never closed
  * (System.out must stay open).
  */
class ConsoleExporter(stream: OutputStream = System.out)
    extends StreamExporter(stream) {
  override def streamCleanUp(): Unit =
    stream.flush()
}
