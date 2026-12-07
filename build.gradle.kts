// Quasar fork build: NeoForge 26.3 with ModDevGradle.
// Upstream (FalseMSP/SoundPhysicsPerfected) builds Fabric/NeoForge/Forge with Stonecutter;
// this branch only targets NeoForge 26.3. See QUASAR-CHANGES.md.

plugins {
    `java-library`
    idea
    id("net.neoforged.moddev") version "2.0.148"
    id("io.freefair.lombok") version "8.14"
}

val modId = property("mod.id").toString()
val modVersion = property("mod.version").toString()
val neoVersion = property("neo_version").toString()
val yaclVersion = property("deps.yacl_version").toString()
val mcVersion = property("minecraft_version").toString()

version = modVersion
group = property("mod.group").toString()
base { archivesName.set(modId) }

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

neoForge {
    version = neoVersion

    runs {
        create("client") {
            client()
        }
    }

    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
}

repositories {
    maven("https://maven.isxander.dev/releases") // YACL
    maven("https://maven.maxhenkel.de/repository/public") // Simple Voice Chat API (optional integration)
    maven("https://api.modrinth.com/maven")
}

dependencies {
    implementation("dev.isxander:yet-another-config-lib:$yaclVersion+$mcVersion-neoforge") { isTransitive = false }
    compileOnly("de.maxhenkel.voicechat:voicechat-api:${property("deps.voicechat_api_version")}")
}

tasks.processResources {
    val props = mapOf(
        "id" to modId,
        "name" to property("mod.name"),
        "version" to modVersion,
        "description" to property("mod.description"),
        "issues" to property("mod.issues"),
        "license" to property("mod.license"),
        "mcdep" to property("minecraft_version_range"),
        "forge_version" to neoVersion,
        "yacl_version" to yaclVersion,
    )
    inputs.properties(props)

    filesMatching(listOf("META-INF/neoforge.mods.toml", "**/lang/en_us.json")) {
        expand(props)
        filteringCharset = "UTF-8"
    }
}
