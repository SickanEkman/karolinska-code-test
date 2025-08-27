package se.karolinska.lab

val schemaJson = """
  {
    "type":"record",
    "name":"LabResult",
    "namespace":"se.karolinska.lab",
    "fields":[
      {"name":"patientId","type":"string"},
      {"name":"documentType","type":"string"},
      {"name":"version","type":"int"},
      {"name":"savedAt","type":{"type":"long","logicalType":"timestamp-millis"}}
    ]
  }
""".trimIndent()