
#!/usr/bin/env bash
set -euo pipefail

curl -s -X PUT http://localhost:8083/connectors/jdbc-sink/config  -H 'Content-Type: application/json' -d '{
  "connector.class": "io.confluent.connect.jdbc.JdbcSinkConnector",
  "tasks.max": "1",
  "topics": "new_lab_results",
  "connection.url": "jdbc:postgresql://postgres:5432/labdb",
  "connection.user": "lab",
  "connection.password": "lab",
  "auto.create": "true",
  "auto.evolve": "true",
  "insert.mode": "upsert",
  "pk.mode": "record_value",
  "pk.fields": "patientId,documentType,version",
  "key.converter": "org.apache.kafka.connect.storage.StringConverter",
  "value.converter": "io.confluent.connect.avro.AvroConverter",
  "value.converter.schema.registry.url": "http://schema-registry:8081"
}'
echo
