package frontend.argument

import frontend.AppPipelineBuilder
import frontend.argument.argumentHandler.ArgumentHandler

/** Parses all arguments and sends them along to correct ArgumentHandlers */
class ArgumentParser(handlers: Seq[ArgumentHandler]) {
  private val handlerRegistry: Map[String, ArgumentHandler] =
    handlers.foldLeft(Map[String, ArgumentHandler]())((registry, handler) =>
      registry ++ handler.command.map(command => (command, handler))
    )

  def parse(args: Seq[String], builder: AppPipelineBuilder): Unit =
    if args.nonEmpty then {
      val command: String = args.head
      val handler: ArgumentHandler = handlerRegistry
        .getOrElse(
          command,
          throw new IllegalArgumentException("Unknown argument " + command)
        )

      val count: Int = handler.commandArgsCount(command)
      val commandArgs: Seq[String] = args.slice(1, 1 + count)

      if commandArgs.size != count then
        throw new IllegalArgumentException("Missing value for " + command)

      handler.handle(command, commandArgs, builder)

      parse(args.drop(1 + count), builder)
    }
}
