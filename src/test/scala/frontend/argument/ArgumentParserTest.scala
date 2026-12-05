package frontend.argument

import frontend.AppPipelineBuilder
import frontend.argument.argumentHandler.ArgumentHandler
import org.scalatest.funsuite.AnyFunSuite

class ArgumentParserTest extends AnyFunSuite {

  private class RecordingHandler(argsCount: Map[String, Int])
      extends ArgumentHandler {
    var handled: List[(String, Seq[String])] = List()

    override def command: Set[String] = argsCount.keySet

    override def commandArgsCount(command: String): Int = argsCount(command)

    override def handle(
      command: String,
      commandArgs: Seq[String],
      builder: AppPipelineBuilder
    ): Unit =
      handled = handled.appended((command, commandArgs))
  }

  test("empty arguments do nothing") {
    val handler = RecordingHandler(Map(("--a", 0)))
    ArgumentParser(List(handler)).parse(Seq(), AppPipelineBuilder())
    assert(handler.handled.isEmpty)
  }

  test("command without value") {
    val handler = RecordingHandler(Map(("--a", 0)))
    ArgumentParser(List(handler)).parse(Seq("--a"), AppPipelineBuilder())
    assert(handler.handled == List(("--a", Seq())))
  }

  test("command with value") {
    val handler = RecordingHandler(Map(("--b", 1)))
    ArgumentParser(List(handler)).parse(Seq("--b", "5"), AppPipelineBuilder())
    assert(handler.handled == List(("--b", Seq("5"))))
  }

  test("commands are handled in the given order") {
    val handler = RecordingHandler(Map(("--a", 0), ("--b", 1)))
    ArgumentParser(List(handler))
      .parse(Seq("--b", "1", "--a", "--b", "2"), AppPipelineBuilder())
    assert(
      handler.handled == List(
        ("--b", Seq("1")),
        ("--a", Seq()),
        ("--b", Seq("2"))
      )
    )
  }

  test("each command goes to the handler that knows it") {
    val first = RecordingHandler(Map(("--a", 0)))
    val second = RecordingHandler(Map(("--b", 1)))
    ArgumentParser(List(first, second))
      .parse(Seq("--b", "x", "--a"), AppPipelineBuilder())
    assert(first.handled == List(("--a", Seq())))
    assert(second.handled == List(("--b", Seq("x"))))
  }

  test("value that looks like a command is taken as value") {
    val handler = RecordingHandler(Map(("--a", 0), ("--b", 1)))
    ArgumentParser(List(handler)).parse(Seq("--b", "--a"), AppPipelineBuilder())
    assert(handler.handled == List(("--b", Seq("--a"))))
  }

  test("unknown command is rejected") {
    val handler = RecordingHandler(Map(("--a", 0)))
    assertThrows[IllegalArgumentException](
      ArgumentParser(List(handler))
        .parse(Seq("--unknown"), AppPipelineBuilder())
    )
  }

  test("value without command is rejected") {
    val handler = RecordingHandler(Map(("--a", 0)))
    assertThrows[IllegalArgumentException](
      ArgumentParser(List(handler))
        .parse(Seq("--a", "value"), AppPipelineBuilder())
    )
  }

  test("missing value at the end is rejected") {
    val handler = RecordingHandler(Map(("--b", 1)))
    assertThrows[IllegalArgumentException](
      ArgumentParser(List(handler)).parse(Seq("--b"), AppPipelineBuilder())
    )
  }
}
