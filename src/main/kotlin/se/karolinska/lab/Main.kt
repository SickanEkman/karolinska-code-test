package se.karolinska.lab

import org.apache.kafka.clients.admin.AdminClient
import org.apache.kafka.clients.admin.NewTopic
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.common.serialization.StringSerializer

import io.confluent.kafka.serializers.AbstractKafkaSchemaSerDeConfig
import io.confluent.kafka.serializers.KafkaAvroSerializer

import org.apache.avro.Schema
import org.apache.avro.generic.GenericRecord
import org.apache.avro.generic.GenericRecordBuilder

import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser

import org.apache.commons.csv.CSVRecord

import java.io.File
import java.nio.charset.StandardCharsets
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Properties
import java.util.UUID
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    // get environment variables
    val runConfig = Args(args)
    val csvPath = runConfig.csvPath
    val bootstrap = runConfig.bootstrap
    val schemaRegistry = runConfig.schemaRegistry
    val topic = runConfig.topic

    val kafkaProps = Properties().apply {
        put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap)
        put(ProducerConfig.ACKS_CONFIG, "all")
        put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer::class.java.name)
        put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, KafkaAvroSerializer::class.java.name)
        put(AbstractKafkaSchemaSerDeConfig.SCHEMA_REGISTRY_URL_CONFIG, schemaRegistry)
    }

    KafkaProducer<String, GenericRecord>(kafkaProps).use { producer ->
        // read input file
        val file = File(csvPath)
        if (!file.exists()) {
            System.err.println("CSV not found: $csvPath")
            exitProcess(2)
        }

        //create CSV parser
        val csv = CSVParser.parse(
            file,
            StandardCharsets.UTF_8,
            CSVFormat.DEFAULT
                .builder()
                .setDelimiter(";")
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .get()
        )
        val avroSchema = Schema.Parser().parse(schemaJson)

        ensureTopicExists(topic, bootstrap)

        // send lab results to Kafka
        var count = 0
        for (row in csv) {
            sendToKafka(row, avroSchema, topic, producer)
            count++
        }
        producer.flush()
        println("Published $count records to $topic")
    }
}

private fun sendToKafka(
    row: CSVRecord, avroSchema: Schema, topic: String, producer: KafkaProducer<String, GenericRecord>
) {
    val pnr = row.get("Personnummer")
    val doctype = row.get("Dokumenttyp")
    val versionStr = row.get("Version")
    val savedStr = row.get("Sparad tidsstämpel")

    val versionEpochSeconds = toEpoch(versionStr).toInt()
    val savedMillis = toEpoch(savedStr)

    val record: GenericRecord =
        GenericRecordBuilder(avroSchema)
            .set("patientId", UUID.randomUUID().toString())
            .set("documentType", doctype)
            .set("version", versionEpochSeconds)
            .set("savedAt", savedMillis)
            .build()

    val pr = ProducerRecord<String, GenericRecord>(topic, pnr, record)
    producer.send(pr).get()
}

private fun toEpoch(savedStr: String): Long {
    val formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")

    val millis = LocalDateTime.parse(savedStr, formatter).toInstant(ZoneOffset.UTC).toEpochMilli()
    return millis
}

private fun ensureTopicExists(topic: String, bootstrap: String) {
    AdminClient.create(Properties().apply {
        put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap)
    }).use { admin ->
        val existing = admin.listTopics().names().get()
        if (!existing.contains(topic)) {
            admin.createTopics(listOf(NewTopic(topic, 1, 1))).all().get()
            println("Created topic: $topic")
        }
    }
}
