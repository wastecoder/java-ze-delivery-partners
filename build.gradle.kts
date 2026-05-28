plugins {
	java
	jacoco
	id("org.springframework.boot") version "3.5.14"
	id("io.spring.dependency-management") version "1.1.7"
	id("info.solidsoft.pitest") version "1.15.0"
}

group = "com.wastecoder.partners"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()
}

extra["mongockVersion"] = "5.5.1"

dependencies {

	// ========================
	// IMPLEMENTATION
	// ========================

	// Spring Boot Framework
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-data-mongodb")

	// Validation
	implementation("org.springframework.boot:spring-boot-starter-validation")

	// Observability
	implementation("org.springframework.boot:spring-boot-starter-actuator")

	// Database migrations (MongoDB)
	implementation("io.mongock:mongock-springboot:${property("mongockVersion")}")
	implementation("io.mongock:mongodb-springdata-v4-driver:${property("mongockVersion")}")

	// Documentation
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.6")


	// ========================
	// LOMBOK
	// ========================

	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")
	testCompileOnly("org.projectlombok:lombok")
	testAnnotationProcessor("org.projectlombok:lombok")


	// ========================
	// DEVELOPMENT ONLY
	// ========================

	developmentOnly("org.springframework.boot:spring-boot-devtools")
	developmentOnly("org.springframework.boot:spring-boot-docker-compose")


	// ========================
	// TEST
	// ========================

	testImplementation("org.springframework.boot:spring-boot-starter-test")

	testImplementation("org.springframework.boot:spring-boot-testcontainers")
	testImplementation("org.testcontainers:junit-jupiter")
	testImplementation("org.testcontainers:mongodb")

	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
	useJUnitPlatform()
}

jacoco {
	toolVersion = "0.8.12"
}

val jacocoExcludes = listOf(
	"**/adapter/web/dto/**",
	"**/adapter/persistence/document/**",
	"com/wastecoder/partners/PartnersApiApplication.class"
)

tasks.test {
	exclude("**/*IntegrationTest.class")
	finalizedBy(tasks.jacocoTestReport)
}

val integrationTest by tasks.registering(Test::class) {
	description = "Runs integration tests (Testcontainers MongoDB)."
	group = "verification"
	include("**/*IntegrationTest.class")
	shouldRunAfter(tasks.test)
	finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
	reports {
		xml.required.set(true)
		html.required.set(true)
	}
	executionData.setFrom(
		fileTree(layout.buildDirectory.dir("jacoco")) { include("*.exec") }
	)
	classDirectories.setFrom(
		files(classDirectories.files.map {
			fileTree(it) { exclude(jacocoExcludes) }
		})
	)
}

tasks.jacocoTestCoverageVerification {
	dependsOn(tasks.test, integrationTest)
	executionData.setFrom(
		fileTree(layout.buildDirectory.dir("jacoco")) { include("*.exec") }
	)
	classDirectories.setFrom(
		files(classDirectories.files.map {
			fileTree(it) { exclude(jacocoExcludes) }
		})
	)
	violationRules {
		rule {
			element = "BUNDLE"
			limit {
				counter = "LINE"
				minimum = "0.85".toBigDecimal()
			}
			limit {
				counter = "BRANCH"
				minimum = "0.75".toBigDecimal()
			}
		}
	}
}

tasks.check { dependsOn(tasks.jacocoTestCoverageVerification) }

pitest {
	pitestVersion.set("1.17.4")
	junit5PluginVersion.set("1.2.1")

	targetClasses.set(setOf(
		"com.wastecoder.partners.application.*",
		"com.wastecoder.partners.adapter.web.*Controller"
	))

	targetTests.set(setOf(
		"com.wastecoder.partners.application.*Test",
		"com.wastecoder.partners.adapter.web.*ControllerTest"
	))

	mutators.set(setOf("STRONGER"))

	timestampedReports.set(false)
	outputFormats.set(setOf("HTML", "XML"))

	mutationThreshold.set(80)
	coverageThreshold.set(80)

	failWhenNoMutations.set(false)
	verbose.set(false)
}

tasks.named("pitest") {
	dependsOn(tasks.test)
}

apply(from = "gradle/test-summary.gradle.kts")
