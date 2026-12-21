plugins {
    id("fabric-loom") version "1.16.3"
}

version = property("mod_version") as String
group = property("maven_group") as String

base {
    archivesName.set(property("archives_base_name") as String)
}

repositories {
    maven("https://maven.terraformersmc.com/releases/") {
        name = "TerraformersMC"
        content {
            includeGroup("com.terraformersmc")
        }
    }
    maven("https://maven.shedaniel.me/") {
        name = "Shedaniel"
        content {
            includeGroup("me.shedaniel.cloth")
        }
    }
    maven("https://api.modrinth.com/maven") {
        name = "Modrinth"
        content {
            includeGroup("maven.modrinth")
        }
    }
}

repositories.withType<MavenArtifactRepository>().configureEach {
    if (url.host == "repo.maven.apache.org") {
        content {
            excludeGroup("maven.modrinth")
            excludeGroup("com.terraformersmc")
            excludeGroup("me.shedaniel.cloth")
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    mappings("net.fabricmc:yarn:${property("yarn_mappings")}:v2")
    modImplementation("net.fabricmc:fabric-loader:${property("loader_version")}")

    modCompileOnly("maven.modrinth:rJXt0lpH:${property("slide_version")}")
    modCompileOnly("maven.modrinth:sS2OeY9R:${property("crouch_cushion_version")}")
    modCompileOnly("maven.modrinth:7ZwT9z3D:${property("gouge_version")}")
    modCompileOnly("maven.modrinth:4QitwNm0:${property("minopp_version")}")
    modCompileOnly("maven.modrinth:XiC6HzoU:${property("gliders_version")}")
    modCompileOnly("maven.modrinth:gedNE4y2:${property("player_animator_version")}")
    modCompileOnly("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
    modCompileOnly("com.terraformersmc:modmenu:${property("modmenu_version")}")
    modCompileOnly("me.shedaniel.cloth:cloth-config-fabric:${property("cloth_config_version")}")

    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testImplementation("maven.modrinth:4QitwNm0:${property("minopp_version")}")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.2")
}

tasks.test {
    useJUnitPlatform()
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 21
}

tasks.processResources {
    val modVersion = project.version.toString()
    inputs.property("version", modVersion)
    filesMatching("fabric.mod.json") {
        expand("version" to modVersion)
    }
}
