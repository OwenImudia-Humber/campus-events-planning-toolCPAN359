# Campus Events Planning Tool

## Local database and application setup

Install JDK 24, MySQL 8.0.16 or newer (8.4 LTS recommended), and a matching MySQL command-line client. The repository includes the Maven Wrapper.

On macOS with XAMPP MariaDB, use its bundled client (`/Applications/XAMPP/xamppfiles/bin/mysql` in place of `mysql` in the commands below) rather than a Homebrew MySQL 9.x client. MySQL 9.x no longer includes the `mysql_native_password` client plugin used by MariaDB 10.4. The schema collation is compatible with both MySQL and MariaDB.

1. As a local MySQL administrator, create a database and a dedicated application account. Replace the example password before running these statements.

   ```sql
   CREATE DATABASE campus_events CHARACTER SET utf8mb4;
   CREATE USER 'campus_app'@'localhost' IDENTIFIED BY '<your-local-password>';
   GRANT SELECT, INSERT, UPDATE, DELETE ON campus_events.* TO 'campus_app'@'localhost';
   ```

2. From the repository root, apply the schema as the administrator. Optionally load the sample data once into a fresh database.

   ```sh
   mysql -u root -p campus_events < database.sql
   mysql -u root -p campus_events < seed.sql
   ```

3. Set `DB_USER` and `DB_PASSWORD` in your shell or IDE run configuration. The default JDBC URL is `jdbc:mysql://localhost:3306/campus_events`. Set `DB_URL` if your host, port, or database differs. For Bash:

   ```bash
   export DB_USER=campus_app
   read -rs -p "MySQL password: " DB_PASSWORD
   echo
   export DB_PASSWORD
   ```

4. Run `./mvnw spring-boot:run` and open `http://localhost:8080/events`. On Windows use `mvnw.cmd` instead of `./mvnw` and set the same environment variables in your terminal or IDE.
5. Run `./mvnw clean verify` with the same database settings. The Spring Boot context test needs the initialized schema. Hibernate validates the tables at startup.

## Accounts and permissions

- Anyone can browse `/events` or create an account at `/register`. Sign in at `/login` and sign out using the button on the events page.
- Account registration assigns the `STUDENT` role. The `/registrations` route and its subpaths are reserved for students when the event registration workflow is integrated.
- `/manage-events` and its subpaths require the `ORGANIZER` role when the event management workflow is integrated. To make a local organizer, create an account with the registration form, run this update as the database administrator, then sign out and sign back in.

  ```sql
  UPDATE users SET role = 'ORGANIZER' WHERE email = 'your-email@example.test';
  ```

The sample accounts have random passwords. Use an account created through the form to try signing in.

## Event discovery and registration

The public `/events` page reads upcoming, non-cancelled events from the database and supports name search, category filtering, and an on-or-after date filter. Organizer accounts also have a link to `/manage-events`.

Students can register for an upcoming event with the Register button on `/events` and cancel with the Cancel registration button. Students can see all of their events at `/registrations` (My registrations). A student cannot register for a cancelled or past event or register twice for the same event, and can only cancel their own registrations.

## Event Management

Event organizers can access /manage-events after logging in.

Implemented features:
- Create, edit and cancel campus events.
- Prevent events from being scheduled in the past.
- Display success and validation messages.
- Save event information in MySQL.
- Restrict event management to the event owner.

### Database Update

The events table now includes an organizer_id column
to associate events with their creators.

For existing databases that do not have this column,
run the following SQL statement:

ALTER TABLE events
ADD COLUMN organizer_id BIGINT,
ADD CONSTRAINT fk_events_organizer
FOREIGN KEY (organizer_id) REFERENCES users(id);
