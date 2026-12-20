import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * lib.test: unit-test libraries (JUnit, Mockito, coroutines-test), plus
 * core-testing and the AndroidX test runner and Espresso in Android modules.
 * In Android modules, android.jar stubs return default values in unit tests,
 * so code that logs through android.util.Log can be tested on the JVM.
 */
class TestLibPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            requireKotlin("lib.test")

            addLibs("testImplementation", "junit", "mockito-core", "mockito-kotlin", "kotlinx-coroutines-test")
            if (isAndroid) {
                extensions.getByType(CommonExtension::class.java)
                    .testOptions.unitTests.isReturnDefaultValues = true
                addLibs("testImplementation", "arch-core-testing")
                addLibs("androidTestImplementation", "androidx-junit", "androidx-espresso-core")
            }
        }
    }
}
