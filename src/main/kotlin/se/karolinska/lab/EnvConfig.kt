package se.karolinska.lab

data class Args(
    val csvPath: String,
    val bootstrap: String,
    val schemaRegistry: String,
    val topic: String
) {
    constructor(argv: Array<String>) : this(
        csvPath        = argv.getOrElse(argv.indexOfFirst { it == "--csv" } + 1) { "src/main/resources/input.csv" },
        bootstrap      = argv.getOrElse(argv.indexOfFirst { it == "--bootstrap" } + 1) { "localhost:29092" },
        schemaRegistry = argv.getOrElse(argv.indexOfFirst { it == "--schema" } + 1) { "http://localhost:8081" },
        topic          = argv.getOrElse(argv.indexOfFirst { it == "--topic" } + 1) { "new_lab_results" }
    )
}