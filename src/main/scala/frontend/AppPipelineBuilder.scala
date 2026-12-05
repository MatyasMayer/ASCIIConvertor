package frontend

import backend.AppPipeline
import backend.exporter.Exporter
import backend.filter.Filter
import backend.importer.Importer
import backend.transformationTable.{
  BourkeTransformationTable,
  TransformationTable
}

/** Collects parts of the pipeline from argument handlers and builds
  * AppPipeline.
  */
class AppPipelineBuilder {
  private var importer: Option[Importer] = None
  private var transformationTable: Option[TransformationTable] = None
  private var filters: List[Filter] = List()
  private var exporters: List[Exporter] = List()

  def setImporter(importer: Importer): Unit = this.importer = Some(importer)

  def setTransformationTable(transformationTable: TransformationTable): Unit =
    this.transformationTable = Some(transformationTable)

  def addFilter(filter: Filter): Unit = filters = filters.appended(filter)

  def addExporter(exporter: Exporter): Unit = exporters =
    exporters.appended(exporter)

  def build(): AppPipeline = {
    val finalImporter: Importer = importer
      .getOrElse(
        throw new IllegalArgumentException(
          "No image given. Use --image \"path\" or --image-random"
        )
      )
    val finalTable: TransformationTable = transformationTable
      .getOrElse(BourkeTransformationTable())

    AppPipeline(finalImporter, filters, finalTable, exporters)
  }
}
