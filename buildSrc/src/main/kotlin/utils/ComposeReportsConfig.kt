package utils

import com.android.build.gradle.BaseExtension
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVRecord
import org.gradle.api.Project
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.com.google.gson.Gson
import org.jetbrains.kotlin.com.google.gson.stream.JsonReader
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.jsoup.Jsoup
import org.jsoup.nodes.DataNode
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import utils.TableCellClass.MODULE
import utils.TableCellClass.REPORTS
import utils.TableCellClass.UNSKIPPABLE
import utils.TableStyles.HEADER
import utils.TableStyles.ITEM
import utils.TableStyles.ITEM_GREEN
import utils.TableStyles.ITEM_RED
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.util.Locale

fun Project.enableComposeCompilerReport() {
    tasks.withType<KotlinCompile>().configureEach {
        kotlinOptions {
            if (findProperty("composeCompilerReports") == "true") {
                freeCompilerArgs += listOf(
                    "-P",
                    "plugin:androidx.compose.compiler.plugins.kotlin:reportsDestination=" +
                            buildDir.absolutePath + "/compose_compiler"
                )
            }
            if (findProperty("composeCompilerReports") == "true") {
                freeCompilerArgs += listOf(
                    "-P",
                    "plugin:androidx.compose.compiler.plugins.kotlin:metricsDestination=" +
                            buildDir.absolutePath + "/compose_compiler"
                )
            }
        }
    }
    registerComposeReportsTasks()
}

private fun Project.registerComposeReportsTasks() {
    afterEvaluate {
        var productFlavors = android.productFlavors.map { flavor -> flavor.name }

        if (productFlavors.isEmpty()) {
            productFlavors = productFlavors + ""
        }

        productFlavors.map { flavor ->
            if (flavor.isEmpty()) {
                "Release"
            } else {
                "${flavor.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ENGLISH) else it.toString() }}Release"
            }
        }.forEach { sourceName ->
            tasks.register("make${sourceName}ComposeReport") {
                dependsOn("assemble${sourceName}")
                group = "Reporting"
                description = "Generate compose compiler reports on the $sourceName build."

                val compilerDir = "${project.buildDir.absolutePath}/compose_compiler"
                // todo create another product flavor then generate reports to see if files are changed
                doLast {
                    val reportOutput = createHtmlReportFiles(sourceName, compilerDir)
                    logger.quiet(reportOutput)
                }
            }
        }
    }
}

private fun Project.createComposeSummary(
    compilerDirPath: String,
): String {
    val jsonFile = file("$compilerDirPath/${name}_release-module.json")
    val report = jsonFile.extractCompilerReport().toPrintable()

    return buildString {
        appendLine("+-------------------------+-------+------------+\n")
        appendLine("|            Composables Summary               |\n")
        appendLine("+-------------------------+-------+------------+\n")
        appendLine("|                         | Count | % vs total |\n")
        appendLine("+-------------------------+-------+------------+\n")
        appendLine("| Skippable composables   | ${report.skippable} | ${report.skippableVsTotal} |\n")
        appendLine("| Unskippable composables | ${report.unskippable} | ${report.unskippableVsTotal} |\n")
        appendLine("| Restartable composables | ${report.restartable} | ${report.restartableVsTotal} |\n")
        appendLine("+-------------------------+-------+------------+\n")
        appendLine("| Total composables       | ${report.total} |\n")
        appendLine("+-------------------------+--------------------+\n")
        appendLine("+-------------------------+-------+------------+\n")
        appendLine("|        Composables Arguments Summary         |\n")
        appendLine("+-------------------------+-------+------------+\n")
        appendLine("|                         | Count | % vs total |\n")
        appendLine("+-------------------------+-------+------------+\n")
        appendLine("| Known stable args       | ${report.stable} | ${report.stableVsTotal} |\n")
        appendLine("| Known unstable args     | ${report.unstable} | ${report.unstableVsTotal} |\n")
        appendLine("| Unknown stable args     | ${report.unknownStable} | ${report.unknownStableVsTotal} |\n")
        appendLine("+-------------------------+-------+------------+\n")
        appendLine("| Total arguments         | ${report.totalArgs} |\n")
        appendLine("+-------------------------+--------------------+\n")
    }
}

