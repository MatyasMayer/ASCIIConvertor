package frontend.argument.argumentHandler

import backend.pixel.{AsciiPixel, GreyScalePixel}
import backend.transformationTable.TransformationTable
import frontend.AppPipelineBuilder
import org.scalatest.funsuite.AnyFunSuite

class TransformationTableArgumentHandlerTest extends AnyFunSuite {

  private class TableBuilder extends AppPipelineBuilder {
    var table: Option[TransformationTable] = None
    override def setTransformationTable(
      transformationTable: TransformationTable
    ): Unit = table = Some(transformationTable)
  }

  private val handler = TransformationTableArgumentHandler()

  private def handle(
    command: String,
    commandArgs: Seq[String]
  ): TransformationTable = {
    val builder = TableBuilder()
    handler.handle(command, commandArgs, builder)
    builder.table.getOrElse(fail("no table was set"))
  }

  test("knows --table and --custom-table") {
    assert(handler.command == Set("--table", "--custom-table"))
  }

  test("--table and --custom-table take one value") {
    assert(handler.commandArgsCount("--table") == 1)
    assert(handler.commandArgsCount("--custom-table") == 1)
  }

  test("--table bourke uses Paul Bourke table") {
    val table = handle("--table", Seq("bourke"))
    assert(table.transform(GreyScalePixel(0)) == AsciiPixel(' '))
    assert(table.transform(GreyScalePixel(255)) == AsciiPixel('$'))
  }

  test("--table nonlinear uses non-linear table") {
    val table = handle("--table", Seq("nonlinear"))
    assert(table.transform(GreyScalePixel(0)) == AsciiPixel(' '))
    assert(table.transform(GreyScalePixel(255)) == AsciiPixel('@'))
  }

  test("--table with unknown name is rejected") {
    assertThrows[IllegalArgumentException](handle("--table", Seq("unknown")))
  }

  test("--custom-table uses given characters") {
    val table = handle("--custom-table", Seq(".#"))
    assert(table.transform(GreyScalePixel(0)) == AsciiPixel('.'))
    assert(table.transform(GreyScalePixel(255)) == AsciiPixel('#'))
  }

  test("--custom-table with empty characters is rejected") {
    assertThrows[IllegalArgumentException](handle("--custom-table", Seq("")))
  }
}
