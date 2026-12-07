import java.security.MessageDigest
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// The web HUD (../../index.html + its game data ../../hud-data.js) is the single source of truth:
// both are copied into the APK's assets at build time. The Tailwind CDN script is swapped for the pre-built web/hud.css so the
// overlay works offline and starts faster (regenerate with: node android/web/build-css.mjs).
val webAssetsDir = layout.buildDirectory.dir("generated/webassets")
val copyWebHud by tasks.registering {
    val page = rootProject.file("../index.html")
    val data = rootProject.file("../hud-data.js")
    val css = rootProject.file("web/hud.css")
    val stamp = rootProject.file("web/hud.css.stamp")
    inputs.files(page, data, css, stamp)
    outputs.dir(webAssetsDir)
    doLast {
        val out = webAssetsDir.get().asFile.apply { deleteRecursively(); mkdirs() }
        var html = page.readText()
        val cdn = """<script src="https://cdn.tailwindcss.com"></script>"""
        check(html.contains(cdn)) { "index.html no longer loads the Tailwind CDN the way this build expects" }
        html = html.replace(cdn, """<link rel="stylesheet" href="hud.css">""")
        html = Regex("""<script>\s*tailwind\.config\s*=[\s\S]*?</script>""").replace(html, "")
        check(!html.contains("tailwind.config")) { "could not strip the inline tailwind.config block" }
        File(out, "index.html").writeText(html)
        data.copyTo(File(out, "hud-data.js"), overwrite = true)
        css.copyTo(File(out, "hud.css"), overwrite = true)

        val hash = MessageDigest.getInstance("SHA-256").digest(page.readBytes())
            .joinToString("") { "%02x".format(it) }
        if (!stamp.exists() || stamp.readText().trim() != hash) {
            logger.warn("w: web/hud.css was built from an older index.html; new classes may be unstyled. Run: node android/web/build-css.mjs")
        }
    }
}

android {
    namespace = "com.tacticalhud.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.tacticalhud.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 2
        versionName = "1.1"
    }

    // Release signing: uses your own key when android/keystore.properties exists
    // (create it with tools/make-release-key.sh), otherwise the local debug key.
    val keystoreProps = rootProject.file("keystore.properties")
    signingConfigs {
        if (keystoreProps.exists()) {
            val p = Properties().apply { keystoreProps.inputStream().use { load(it) } }
            create("release") {
                storeFile = rootProject.file(p.getProperty("storeFile"))
                storePassword = p.getProperty("storePassword")
                keyAlias = p.getProperty("keyAlias")
                keyPassword = p.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }

    sourceSets["main"].assets.srcDir(webAssetsDir)

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

tasks.named("preBuild") { dependsOn(copyWebHud) }

dependencies {
    testImplementation("junit:junit:4.13.2")
}
