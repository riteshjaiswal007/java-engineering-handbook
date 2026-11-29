# Library Management System (Plain Java)

A starter Java LLD project. No Maven or external dependencies required.

## Requirements
- JDK 17 or later
- IntelliJ IDEA or command-line Java compiler

## IntelliJ
1. Extract the ZIP.
2. Open the extracted `library-management-java` folder.
3. Set Project SDK to JDK 17 or later.
4. Open `src/com/example/library/Main.java` and run `Main`.

## Command line (run from project root)
```cmd
javac -d out src\com\example\library\enums\*.java src\com\example\library\model\*.java src\com\example\library\repository\*.java src\com\example\library\strategy\*.java src\com\example\library\service\*.java src\com\example\library\Main.java
java -cp out com.example.library.Main
```

## Included
- Book metadata and individual physical copies
- Members and loans
- In-memory repositories
- Catalog search by title and author
- Issue and return flow
- Strategy Pattern for fine calculation

## Educational limitations
This is an interview starter, not a production library system. Loan persistence, reservations/notifications, transaction rollback, member borrowing limits, and database-level concurrency control are not implemented yet.
