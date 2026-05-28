import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply {
                apply("zestio.android.library")
                apply("zestio.android.compose")
                apply("zestio.android.hilt")
            }

            dependencies {
                add("api", project(":core:core-ui"))
                add("api", project(":core:core-domain"))
                add("implementation", project(":core:core-auth"))
            }
        }
    }
}
