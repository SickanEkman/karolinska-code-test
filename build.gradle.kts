
plugins {
  kotlin("jvm") version "2.2.10"
  application
}

repositories {
  mavenCentral()
  maven { url = uri("https://packages.confluent.io/maven/") }
}

dependencies {
  implementation("org.apache.kafka:kafka-clients:4.0.0")
  implementation("io.confluent:kafka-avro-serializer:8.0.0")
  implementation("org.apache.avro:avro:1.12.0")
  implementation("org.apache.commons:commons-csv:1.14.1")
  implementation("com.fasterxml.uuid:java-uuid-generator:5.1.0")
  implementation("org.slf4j:slf4j-simple:2.0.13")
}

application {
  mainClass.set("se.karolinska.lab.MainKt")
}

kotlin {
  jvmToolchain(21)
}
