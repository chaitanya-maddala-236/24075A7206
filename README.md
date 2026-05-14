# Expense Tracker

A JSP, servlet, and SQLite expense tracker that runs as a Maven WAR on Tomcat.

## Features

- Add expenses with date, category, description, and amount
- View total spending and transaction count
- Review recent expenses in a responsive dashboard
- Delete expenses with confirmation
- SQLite-backed persistence with automatic table creation

## Requirements

- Java 11 or later
- Maven 3.8+
- Tomcat 9.x recommended for the `javax.servlet` APIs used here

## Run locally

1. Build the WAR:
   ```bash
   mvn clean package
   ```
2. Deploy `target/expense-tracker.war` to Tomcat.
3. Open the app in your browser at the deployed context path.

## Maven note

Use `mvn clean package` for this project. `mvn clean build` fails because `build` is not a Maven lifecycle phase.

## Database location

By default the app stores data in:

- Windows: `%USERPROFILE%\\expense-tracker\\expenses.db`

You can override the path with the JVM system property:

```bash
-Dexpense.db.path=C:\path\to\expenses.db
```

## Notes

- If you prefer Tomcat 10, the project should be migrated from `javax.*` to `jakarta.*` first.
- The database table is created automatically on first use.
