plugins {
    kotlin("jvm") version "2.0.21"
    `java-library`
    id("com.vanniktech.maven.publish") version "0.30.0"
}

group = "com.omnider"
version = "0.1.3"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.11.0")
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.0")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
}

kotlin {
    jvmToolchain(17)
}

java {
    withJavadocJar()
    withSourcesJar()
}

tasks.test {
    useJUnitPlatform()
    exclude("**/ContactsIntegrationTest.class")
}

mavenPublishing {
    publishToMavenCentral(com.vanniktech.maven.publish.SonatypeHost.CENTRAL_PORTAL, automaticRelease = true)
    signAllPublications()
    coordinates("com.omnider", "omnider-kotlin", version.toString())
    pom {
        name.set("omnider-kotlin")
        description.set("Official Kotlin SDK for the Omnider REST API")
        inceptionYear.set("2026")
        url.set("https://github.com/Omnider-Tech/omniderkotlin")
        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/licenses/MIT")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("omnider")
                name.set("Omnider Tech")
                email.set("developer@omnider.com")
                organization.set("Omnider")
                organizationUrl.set("https://omnider.com")
            }
        }
        scm {
            url.set("https://github.com/Omnider-Tech/omniderkotlin")
            connection.set("scm:git:git://github.com/Omnider-Tech/omniderkotlin.git")
            developerConnection.set("scm:git:ssh://github.com/Omnider-Tech/omniderkotlin.git")
        }
    }
}
