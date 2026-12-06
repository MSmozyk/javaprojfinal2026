# Gaming Backlog & Game Tracker

**Student:** Matt Smol

## Project description

A JavaFX desktop application for managing a personal video game collection and backlog. Users can track games they own or want to play, record their progress and game details, and store information locally in an SQLite database.

## Features

- Add, view, update and delete games (CRUD).
- Track status: Not Started, Completed or Dropped.
- Record platform, optional rating (0–10), hours played and personal notes.
- Search by title, filter by platform or status, and sort table columns.
- View total games, status counts, hours played and completion rate.
- Validate required fields and numeric input; confirm before deleting games.
- Automatically save game data to a local SQLite database.

## Technologies

Java 21, JavaFX, SQLite, JDBC, Maven and IntelliJ IDEA.

## Requirements

- Java Development Kit (JDK) 21
- Apache Maven 3.9+ or an IDE with Maven support (such as IntelliJ IDEA)
- Internet access for the first dependency download

## Compile and run

1. Download or clone the repository and open the folder containing `pom.xml`.
2. Configure JDK 21 and load the Maven project in your IDE, or open a terminal in the project folder.
3. Compile and run using:

```bash
mvn clean compile
mvn javafx:run
```

In IntelliJ, open the Maven tool window and run the goal `clean javafx:run` instead if Maven is not installed separately.

The application automatically creates `games.db` in its working directory. No database server is required. Use the same working directory each time to retain your saved games.

## Using the application

1. Enter a title, select a platform and status, and optionally enter a rating and notes. Hours starts at zero.
2. Select **Add Game** to save a new entry.
3. Select a table row to load its details, edit the fields, and select **Update Game** to save changes.
4. Select **Delete Game** to remove a selected entry after confirmation. **Clear Form** resets the fields.
5. Use the search field, platform and status dropdowns, or column headers to find and sort games. **Reset Filters** restores the full list.

Statistics cover the entire collection, regardless of filters. Ratings and hours accept decimals; blank ratings appear as Unrated. Duplicate titles are allowed for different platforms (and are not otherwise restricted).

## Project structure

```text
 gaming-backlog/
 ├── pom.xml
 ├── README.md
 ├── .gitignore
 └── src/main/java/com/gametracker/
     ├── Main.java       # JavaFX UI and application logic
     ├── Game.java       # Game model
     └── Database.java   # SQLite database and CRUD operations
```

## References

- [OpenJFX documentation](https://openjfx.io/openjfx-docs/)
- [SQLite JDBC](https://github.com/xerial/sqlite-jdbc)

## AI assistance

ChatGPT assisted with the starter source code, setup troubleshooting and documentation.
