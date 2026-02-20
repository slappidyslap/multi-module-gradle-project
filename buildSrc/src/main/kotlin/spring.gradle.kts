package buildsrc.convention

plugins {
    java
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

configurations {
	compileOnly {
		extendsFrom(configurations.annotationProcessor.get())
	}
}

repositories {
	mavenCentral()
}
