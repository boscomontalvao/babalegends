import org.gradle.api.Action
import org.gradle.api.Task
import org.gradle.api.specs.Spec
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
}

val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.isFile) {
        localPropertiesFile.inputStream().use(::load)
    }
}
val rawDebugApiBaseUrl = localProperties.getProperty("api.base.url")?.trim().orEmpty()
val normalizedDebugApiBaseUrl = if (rawDebugApiBaseUrl.isEmpty() || rawDebugApiBaseUrl.endsWith("/")) {
    rawDebugApiBaseUrl
} else {
    "$rawDebugApiBaseUrl/"
}

android {
    namespace = "com.babalegends"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.babalegends"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_BASE_URL", "\"$normalizedDebugApiBaseUrl\"")
        }
        release {
            buildConfigField("String", "API_BASE_URL", "\"https://api.babalegends.example.com/\"")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

class ApiBaseUrlUpToDateSpec(
    private val hasUrl: Boolean,
) : Spec<Task> {
    override fun isSatisfiedBy(element: Task): Boolean = hasUrl
}

class ValidateDebugApiBaseUrlAction(
    private val rawApiBaseUrl: String,
) : Action<Task> {
    override fun execute(task: Task) {
        if (rawApiBaseUrl.isBlank()) {
            throw GradleException(
                "Missing required property 'api.base.url' in mobile/local.properties for debug builds " +
                    "(example: api.base.url=http://<server-ip>:8080/)."
            )
        }
        if (!rawApiBaseUrl.startsWith("http://") && !rawApiBaseUrl.startsWith("https://")) {
            throw GradleException(
                "Property 'api.base.url' in mobile/local.properties must start with http:// or https://."
            )
        }
    }
}

tasks.matching { it.name == "generateDebugBuildConfig" }.configureEach {
    outputs.upToDateWhen(ApiBaseUrlUpToDateSpec(rawDebugApiBaseUrl.isNotBlank()))
    doFirst(ValidateDebugApiBaseUrlAction(rawDebugApiBaseUrl))
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}