private fun Project.createHtmlReportFiles(
    sourceName: String,
    compilerDirPath: String,
): String {
    val csvFile = file("$compilerDirPath/${name}_release-composables.csv")
    val srcComposeReportDir = "$rootDir/buildSrc/src/main/kotlin/utils/compose_report"
    val templateFile = file("$srcComposeReportDir/template.html")
    val copyIconPath = "$srcComposeReportDir/copy_icon.png"
    val composables = csvFile.extractComposableInfo()

    val rootReportsPath = "$rootDir/build/compose_compiler/${sourceName.lowercase(Locale.US)}"
    val projectReportsPath = "$rootReportsPath/$name"
    val moduleHtmlPath = "$projectReportsPath/reports.html"
    val indexHtmlPath = "$rootReportsPath/index.html"
    mkdir(rootReportsPath)
    mkdir(projectReportsPath)

    val moduleHtmlFile = createComposablesReportHtml(
        templateFile = templateFile,
        copyIconPath = copyIconPath,
        composables = composables,
        moduleHtmlPath = moduleHtmlPath,
    )

    val indexHtmlFile = updateModulesIndexHtml(
        indexHtmlPath = indexHtmlPath,
        templateFile = templateFile,
        sourceName = sourceName,
        moduleHtmlPath = moduleHtmlPath,
        unskippableCount = composables.count { !it.skippable },
    )

    return buildString {
        appendLine("-----------------------------------------------------------------------")
        appendLine("Check out your composables here! -> $moduleHtmlFile")
        appendLine("Check out your modules here! -> $indexHtmlFile")
        appendLine("-----------------------------------------------------------------------")
    }
}

private fun File.extractComposableInfo() =
    (CSVFormat.Builder
        .create(CSVFormat.DEFAULT)
        .setHeader("package", "name", "composable", "skippable", "restartable")
        .setSkipHeaderRecord(true)
        .build()
        .parse(FileReader(this)) as Iterable<CSVRecord>)
        .map { record ->
            Composable(
                packageName = record.get("package"),
                name = record.get("name"),
                skippable = record.get("skippable") == "1",
                restartable = record.get("restartable") == "1",
            )
        }
        .sortedBy { composable -> composable.name }

private fun createComposablesReportHtml(
    templateFile: File,
    copyIconPath: String,
    composables: List<Composable>,
    moduleHtmlPath: String,
): File {
    val document = Jsoup.parse(templateFile, UTF8_CHARSET)
    document.selectFirst("body")?.prependElement("script")?.apply {
        attr("type","text/javascript")
        appendChild(
            // javascript function that copies an element's text with a class package{index}
            DataNode("\n" +
                "function copyPackageName(index) { \n" +
                    "var package = 'package' + index; \n" +
                    "var collection = document.getElementsByClassName(package); \n" +
                    "navigator.clipboard.writeText(collection[0].innerText); \n" +
                "}\n"
            )
        )
    }
    document.onTableHead {
        tr {
            th {
                addClass(HEADER)
                appendText("composable")
            }
            th {
                addClass(HEADER)
                appendText("skippable")
            }
            th {
                addClass(HEADER)
                appendText("restartable")
            }
            th {
                addClass(HEADER)
                appendText("package")
            }
        }
    }
    document.onTableBody {
        composables.forEachIndexed { index, composable ->
            tr {
                td {
                    addClass(ITEM)
                    appendText(composable.name)
                }
                td {
                    addClass(if (composable.skippable) ITEM_GREEN else ITEM_RED)
                    appendText(if (composable.skippable) "Yes" else "No")
                }
                td {
                    addClass(if (composable.restartable) ITEM_GREEN else ITEM_RED)
                    appendText(if (composable.restartable) "Yes" else "No")
                }
                td {
                    addClass(ITEM)
                    addClass("package$index")
                    appendText(composable.packageName)
                    appendElement("img")
                        .attr("src", copyIconPath)
                        .attr("alt", "copy package")
                        .attr("onClick", "copyPackageName($index)")
                }
            }
        }
    }
    return File(moduleHtmlPath).apply {
        delete()
        createNewFile()
        val fileWriter = FileWriter(moduleHtmlPath)
        fileWriter.write(document.toString())
        fileWriter.close()
    }
}

private fun Project.updateModulesIndexHtml(
    indexHtmlPath: String,
    templateFile: File,
    sourceName: String,
    moduleHtmlPath: String,
    unskippableCount: Int,
): File {
    val document: Document
    var indexHtmlFile = File(indexHtmlPath)

    val moduleItemClass = "module-item"
    val moduleItemId = "module-$name"

    if (!indexHtmlFile.exists()) {
        indexHtmlFile.createNewFile()
        document = Jsoup.parse(templateFile, UTF8_CHARSET)
        document.onTableHead {
            tr {
                th {
                    addClass(HEADER)
                    appendText("module")
                }
                th {
                    addClass(HEADER)
                    appendText("composables report")
                }
                th {
                    addClass(HEADER)
                    appendText("unskippable composables")
                }
            }
        }
    } else {
        indexHtmlFile = file(indexHtmlPath)
        document = Jsoup.parse(indexHtmlFile, UTF8_CHARSET)
    }
    // replace the row for this project module if it exists in index.html table
    document.select("#$moduleItemId").orEmpty().firstOrNull()?.remove()
    document.onTableBody {
        tr {
            addClass(moduleItemClass)
            attr("id", moduleItemId)
            td {
                addClass(ITEM)
                addClass(MODULE)
                appendText(name)
            }
            td {
                val shortHtmlPath = moduleHtmlPath.substring(
                    moduleHtmlPath.indexOf(sourceName.lowercase(Locale.US))
                )
                addClass(ITEM)
                addClass(REPORTS)
                appendElement("a")
                    .attr("href", "$name/reports.html")
                    .attr("target", "_blank")
                    .appendText(shortHtmlPath)
            }
            td {
                addClass(ITEM)
                addClass(if (unskippableCount == 0) ITEM_GREEN else ITEM_RED)
                addClass(UNSKIPPABLE)
                appendText("$unskippableCount")
            }
        }
    }
    val fileWriter = FileWriter(indexHtmlPath)
    fileWriter.write(document.toString())
    fileWriter.close()
    return indexHtmlFile
}

