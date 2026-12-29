import io.gitlab.jfronny.scripts.*

plugins {
    id("jfmod") version "1.5-SNAPSHOT"
}

allprojects { group = "io.gitlab.jfronny" }
base.archivesName = "async-pack-scan"
version = "0.2.5+1.20.1.1"

jfMod {
    minecraftVersion = "1.20.1"
    yarn("build.10")
    loaderVersion = "0.14.22"
}

loom {
    accessWidenerPath.set(file("src/client/resources/async-pack-scan.accesswidener"))
}

tasks.named<Jar>("jar") {
    from("LICENSE")
}
