package frontend

import org.scalatest.funsuite.AnyFunSuite

import java.io.{ByteArrayOutputStream, PrintStream}
import java.nio.file.{Files, Path, Paths}

class AppControllerTest extends AnyFunSuite {

  private val png: String =
    Paths.get(getClass.getResource("/importer/colorTest.png").toURI).toString

  private def tempFile(): Path = {
    val path = Files.createTempFile("controller-test", ".txt")
    path.toFile.deleteOnExit()
    path
  }

  private def runAndCaptureErrors(args: Seq[String]): String = {
    val errors = new ByteArrayOutputStream()
    val originalErr = System.err
    System.setErr(new PrintStream(errors))
    try AppController(args).run()
    finally System.setErr(originalErr)
    errors.toString
  }

  test("converts png to ascii file") {
    val output = tempFile()
    AppController(
      Seq(
        "--image",
        png,
        "--custom-table",
        ".#",
        "--output-file",
        output.toString
      )
    ).run()
    assert(Files.readString(output) == "##.\n#.#\n##.\n")
  }

  test("applies filters from arguments") {
    val output = tempFile()
    AppController(
      Seq(
        "--image",
        png,
        "--invert",
        "--custom-table",
        ".#",
        "--output-file",
        output.toString
      )
    ).run()
    assert(Files.readString(output) == "..#\n.#.\n..#\n")
  }

  test("arguments can be in any order") {
    val output = tempFile()
    AppController(
      Seq(
        "--output-file",
        output.toString,
        "--custom-table",
        ".#",
        "--image",
        png
      )
    ).run()
    assert(Files.readString(output) == "##.\n#.#\n##.\n")
  }

  test("scale changes size of the output") {
    val output = tempFile()
    AppController(
      Seq(
        "--image",
        png,
        "--scale",
        "4",
        "--custom-table",
        ".#",
        "--output-file",
        output.toString
      )
    ).run()
    val lines = Files.readString(output).split("\n")
    assert(lines.length == 6)
    assert(lines(0) == "####..")
  }

  test("missing output prints error message") {
    val errors = runAndCaptureErrors(Seq("--image", png))
    assert(errors.contains("No output given"))
  }

  test("unknown argument prints error message") {
    val errors = runAndCaptureErrors(
      Seq("--image", png, "--rotate", "90", "--output-console")
    )
    assert(errors.contains("Unknown argument --rotate"))
  }

  test("non-existent image prints file error") {
    val errors = runAndCaptureErrors(
      Seq("--image", "does-not-exist.png", "--output-console")
    )
    assert(errors.contains("File error"))
  }

  test("nothing is written when arguments are invalid") {
    val output = tempFile()
    Files.delete(output)
    runAndCaptureErrors(
      Seq("--image", png, "--scale", "abc", "--output-file", output.toString)
    )
    assert(!Files.exists(output))
  }
}