private fun File.extractCompilerReport(): CompilerReport {
    val jsonReader = JsonReader(FileReader(this))
    return Gson().fromJson(jsonReader, CompilerReport::class.java)
}

private data class Composable(
    val packageName: String,
    val name: String,
    val skippable: Boolean,
    val restartable: Boolean,
)

private data class CompilerReport(
    val skippableComposables: Int,
    val restartableComposables: Int,
    val totalComposables: Int,
    val knownStableArguments: Int,
    val knownUnstableArguments: Int,
    val unknownStableArgs: Int,
    val totalArguments: Int,
) {
    fun unskippableComposables() = totalComposables - skippableComposables
}

private data class PrintableReport(
    val skippable: String,
    val unskippable: String,
    val restartable: String,
    val skippableVsTotal: String,
    val unskippableVsTotal: String,
    val restartableVsTotal: String,
    val total: String,
    val stable: String,
    val unstable: String,
    val unknownStable: String,
    val stableVsTotal: String,
    val unstableVsTotal: String,
    val unknownStableVsTotal: String,
    val totalArgs: String,
)

private fun CompilerReport.toPrintable(): PrintableReport {
    val skippablePercent = skippableComposables.toPercent(totalComposables)
    val unskippablePercent = unskippableComposables().toPercent(totalComposables)
    val restartablePercent = restartableComposables.toPercent(totalComposables)
    val stableArgPercent = knownStableArguments.toPercent(totalArguments)
    val unstableArgPercent = knownUnstableArguments.toPercent(totalArguments)
    val unknownStableArgPercent = unknownStableArgs.toPercent(totalArguments)

    return PrintableReport(
        skippable = skippableComposables.toPrintable(CHAR_COUNT_SHORT),
        unskippable = unskippableComposables().toPrintable(CHAR_COUNT_SHORT),
        restartable = restartableComposables.toPrintable(CHAR_COUNT_SHORT),
        skippableVsTotal = skippablePercent.toPrintable(CHAR_COUNT_MID),
        unskippableVsTotal = unskippablePercent.toPrintable(CHAR_COUNT_MID),
        restartableVsTotal = restartablePercent.toPrintable(CHAR_COUNT_MID),
        total = totalComposables.toPrintable(CHAR_COUNT_LONG),
        stable = knownStableArguments.toPrintable(CHAR_COUNT_SHORT),
        unstable = knownUnstableArguments.toPrintable(CHAR_COUNT_SHORT),
        unknownStable = unknownStableArgs.toPrintable(CHAR_COUNT_SHORT),
        stableVsTotal = stableArgPercent.toPrintable(CHAR_COUNT_MID),
        unstableVsTotal = unstableArgPercent.toPrintable(CHAR_COUNT_MID),
        unknownStableVsTotal = unknownStableArgPercent.toPrintable(CHAR_COUNT_MID),
        totalArgs = totalArguments.toPrintable(CHAR_COUNT_LONG),
    )
}

private fun Int.toPercent(total: Int) = ((toDouble() / total) * 100).round()
private fun Double.round() = String.format("%.1f", this).toDouble()
private fun Number.toPrintable(availCharCount: Int) = toString().padEnd(availCharCount, ' ')

private const val CHAR_COUNT_SHORT = 5
private const val CHAR_COUNT_MID = 10
private const val CHAR_COUNT_LONG = 18

private const val UTF8_CHARSET = "UTF-8"

private object TableStyles {
    const val HEADER = "tg-dt89"
    const val ITEM = "tg-0lax"
    const val ITEM_GREEN = "tg-1o19"
    const val ITEM_RED = "tg-og4q"
}

private object TableCellClass {
    const val MODULE = "module_cell"
    const val REPORTS = "reports_cell"
    const val UNSKIPPABLE = "unskippable_cell"
}

private fun Element.onTableHead(
    content: Element.() -> Unit,
) = selectFirst("thead")!!.apply { content(this@apply) }

private fun Element.onTableBody(
    content: Element.() -> Unit,
) = selectFirst("tbody")!!.apply { content(this@apply) }

private fun Element.tr(
    content: Element.() -> Unit,
) = appendElement("tr").apply { content(this@apply) }

private fun Element.th(
    content: Element.() -> Unit,
) = appendElement("th").apply { content(this@apply) }

private fun Element.td(
    content: Element.() -> Unit,
) = appendElement("td").apply { content(this@apply) }

private val Project.android: BaseExtension
    get() = extensions.findByName("android") as BaseExtension