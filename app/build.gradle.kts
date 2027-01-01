import com.mikepenz.aboutlibraries.plugin.DuplicateMode
import java.util.Properties

plugins {
    alias(libs.plugins.about.libraries)
    alias(libs.plugins.com.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.firebase.appdistribution)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.google.services)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.parcelize)
    alias(libs.plugins.protobuf)
    alias(libs.plugins.serialization)
}

ksp {
    arg("appfunctions:aggregateAppFunctions", "true")
}

// https://developer.android.com/studio/publish/app-signing#secure-shared-keystore
val keystoreProperties: Properties? =
    providers.fileContents(
        rootProject.layout.projectDirectory.file("keystore.properties"),
    ).asText.orNull?.let { content ->
        Properties().apply {
            content.reader().use { load(it) }
        }
    }

// https://developer.android.com/build/jdks#toolchain
// https://kotlinlang.org/docs/gradle-configure-project.html#gradle-java-toolchains-support
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

android {
    namespace = "com.github.tatsuyafujisaki.androidplayground"
    compileSdk {
        version =
            release(libs.versions.compile.target.sdk.get().toInt()) {
                minorApiLevel = libs.versions.compile.sdk.minor.get().toInt()
            }
    }

    defaultConfig {
        applicationId = "com.github.tatsuyafujisaki.androidplayground"
        minSdk = libs.versions.min.sdk.get().toInt()
        targetSdk = libs.versions.compile.target.sdk.get().toInt()
        versionCode = 1
        versionName = "1.0.0"
    }

    // https://developer.android.com/build/build-variants#signing
    signingConfigs {
        if (keystoreProperties != null) {
            create("release") {
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
                storeFile = file(path = keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt")
            )

            signingConfig = signingConfigs.findByName("release")
        }
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {
    debugImplementation(libs.ui.tooling)
    implementation(libs.about.libraries.compose)
    implementation(libs.activity.compose)
    implementation(libs.appfunctions)
    implementation(libs.appfunctions.service)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.compose.material3.adaptive.navigation3)
    implementation(libs.datastore)
    implementation(libs.datastore.preferences)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.appcheck.playintegrity)
    implementation(libs.firebase.config)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.messaging)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.kotlinx.datetime)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.viewmodel.navigation3)
    implementation(libs.logging.interceptor)
    implementation(libs.material3)
    implementation(libs.media3.common.ktx)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui.compose.material3)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.navigationevent.compose)
    implementation(libs.okhttp)
    implementation(libs.paging.compose)
    implementation(libs.protobuf.kotlin.lite)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.room.runtime)
    implementation(libs.ui.tooling.preview)
    implementation(platform(libs.compose.bom))
    implementation(platform(libs.firebase.bom))
    implementation(platform(libs.okhttp.bom))
    implementation(platform(libs.retrofit.bom))
    ksp(libs.appfunctions.compiler)
    ksp(libs.hilt.android.compiler)
    ksp(libs.kotlinx.metadata.jvm)
    ksp(libs.room.compiler)
}

aboutLibraries {
    // Specifies the configPath, where I can place additional library and license entries.
    // https://github.com/mikepenz/AboutLibraries?tab=readme-ov-file#gradle-plugin-configuration
    collect.configPath = file(path = "config")

    library {
        // Avoids displaying duplicate entries.
        duplicationMode = DuplicateMode.MERGE
    }
}

protobuf {
    protoc {
        artifact = libs.protoc.get().toString()
    }
    generateProtoTasks {
        all().configureEach {
            // protobuf-kotlin-lite requires both the Java and the Kotlin generator in lite mode.
            // https://github.com/google/protobuf-gradle-plugin?tab=readme-ov-file#default-outputs
            builtins.create("java").option("lite")
            builtins.create("kotlin").option("lite")
        }
    }
}
