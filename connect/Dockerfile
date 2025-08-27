
FROM confluentinc/cp-kafka-connect:7.2.15

# Install JDBC Sink connector
RUN confluent-hub install --no-prompt confluentinc/kafka-connect-jdbc:10.8.4

# Add PostgreSQL JDBC driver
ADD https://repo1.maven.org/maven2/org/postgresql/postgresql/42.7.7/postgresql-42.7.7.jar /usr/share/confluent-hub-components/confluentinc-kafka-connect-jdbc/lib/
