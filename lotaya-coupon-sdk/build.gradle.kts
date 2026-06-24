plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("maven-publish")
}

android {
    namespace = "app.lotayadinga.coupon"
    compileSdk = 35

    defaultConfig {
        minSdk = 23
        consumerProguardFiles("consumer-rules.pro")
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}

publishing {
    publications {
        register<MavenPublication>("release") {
            groupId = "com.github.htetrkarlwin1996-spec"
            artifactId = "lotayadingasdk"
            version = "1.0.1"

            afterEvaluate {
                from(components["release"])
            }
        }
    }
}
