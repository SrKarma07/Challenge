plugins {
	id("org.springframework.boot") version "3.3.2"
	id("io.spring.dependency-management") version "1.1.6"
	id("java")
	id("org.openapi.generator") version "7.6.0"
}

java { toolchain { languageVersion.set(JavaLanguageVersion.of(17)) } }

repositories { mavenCentral() }

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-webflux")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-data-r2dbc")

	runtimeOnly("org.postgresql:postgresql:42.7.4")
	runtimeOnly("org.postgresql:r2dbc-postgresql:1.0.5.RELEASE")

	// MapStruct + Lombok
	implementation("org.mapstruct:mapstruct:1.6.2")
	annotationProcessor("org.mapstruct:mapstruct-processor:1.6.2")
	compileOnly("org.projectlombok:lombok:1.18.34")
	annotationProcessor("org.projectlombok:lombok:1.18.34")

	// OpenAPI (server interfaces)
	implementation("org.springdoc:springdoc-openapi-starter-webflux-ui:2.6.0")
	implementation("org.openapitools:jackson-databind-nullable:0.2.6")

	// Test
	testImplementation("org.springframework.boot:spring-boot-starter-test") {
		exclude(group = "org.junit.vintage")
	}
	testImplementation("io.projectreactor:reactor-test")
	testImplementation("org.testcontainers:junit-jupiter:1.20.1")
	testImplementation("org.testcontainers:postgresql:1.20.1")
	testImplementation("org.testcontainers:r2dbc:1.20.1")
	compileOnly("org.projectlombok:lombok-mapstruct-binding:0.2.0")
	annotationProcessor("org.projectlombok:lombok-mapstruct-binding:0.2.0")
}

tasks.test { useJUnitPlatform() }

openApiGenerate {
	generatorName.set("spring")
	inputSpec.set("$projectDir/src/main/resources/customer-openapi.yaml")
	outputDir.set("$buildDir/generated")
	apiPackage.set("com.customer.infraestructure.input.adapter.rest.api")
	modelPackage.set("com.customer.infraestructure.input.adapter.rest.dto")
	configOptions.set(
		mapOf(
			"interfaceOnly" to "true",
			"useSpringBoot3" to "true",
			"useJakartaEe" to "true",
			"reactive" to "true",
			"dateLibrary" to "java8",
			"openApiNullable" to "false"
		)
	)
}

sourceSets {
	main {
		java.srcDirs("src/main/java", "$buildDir/generated/src/main/java")
	}
}

// Asegura que genere antes de compilar
tasks.compileJava { dependsOn(tasks.openApiGenerate) }
tasks.clean { doFirst { delete("$buildDir/generated") } }

tasks.test { useJUnitPlatform() }