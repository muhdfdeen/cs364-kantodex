# KantoDex

CS 364 group project in collaboration with [@nkrishcs](https://github.com/nkrishcs) and [@henriquerovina](https://github.com/henriquerovina).

## Running

Ensure you have Java 21 configured, copy `src/main/resources/database.properties.example` to `src/main/resources/database.properties` with your credentials, and run:

```bash
./gradlew run
```

To build a standalone JAR instead:

```bash
./gradlew build
```

Then run the JAR with:

```bash
java -jar build/libs/cs364-kantodex.jar
```
