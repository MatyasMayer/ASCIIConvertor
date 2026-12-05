package frontend

import frontend.argument.argumentHandler.{
  ExporterArgumentHandler,
  FilterArgumentHandler,
  ImporterArgumentHandler,
  TransformationTableArgumentHandler
}
import frontend.argument.{ArgumentParser, ArgumentValidator}

import java.io.IOException

/** Runs the application: validates arguments, parses them, builds the pipeline
  * and runs it.
  */
class AppController(args: Seq[String]) {
  private val parser: ArgumentParser = ArgumentParser(
    List(
      ImporterArgumentHandler(),
      TransformationTableArgumentHandler(),
      FilterArgumentHandler(),
      ExporterArgumentHandler()
    )
  )

  def run(): Unit =
    try {
      ArgumentValidator.validate(args)

      val builder: AppPipelineBuilder = AppPipelineBuilder()
      parser.parse(args, builder)

      builder.build().run()
    } catch {
      case e: IllegalArgumentException =>
        System.err.println("Error: " + e.getMessage)
      case e: IOException =>
        System.err.println("File error: " + e.getMessage)
    }
}
