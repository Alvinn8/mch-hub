plugins {
	java
	id("org.springframework.boot") version "4.0.1"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "ca.bkaw.mch"
version = "0.0.0" // Placeholder. The version is the git tag.
description = "Mch Hub backend"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

repositories {
	mavenLocal {
		mavenContent { snapshotsOnly() }
	}
	mavenCentral()
	maven {
        url = uri("https://maven.bkaw.ca/repository/maven-public/")
    }
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
	implementation("ca.bkaw.mch:mch:${property("mchVersion")}")
	implementation("ca.bkaw.mch:mch-viewer-standalone:${property("mchViewerStandaloneVersion")}")
	runtimeOnly("org.postgresql:postgresql")
	testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
	useJUnitPlatform()
}

// Lets the application read the library versions
tasks.processResources {
	from("gradle.properties")
}

// Seed demo data when running locally. The Docker image does not use this profile.
tasks.named<org.springframework.boot.gradle.tasks.run.BootRun>("bootRun") {
	systemProperty("spring.profiles.default", "demo")
}
