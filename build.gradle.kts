plugins {
    `java-library`
    `maven-publish`
}

repositories {
    mavenCentral()
}

val jacksonVersion = "2.18.2"

dependencies {
    api("com.fasterxml.jackson.core:jackson-databind:$jacksonVersion")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:$jacksonVersion")

    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    withSourcesJar()
    withJavadocJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(11)
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Xlint:-serial", "-Xlint:-options"))
}

tasks.withType<Javadoc>().configureEach {
    (options as StandardJavadocDocletOptions).addStringOption("Xdoclint:none", "-quiet")
}

tasks.test {
    useJUnitPlatform()
    maxHeapSize = "512m"
    maxParallelForks = 1
    testLogging { events("failed"); exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
}

tasks.jar {
    manifest { attributes("Automatic-Module-Name" to "co.talksign", "Implementation-Version" to project.version) }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "talksign-java"
            from(components["java"])
            pom {
                name.set("Talksign Java SDK")
                description.set("Official Java SDK for the Talksign API: sign-language video, avatars, jobs and browser tokens.")
                url.set("https://talksign.co")
                licenses { license { name.set("Apache-2.0"); url.set("https://www.apache.org/licenses/LICENSE-2.0") } }
                developers { developer { id.set("talksign"); name.set("Talksign") } }
                scm { url.set("https://github.com/talksign/talksign-java") }
            }
        }
    }
}
