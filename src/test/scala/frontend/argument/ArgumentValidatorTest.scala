package frontend.argument

import org.scalatest.funsuite.AnyFunSuite

class ArgumentValidatorTest extends AnyFunSuite {
  test("image and console output is valid") {
    ArgumentValidator.validate(Seq("--image", "a.png", "--output-console"))
  }

  test("random image and file output is valid") {
    ArgumentValidator.validate(
      Seq("--image-random", "--output-file", "out.txt")
    )
  }

  test("filters, table and two outputs are valid") {
    ArgumentValidator.validate(
      Seq(
        "--image",
        "a.png",
        "--invert",
        "--scale",
        "4",
        "--table",
        "bourke",
        "--output-console",
        "--output-file",
        "out.txt"
      )
    )
  }

  test("empty arguments are rejected") {
    assertThrows[IllegalArgumentException](ArgumentValidator.validate(Seq()))
  }

  test("missing image is rejected") {
    assertThrows[IllegalArgumentException](
      ArgumentValidator.validate(Seq("--invert", "--output-console"))
    )
  }

  test("two --image are rejected") {
    assertThrows[IllegalArgumentException](
      ArgumentValidator.validate(
        Seq("--image", "a.png", "--image", "b.png", "--output-console")
      )
    )
  }

  test("--image and --image-random together are rejected") {
    assertThrows[IllegalArgumentException](
      ArgumentValidator.validate(
        Seq("--image", "a.png", "--image-random", "--output-console")
      )
    )
  }

  test("two --table are rejected") {
    assertThrows[IllegalArgumentException](
      ArgumentValidator.validate(
        Seq(
          "--image",
          "a.png",
          "--table",
          "bourke",
          "--table",
          "nonlinear",
          "--output-console"
        )
      )
    )
  }

  test("--table and --custom-table together are rejected") {
    assertThrows[IllegalArgumentException](
      ArgumentValidator.validate(
        Seq(
          "--image",
          "a.png",
          "--table",
          "bourke",
          "--custom-table",
          ".#",
          "--output-console"
        )
      )
    )
  }

  test("missing output is rejected") {
    assertThrows[IllegalArgumentException](
      ArgumentValidator.validate(Seq("--image", "a.png", "--invert"))
    )
  }
}
