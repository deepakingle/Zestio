import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class ComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

            val extension = extensions.findByName("android")
            if (extension is CommonExtension<*, *, *, *, *, *>) {
                extension.apply {
                    buildFeatures {
                        compose = true
                    }
                }
            }

            dependencies {
                val composeBom = "androidx.compose:compose-bom:2024.06.00"
                add("implementation", platform(composeBom))
                add("implementation", "androidx.compose.ui:ui")
                add("implementation", "androidx.compose.ui:ui-graphics")
                add("implementation", "androidx.compose.ui:ui-tooling-preview")
                add("implementation", "androidx.compose.material3:material3")
                add("implementation", "androidx.compose.material:material-icons-extended")
                add("implementation", "androidx.compose.animation:animation")
                add("implementation", "androidx.compose.foundation:foundation")
                add("debugImplementation", "androidx.compose.ui:ui-tooling")
                add("debugImplementation", "androidx.compose.ui:ui-test-manifest")
            }
        }
    }
}
