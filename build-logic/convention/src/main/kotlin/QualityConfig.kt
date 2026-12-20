import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jlleitschuh.gradle.ktlint.KtlintExtension
import org.jlleitschuh.gradle.ktlint.reporter.ReporterType

internal fun Project.configureQuality(isAndroid: Boolean) {
    pluginManager.apply("dev.detekt")
    pluginManager.apply("org.jlleitschuh.gradle.ktlint")

    extensions.configure<DetektExtension> {
        buildUponDefaultConfig.set(true)
        allRules.set(false)
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    }

    tasks.withType<Detekt>().configureEach {
        reports {
            html.required.set(true)
            checkstyle.required.set(false)
            markdown.required.set(false)
            sarif.required.set(false)
        }
    }

    extensions.configure<KtlintExtension> {
        android.set(isAndroid)
        ignoreFailures.set(false)
        reporters {
            reporter(ReporterType.HTML)
            reporter(ReporterType.PLAIN)
        }
        filter {
            exclude("**/generated/**")
            exclude("**/build/**")
        }
    }
}
