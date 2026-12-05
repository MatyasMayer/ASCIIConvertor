package frontend.argument

/** Checks rules for the whole argument list before parsing */
object ArgumentValidator {
  def validate(args: Seq[String]): Unit = {
    val imageCount = args.count(arg => arg.startsWith("--image"))

    if imageCount == 0 then
      throw new IllegalArgumentException(
        "No image given. Use --image \"path\" or --image-random"
      )
    if imageCount > 1 then
      throw new IllegalArgumentException(
        "Only one --image argument can be used"
      )

    val tableCount: Int =
      args.count(arg => arg == "--table" || arg == "--custom-table")

    if tableCount > 1 then
      throw new IllegalArgumentException(
        "Only one --table or --custom-table can be used"
      )

    val outputCount: Int = args.count(arg => arg.startsWith("--output"))

    if outputCount == 0 then
      throw new IllegalArgumentException(
        "No output given. Use --output-console or --output-file \"path\""
      )
  }
}
