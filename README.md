
# Karolinska code test

Application that reads CSV, translates data to JSON and posts to Kafka topic, and exports from Kafka to PostgreSQL database

## Try it out 

### Prerequisites

- Docker + Docker Compose
- Java **JDK 21**
- Gradle 8+
- Optional: IntelliJ IDEA


### Alt. 1 -> Run with Docker and Gradle

```bash
    # Create and start docker containers
    docker compose up --detach --build
    
    # Run the application (read CSV, write to Kafka, save from kafka to db)
    ./gradlew run --args="--csv src/main/resources/input.csv --bootstrap localhost:29092 --schema http://localhost:8081 --topic new_lab_results"
    
    # Export data from kafka to db
    ./scripts/create-connector.sh
    
    # Verify new lab results
    ./scripts/query.sh
```

### Alt. 2 -> Run with Docker through IntelliJ

First, configure the project in IntelliJ:
- Make sure Project SDK = JDK 21
- Set Run configuration: 
   - **Main class**: `se.karolinska.lab.MainKt`
   - **Program arguments**:
       ```--csv src/main/resources/input.csv --bootstrap localhost:29092 --schema http://localhost:8081 --topic new_lab_results```

Then run the project:

1. Create and start docker containers
    ```bash
    docker compose up --detach --build
    ```
2. Run the application (read CSV, write to Kafka, save from kafka to db) with your fancy run Configuration ►
3. Export data from kafka to db
   ```bash
   ./scripts/create-connector.sh
    ```
4. Verify new lab results
    ```bash
    ./scripts/query.sh
    ```
---

### Tear down

```bash
  docker compose down
```

## TODO
* Add tests!
* Separate into classes, use Singletons when appropriate, create objects etc
* Add Kafka web console
* Configure for production like environment?