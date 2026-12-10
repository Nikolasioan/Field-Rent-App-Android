import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.roborazzi)
}

// Release signing is read from android/keystore.properties (never committed).
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

// Sign-in provider keys. Put them in android/local.properties (never committed), pass them as Gradle
// properties (-PGOOGLE_WEB_CLIENT_ID=...) or as environment variables in CI. A missing key hides that
// sign-in button. See README "Google and Facebook sign-in".
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun secret(name: String): String =
    (providers.gradleProperty(name).orNull ?: providers.environmentVariable(name).orNull ?: localProperties.getProperty(name))
        ?.trim().orEmpty()

/**
 * Firebase (push notifications) for one application id: read from app/google-services.json as
 * downloaded from the Firebase console (register both com.sportspot.app and com.sportspot.app.debug
 * there). No file, or no entry for this package: push notifications are simply off in that build.
 * We read the file ourselves instead of applying the google-services plugin, so builds without it
 * (CI, contributors) keep working.
 */
data class FirebaseClient(val appId: String, val apiKey: String, val projectId: String, val senderId: String)

fun firebaseClient(packageName: String): FirebaseClient? {
    val file = file("google-services.json")
    if (!file.exists()) return null
    @Suppress("UNCHECKED_CAST")
    val json = groovy.json.JsonSlurper().parse(file) as Map<String, Any?>
    val project = json["project_info"] as? Map<String, Any?> ?: return null
    @Suppress("UNCHECKED_CAST")
    val clients = json["client"] as? List<Map<String, Any?>> ?: return null
    val client = clients.firstOrNull { entry ->
        val info = entry["client_info"] as? Map<*, *>
        (info?.get("android_client_info") as? Map<*, *>)?.get("package_name") == packageName
    } ?: return null
    val appId = (client["client_info"] as Map<*, *>)["mobilesdk_app_id"] as? String ?: return null
    val apiKey = ((client["api_key"] as? List<*>)?.firstOrNull() as? Map<*, *>)?.get("current_key") as? String ?: return null
    return FirebaseClient(
        appId = appId,
        apiKey = apiKey,
        projectId = project["project_id"] as? String ?: return null,
        senderId = project["project_number"] as? String ?: return null,
    )
}

fun com.android.build.api.dsl.ApplicationBuildType.firebase(packageName: String) {
    val client = firebaseClient(packageName)
    buildConfigField("String", "FIREBASE_APP_ID", "\"${client?.appId.orEmpty()}\"")
    buildConfigField("String", "FIREBASE_API_KEY", "\"${client?.apiKey.orEmpty()}\"")
    buildConfigField("String", "FIREBASE_PROJECT_ID", "\"${client?.projectId.orEmpty()}\"")
    buildConfigField("String", "FIREBASE_SENDER_ID", "\"${client?.senderId.orEmpty()}\"")
}

// Play Integrity: the Google Cloud project *number* linked in Play Console > App integrity.
// Empty: the app sends no integrity tokens (fine while the API runs with PLAY_INTEGRITY_MODE=off).
val cloudProjectNumber = secret("CLOUD_PROJECT_NUMBER").toLongOrNull() ?: 0L

val googleWebClientId = secret("GOOGLE_WEB_CLIENT_ID")
val facebookAppId = secret("FACEBOOK_APP_ID")
val facebookClientToken = secret("FACEBOOK_CLIENT_TOKEN")

android {
    namespace = "com.sportspot.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.sportspot.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { useSupportLibrary = true }

        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$googleWebClientId\"")
        buildConfigField("String", "FACEBOOK_APP_ID", "\"$facebookAppId\"")
        buildConfigField("String", "FACEBOOK_CLIENT_TOKEN", "\"$facebookClientToken\"")
        buildConfigField("long", "CLOUD_PROJECT_NUMBER", "${cloudProjectNumber}L")
        // Read by the Facebook SDK from the manifest.
        resValue("string", "facebook_app_id", facebookAppId)
        resValue("string", "facebook_client_token", facebookClientToken)
        resValue("string", "fb_login_protocol_scheme", "fb$facebookAppId")
    }

    signingConfigs {
        if (keystoreProperties.isNotEmpty()) {
            create("release") {
                storeFile = file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // 10.0.2.2 is the host machine as seen from the Android emulator.
            buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:8000/api/v1/\"")
            // Shared league links (/l/{id}) on the same host as the API open the app.
            manifestPlaceholders["linkScheme"] = "http"
            manifestPlaceholders["linkHost"] = "10.0.2.2"
            applicationIdSuffix = ".debug"
            firebase("com.sportspot.app.debug")
        }
        release {
            buildConfigField("String", "API_BASE_URL", "\"https://api.sportspot.app/api/v1/\"")
            manifestPlaceholders["linkScheme"] = "https"
            manifestPlaceholders["linkHost"] = "api.sportspot.app"
            firebase("com.sportspot.app")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfigs.findByName("release")?.let { signingConfig = it }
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
    androidResources {
        generateLocaleConfig = true
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true // Robolectric screenshot tests render real resources
        }
    }
    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        freeCompilerArgs.addAll(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.layout.ExperimentalLayoutApi",
            "-opt-in=kotlinx.serialization.ExperimentalSerializationApi",
            "-Xannotation-default-target=param-property",
        )
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.browser)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.animation)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.stripe.android)
    implementation(libs.play.services.location)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.google.id)
    implementation(libs.facebook.login)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
    implementation(libs.play.integrity)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.hilt.android.testing)
    kspTest(libs.hilt.compiler)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
