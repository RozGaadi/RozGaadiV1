import org.gradle.api.tasks.testing.TestDescriptor
import org.gradle.api.tasks.testing.TestListener
import org.gradle.api.tasks.testing.TestResult

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
    alias(libs.plugins.kover)
}

kover {
    reports {
        filters {
            excludes {
                classes(
                    "*Fragment",
                    "*Fragment$*",
                    "*Activity",
                    "*Activity$*",
                    "*.databinding.*",
                    "*.BuildConfig",
                    "*_Factory*",
                    "*_MembersInjector*",
                    "*_ViewBinding*",
                    "*ComposableSingletons*",
                    "*Preview*",
                    "*_LifecycleAdapter*",
                    "*Hilt_*",
                    "*.Hilt_*"
                )
            }
        }
    }
}

android {
    namespace = "com.rozgaadi"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.rozgaadi"
        minSdk = 23
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }

    buildTypes {
        debug {
            // Allows enabling R8 in debug via: ./gradlew assembleDebug -PminifyDebug=true
            isMinifyEnabled = project.hasProperty("minifyDebug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("debug")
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
    buildFeatures {
        compose = true
    }

    sourceSets {
        getByName("main") {
            java.srcDirs("src/main/kotlin")
            kotlin.srcDirs("src/main/kotlin")
            manifest.srcFile("src/main/AndroidManifest.xml")
            res.srcDirs("src/main/res")
        }
        getByName("test") {
            java.srcDirs("test/unit")
            kotlin.srcDirs("test/unit")
        }
        getByName("androidTest") {
            java.srcDirs("test/android")
            kotlin.srcDirs("test/android")
        }
    }

    testOptions {
        unitTests.all {
            it.testLogging {
                events("passed", "skipped", "failed")
                showStandardStreams = true
                exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
            }
            it.addTestListener(object : TestListener {
                override fun beforeSuite(suite: TestDescriptor) {}
                override fun beforeTest(testDescriptor: TestDescriptor) {}
                override fun afterTest(testDescriptor: TestDescriptor, result: TestResult) {}
                override fun afterSuite(suite: TestDescriptor, result: TestResult) {
                    if (suite.parent == null) { // root suite
                        val output = "Unit Test Results: ${result.resultType} (${result.testCount} tests, ${result.successfulTestCount} passed, ${result.failedTestCount} failed, ${result.skippedTestCount} skipped)"
                        val startItem = "|  "
                        val endItem = "  |"
                        val repeatLength = startItem.length + output.length + endItem.length
                        println("\n" + ("-".repeat(repeatLength)) + "\n" + startItem + output + endItem + "\n" + ("-".repeat(repeatLength)))
                    }
                }
            })
        }
    }
}

// Helper task to print Android Instrumented Test results to console
abstract class AndroidTestSummaryTask : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val testResultsDir: DirectoryProperty

    @TaskAction
    fun printSummary() {
        val resultsDir = testResultsDir.get().asFile
        if (resultsDir.exists()) {
            resultsDir.walkTopDown()
                .filter { it.extension == "xml" }
                .forEach { file ->
                    try {
                        val dbFactory = javax.xml.parsers.DocumentBuilderFactory.newInstance()
                        val dBuilder = dbFactory.newDocumentBuilder()
                        val doc = dBuilder.parse(file)
                        doc.documentElement.normalize()
                        val testSuites = doc.getElementsByTagName("testsuite")
                        for (i in 0 until testSuites.length) {
                            val testSuite = testSuites.item(i)
                            if (testSuite != null) {
                                val name = testSuite.attributes.getNamedItem("name")?.nodeValue ?: "Unknown"
                                val tests = testSuite.attributes.getNamedItem("tests")?.nodeValue ?: "0"
                                val failures = testSuite.attributes.getNamedItem("failures")?.nodeValue ?: "0"
                                val errors = testSuite.attributes.getNamedItem("errors")?.nodeValue ?: "0"
                                val skipped = testSuite.attributes.getNamedItem("skipped")?.nodeValue ?: "0"
                                
                                val totalTests = tests.toInt()
                                val totalFailures = failures.toInt() + errors.toInt()
                                val totalSkipped = skipped.toInt()
                                val totalPassed = totalTests - totalFailures - totalSkipped
                                
                                val status = if (totalFailures == 0) "SUCCESS" else "FAILURE"
                                val output = "Android Test Results ($name): $status ($totalTests tests, $totalPassed passed, $totalFailures failed, $totalSkipped skipped)"
                                val startItem = "|  "
                                val endItem = "  |"
                                val repeatLength = startItem.length + output.length + endItem.length
                                println("\n" + ("-".repeat(repeatLength)) + "\n" + startItem + output + endItem + "\n" + ("-".repeat(repeatLength)))
                            }
                        }
                    } catch (_: Exception) {
                        // Silent fail if XML is malformed
                    }
                }
        }
    }
}

tasks.register<AndroidTestSummaryTask>("printAndroidTestSummary") {
    testResultsDir.set(layout.buildDirectory.dir("outputs/androidTest-results/connected"))
}

// Ensure the summary is printed after android tests
tasks.matching { it.name.contains("AndroidTest") && it.name != "printAndroidTestSummary" }.all {
    finalizedBy("printAndroidTestSummary")
}

// Custom task to build and show APK size
// Usage: ./gradlew buildAndReport -Pvariant=debug (or release)
tasks.register("buildAndReport") {
    val variantAttr = project.findProperty("variant")?.toString() ?: "debug"
    val variantCapitalized = variantAttr.replaceFirstChar { it.uppercase() }
    val buildDir = layout.buildDirectory

    dependsOn("assemble$variantCapitalized")

    doLast {
        val buildType = variantAttr.lowercase()
        val apkDir = buildDir.dir("outputs/apk/$buildType").get().asFile
        if (apkDir.exists()) {
            apkDir.walkTopDown().filter { it.extension == "apk" }.forEach { file ->
                println("\n" + ("=".repeat(60)))
                println("📦 APK Generated: ${file.name}")
                println("📊 Size: ${String.format("%.2f", file.length().toDouble() / (1024 * 1024))} MB")
                println("📍 Path: ${file.absolutePath}")
                println("=".repeat(60) + "\n")
            }
        } else {
            println("\n❌ Error: APK directory not found at ${apkDir.absolutePath}")
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.firebase.firestore)
    implementation(libs.lottie.compose)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)
    
    // Image Loading
    implementation(libs.coil.compose)
    implementation(libs.coil.network)
    
    // ML Kit Translation
    implementation("com.google.mlkit:translate:17.0.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.11.0")
    
    // Firebase Dependencies
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.storage)
    implementation(libs.firebase.database)
    implementation(platform("com.google.firebase:firebase-bom:33.9.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-storage")
    implementation("com.google.firebase:firebase-database")
    implementation("com.google.firebase:firebase-messaging")

    implementation(libs.play.services.location)

    // Security Patches: Force-aligning transitive dependencies to resolve security vulnerabilities
    constraints {
        implementation(libs.netty.codec.http) { because("CVE-2024-29025, CVE-2026-41417 (RCE/DoS)") }
        implementation(libs.protobuf.java) { because("CVE-2024-7254 (DoS)") }
        implementation(libs.jackson.databind) { because("CVE-2018-7489, CVE-2023-35116 (RCE)") }
        implementation(libs.okio) { because("Ensures latest memory-safe I/O layer") }
    }

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}