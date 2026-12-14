plugins {
    java
    application
}

group = "com.jsgalactic.example"
version = "1.0.0"

repositories {
    // Axiom is installed locally by ../axiom/scripts/publish-local. Once 0.1.0 is on Maven
    // Central, mavenLocal() can be removed and the same coordinates resolve from Central.
    mavenLocal()
    mavenCentral()
}

val axiomVersion = providers.gradleProperty("axiomVersion").orElse("0.1.0-SNAPSHOT").get()

dependencies {
    implementation("com.jsgalactic.axiom:axiom:$axiomVersion")
    implementation("com.jsgalactic.axiom:axiom-openapi:$axiomVersion")
    implementation("com.jsgalactic.axiom:axiom-openapi-ui:$axiomVersion")
    implementation("com.jsgalactic.axiom:axiom-validation:$axiomVersion")
    implementation("com.jsgalactic.axiom:axiom-security:$axiomVersion")
    implementation("com.jsgalactic.axiom:axiom-jdbc:$axiomVersion")
    implementation("com.jsgalactic.axiom:axiom-metrics:$axiomVersion")

    // The application owns its database provider and pool; Axiom never publishes either.
    implementation("com.h2database:h2:2.5.252")
    implementation("com.zaxxer:HikariCP:7.0.2")

    testImplementation("com.jsgalactic.axiom:axiom-test:$axiomVersion")
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.assertj:assertj-core:3.27.7")
}

java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
}

tasks.test { useJUnitPlatform() }

application { mainClass.set("example.backend.BookstoreApi") }
