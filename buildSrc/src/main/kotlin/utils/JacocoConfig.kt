package utils

import com.android.build.gradle.BaseExtension
import groovy.xml.XmlSlurper
import groovy.xml.slurpersupport.NodeChild
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.register
import org.gradle.testing.jacoco.plugins.JacocoPluginExtension
import org.gradle.testing.jacoco.tasks.JacocoReport
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt

/**
 * @param instruction The percent coverage limit for instruction
 * @param branch The percent coverage limit for branch
 */
fun Project.enableJacocoReports(
    instruction: Double,
    branch: Double,
) {
    extensions.getByType<JacocoPluginExtension>().apply {
        toolVersion = libs.versions.jacoco.get()
    }
    limits["instruction"] = instruction
    limits["branch"] = branch
    afterEvaluate {
        val buildTypes = android.buildTypes.map { buildType -> buildType.name }
        var productFlavors = android.productFlavors.map { flavor -> flavor.name }

        if (productFlavors.isEmpty()) {
            productFlavors = productFlavors + ""
        }

        productFlavors.forEach { flavor ->
            buildTypes.forEach { buildType ->
                val sourceName: String
                val sourcePath: String

                if (flavor.isEmpty()) {
                    sourceName = buildType
                    sourcePath = buildType
                } else {
                    sourceName = "${flavor}${buildType.capitalize(Locale.ENGLISH)}"
                    sourcePath = "$flavor/$buildType"
                }

                val testTaskName = "test${sourceName.capitalize(Locale.ENGLISH)}UnitTest"

                registerCodeCoverageTask(
                    testTaskName = testTaskName,
                    sourceName = sourceName,
                    sourcePath = sourcePath,
                )
            }
        }
    }
}

private fun Project.registerCodeCoverageTask(
    testTaskName: String,
    sourceName: String,
    sourcePath: String,
) {
    tasks.register<JacocoReport>("${testTaskName}Coverage") {
        dependsOn(testTaskName)
        group = "Reporting"
        description = "Generate Jacoco coverage reports on the ${sourceName.capitalize(Locale.ENGLISH)} build."

        val javaDirectories = fileTree(
                "${project.buildDir}/intermediates/classes/$sourcePath",
            ) { exclude(excludedFiles) }

        val kotlinDirectories = fileTree(
                "${project.buildDir}/tmp/kotlin-classes/$sourcePath",
            ) { exclude(excludedFiles) }

        val coverageSrcDirectories = listOf(
                "src/commonMain/kotlin",
            )

        classDirectories.setFrom(files(javaDirectories, kotlinDirectories))
        additionalClassDirs.setFrom(files(coverageSrcDirectories))
        sourceDirectories.setFrom(files(coverageSrcDirectories))
        executionData.setFrom(files("${project.buildDir}/jacoco/$testTaskName.exec"),)

        reports {
            xml.required.set(true)
            html.required.set(true)
        }

        doLast {
            jacocoTestReport("${testTaskName}Coverage")
        }
    }
}

/**
 *  Checks Jacoco's coverage results inside the xml file.
 *  Logs the results if coverage is successful or not
 */
@Suppress("UNCHECKED_CAST")
private fun Project.jacocoTestReport(testTaskName: String) {
    val reportsDirectory = jacoco.reportsDirectory.asFile.get()
    val report = file("$reportsDirectory/$testTaskName/$testTaskName.xml")
    var isFailure = false
    val results = report.extractTestsCoveredByType().map { entry ->
            val isMetricSuccess = entry.value >= limits[entry.key]!!
            val emoji = if (isMetricSuccess) "✅" else "❌ "
            if (!isMetricSuccess) {
                isFailure = true
            }
            "- $emoji ${entry.key} coverage rate is: ${entry.value}%, minimum is ${limits[entry.key]}%"
        }

    val resultHeader = if (isFailure) {
            "-----------------  \uD83D\uDCA5 Test Coverage Failed! \uD83D\uDCA5   ----------------------"
        } else {
            "------------------ \uD83C\uDF89 Test Coverage Success! \uD83C\uDF89 -----------------------"
        }

    println()
    with(logger) {
        quiet(resultHeader)
        results.forEach { quiet(it) }
        quiet("-----------------------------------------------------------------------")

        val htmlReport = "$reportsDirectory/$testTaskName/html/index.html"
        if (isFailure) {
            throw GradleException(
                "\uD83D\uDCA5 Oh Snap! \uD83D\uDE13 Unit test code coverage has failed." +
                        " Check out the report here -> $htmlReport",
            )
        } else {
            quiet("\uD83D\uDC4C Nice work! Test coverage has succeeded! Check out the report here -> $htmlReport")
        }
    }
}

/**
 *  Extracts tests covered in percentage by type.
 *  Sample output:
 *  ["instruction" : 85.32]
 *  ["branch" : 45.94]
 *  ["line" : 25.82]
 *  ["complexity" : 95.21]
 *  ["method" : 100.00]
 *  ["class" : 12.89]
 */
@Suppress("UNCHECKED_CAST")
private fun File.extractTestsCoveredByType(): Map<String, Double> {
    val xmlReader = XmlSlurper().apply {
            setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", false)
        }

    val counterNodes: List<NodeChild> = xmlReader.parse(this)
            .parent()
            .children()
            .filter { (it as NodeChild).name() == "counter" } as List<NodeChild>

    return counterNodes.associate { nodeChild ->
        val type = nodeChild.attributes()["type"].toString().lowercase(Locale.ENGLISH)
        val covered = nodeChild.attributes()["covered"].toString().toDouble()
        val missed = nodeChild.attributes()["missed"].toString().toDouble()
        val percentage = ((covered / (covered + missed)) * 10000.0).roundToInt() / 100.0
        type to percentage
    }
}

private val Project.android: BaseExtension
    get() = extensions.findByName("android") as BaseExtension

private val Project.jacoco: JacocoPluginExtension
    get() = extensions.findByName("jacoco") as JacocoPluginExtension

private val limits = mutableMapOf(
        "instruction" to 0.0,
        "branch" to 0.0,
        "line" to 0.0,
        "complexity" to 0.0,
        "method" to 0.0,
        "class" to 0.0,
    )

private val excludedFiles = mutableSetOf(
        "**/R.class",
        "**/R$*.class",
        "**/*\$ViewInjector*.*",
        "**/*\$ViewBinder*.*",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        "**/*Factory*",
        "**/*_MembersInjector*",
        "**/*Module*",
        "**/*Component*",
        "**android**",
        "**/BR.class",
        "**/model/**",
        "**/data/**",
        "**/di/**",
        "**/SixFlagsBuildConfig.*",
    )
