import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "1.9.22"
    id("org.jetbrains.compose") version "1.6.1"
}

group = "com.ictu.gradecalc"
version = "1.0.0"

kotlin {
    jvmToolchain(17)
}

repositories {
    mavenCentral()
    google()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
}

dependencies {
    // Compose Desktop
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation(compose.ui)
    implementation(compose.foundation)
    implementation(compose.runtime)
    implementation(compose.uiTooling)

    // Apache POI — Excel read/write
    implementation("org.apache.poi:poi:5.2.5")
    implementation("org.apache.poi:poi-ooxml:5.2.5")

    // OkHttp — Google Sheets URL fetch
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Kotlin Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.7.3")

    // Logging (required by POI)
    implementation("org.slf4j:slf4j-simple:2.0.12")
}

compose.desktop {
    application {
        mainClass = "com.ictu.gradecalc.MainKt"
        jvmArgs += listOf("-Dfile.encoding=UTF-8")

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "ICTU Grade Calculator"
            packageVersion = "1.0.0"
            description = "ICTU Student Grade Calculator"
            copyright = "© 2024 ICTU"
            vendor = "ICTU"
            linux   { iconFile.set(project.file("src/main/resources/images/logo.png")) }
            windows {
                iconFile.set(project.file("src/main/resources/images/logo.ico"))
                menuGroup = "ICTU"
                upgradeUuid = "B4A1C2D3-E5F6-7890-ABCD-1234567890AB"
            }
            macOS {
                iconFile.set(project.file("src/main/resources/images/logo.icns"))
                bundleID = "com.ictu.gradecalc"
            }
        }
    }
}
