import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * lib.testfixtures: a `src/testFixtures` source set, next to `main` and `test`, for the fakes of
 * this module's contracts. Apply it in the api module that owns the interface, put the fake in
 * `src/testFixtures/java/<same package>`, and depend on it from other modules' tests with
 * `testImplementation(testFixtures(projects.<module>))`.
 */
class TestFixturesLibPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            requireKotlin("lib.testfixtures")

            when {
                pluginManager.hasPlugin("com.android.library") ->
                    extensions.getByType(LibraryExtension::class.java).testFixtures.enable = true

                isJvm -> pluginManager.apply("java-test-fixtures")

                else -> throw GradleException("lib.testfixtures needs a library module; $path is an application.")
            }
        }
    }
}
