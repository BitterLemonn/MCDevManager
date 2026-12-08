import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
        vendor = JvmVendorSpec.JETBRAINS
    }
}

tasks.withType<JavaExec>().configureEach {
    javaLauncher.set(javaToolchains.launcherFor(java.toolchain))
}

dependencies {
    implementation(projects.shared)

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)
    implementation(libs.compose.uiToolingPreview)
    // compose ui —— WindowDragArea / Window / FrameWindowScope 等 desktop API
    implementation(libs.compose.ui)
    // material3
    implementation(libs.compose.material3)
    // richeditor
    implementation(libs.richeditor.compose)
    // logback
    implementation(libs.logback.classic)
    // JetBrains Runtime 自定义标题栏 API（非 JBR 运行时安全降级）
    implementation(libs.jbr.api)

    testImplementation(libs.kotlin.testJunit)
}

val appName = "MCDevManager"
val appVersion = libs.versions.versions.name.get()

compose.desktop {
    application {
        mainClass = "com.lemon.mcdevmanagermp.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = appName
            packageVersion = appVersion

            windows {
                menuGroup = appName
                upgradeUuid = "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
                iconFile.set(project.file("icons/icon-windows.ico"))
            }

            macOS {
                // macOS jpackage 要求版本号为 1-3 个整数用点号分隔（如 1.0.0）
                // 不支持前导零、预发布后缀、超过 3 段
                val cleanVersion = appVersion.substringBefore("-").removePrefix("0.")
                packageVersion = cleanVersion.split(".").take(3).joinToString(".")
                iconFile.set(project.file("icons/icon-mac.icns"))
            }

            linux {
                iconFile.set(project.file("icons/icon-linux.png"))
            }
        }
    }
}

tasks.register<Zip>("packagePortable") {
    group = "released"
    description = "Create a portable zip archive (免安装版)"
    dependsOn("createDistributable")

    from(layout.buildDirectory.dir("compose/binaries/main/app/${appName}"))
    into(appName)
    archiveFileName.set("$appName-$appVersion-portable.zip")
    destinationDirectory.set(layout.buildDirectory.dir("release/portable"))
}

tasks.register<Copy>("packageInstaller") {
    group = "released"
    description = "Create an MSI installer (安装版)"
    dependsOn("packageMsi")

    from(layout.buildDirectory.dir("compose/binaries/main/msi")) {
        include("*.msi")
    }
    into(layout.buildDirectory.dir("release/msi"))
}