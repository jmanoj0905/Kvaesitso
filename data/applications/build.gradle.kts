import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.net.URI

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.plugin.serialization)
}

val catalogUrl = providers.gradleProperty("appCategoryCatalogUrl")
    .orElse("https://github.com/jmanoj0905/Kvaesitso/releases/download/app-category-catalog-v1/catalog.json.gz")
    .map { value ->
        if (value.isBlank()) return@map ""
        val uri = URI(value.trim())
        require(uri.scheme == "https" && uri.host != null && uri.userInfo == null && uri.fragment == null) {
            "appCategoryCatalogUrl must be an HTTPS URL without credentials or a fragment"
        }
        uri.toASCIIString()
    }

android {
    buildFeatures {
        buildConfig = true
    }

    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
        buildConfigField("String", "APP_CATEGORY_CATALOG_URL", "\"${catalogUrl.get()}\"")
        
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    namespace = "de.mm20.launcher2.applications"
}

dependencies {
    implementation(libs.bundles.kotlin)
    implementation(libs.androidx.core)
    implementation(libs.androidx.appcompat)

    implementation(libs.bundles.androidx.lifecycle)

    implementation(libs.koin.android)

    implementation(libs.commons.text)

    implementation(project(":core:base"))
    implementation(project(":core:ktx"))
    implementation(project(":core:compat"))
    implementation(project(":core:profiles"))

    testImplementation(libs.junit)

}
