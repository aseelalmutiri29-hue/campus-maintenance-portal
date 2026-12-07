# Campus Maintenance Request System

A web application that allows students to report campus maintenance
problems and track their requests. Administrators can review requests,
update their status and add maintenance notes.

## Technologies

- Java 17
- Spring Boot
- MySQL
- Thymeleaf
- HTML, CSS and Bootstrap
- Maven

## Main Features

- Student registration and login
- Submit, edit and cancel maintenance requests
- Track request status
- Administrator dashboard
- Search and filter requests
- REST API

## Database

Database name: `campus_maintenance`

Run the following files in MySQL Workbench:

- `sql/create_campus_tables.sql`
- `sql/insert_demo_records.sql`

The database contains three tables: users, categories and
maintenance_requests.

## Running the Project

1. Import the project into Eclipse as an Existing Maven Project.
2. Set the MySQL connection using DB_USER, DB_PASSWORD and
   DB_URL (if needed).
3. Run `CampusMaintenanceApplication.java`.
4. Open http://localhost:8080/login

## Admin Account

- Email: admin@gmail.com
- Password: 123456

This account is for local testing only.
Students can create their accounts from the registration page.

## REST API

- GET `/api/requests`
- GET `/api/requests/{id}`

## Testing

The project includes unit, integration, validation and Selenium tests.

Maven Build Goals:

```text
clean test -DbrowserTest=true -Dwebdriver.chrome.driver=C:/selenium/chromedriver.exe
```

The tests use an H2 database.

## Team Members

- Aseel Mamdoh Almutiri
- Rama Bandar Alqurashi
- Yara Abdulaali
- Manaya Shuaibi

## Course

CS3809 - Software Implementation Systems
