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

// Read project properties here (inside the task block, property() would look on the task).
val resourceProps = mapOf(
    "id" to modId,
    "name" to project.property("mod.name").toString(),
    "version" to modVersion,
    "description" to project.property("mod.description").toString(),
    "issues" to project.property("mod.issues").toString(),
    "license" to project.property("mod.license").toString(),
    "mcdep" to project.property("minecraft_version_range").toString(),
    "forge_version" to neoVersion,
    "yacl_version" to yaclVersion,
)

tasks.processResources {
    inputs.properties(resourceProps)

    filesMatching(listOf("META-INF/neoforge.mods.toml", "**/lang/en_us.json")) {
        expand(resourceProps)
        filteringCharset = "UTF-8"
    }

    // QUASAR: upstream wrote its lang files as nested JSON and relied on the fletching-table plugin to
    // flatten them. The ModDevGradle port dropped that plugin, and Minecraft refuses a whole language
    // file that has nested objects, so every mod's text showed up as raw keys. Flatten them here:
    // keys are joined with '.', and a child key equal to its parent's key names the parent itself.
    doLast {
        fun flatten(prefix: String, value: Any?, out: MutableMap<String, Any?>) {
            if (value is Map<*, *>) {
                for ((k, v) in value) {
                    val key = k.toString()
                    val full = when {
                        prefix.isEmpty() -> key
                        key == prefix.substringAfterLast('.') && v !is Map<*, *> -> prefix
                        else -> "$prefix.$key"
                    }
                    flatten(full, v, out)
                }
            } else out[prefix] = value
        }
        destinationDir.walkTopDown().filter { it.isFile && it.path.replace('\\', '/').contains("/lang/") && it.name.endsWith(".json") }.forEach { f ->
            val parsed = groovy.json.JsonSlurper().parse(f, "UTF-8") as Map<*, *>
            val flat = linkedMapOf<String, Any?>()
            flatten("", parsed, flat)
            f.writeText(groovy.json.JsonOutput.prettyPrint(groovy.json.JsonOutput.toJson(flat)), Charsets.UTF_8)
        }
    }
}
