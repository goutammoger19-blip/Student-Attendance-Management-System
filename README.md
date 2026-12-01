# Student Attendance Management System

A Java Swing desktop micro-project with MySQL database connectivity.

## Features
- Admin login
- Dashboard with student and attendance summary
- Add, update, search and delete student records
- Mark Present / Absent attendance for a selected date
- Attendance history with date filtering
- Student-wise attendance percentage report
- Light professional interface

## Technology
- Java 17+
- Java Swing
- MySQL 8+
- JDBC (MySQL Connector/J)
- Maven

## 1. Install prerequisites
1. Install JDK 17 or newer.
2. Install VS Code and the **Extension Pack for Java**.
3. Install Apache Maven.
4. Install MySQL Server and (optionally) MySQL Workbench.

Verify in VS Code Terminal:
```bash
java -version
mvn -version
```

## 2. Create the database
1. Start MySQL Server.
2. Open MySQL Workbench and connect to your local server.
3. Open `database/schema.sql`.
4. Execute the entire script (lightning icon).
5. The script creates `student_attendance_db` and all required tables.

Alternatively:
```bash
mysql -u root -p < database/schema.sql
```

## 3. Configure database connection
Set these environment variables for the account that runs the application:
- `ATTENDANCE_DB_URL` (optional; defaults to the local `student_attendance_db` connection)
- `ATTENDANCE_DB_USER` (optional; defaults to `root`)
- `ATTENDANCE_DB_PASSWORD` (set to your MySQL password; leave unset if your account has no password)

Do not put database credentials in source files or commit them to Git.

## 4. Open and run in VS Code
1. Extract the ZIP.
2. In VS Code choose **File → Open Folder** and select `StudentAttendanceManagementSystem`.
3. Wait for Maven dependencies to download.
4. Open `Main.java` and click **Run**, or use the terminal:
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.college.attendance.Main"
```
If the exec command is unavailable, run:
```bash
mvn clean package
java -cp "target/classes;YOUR_MYSQL_CONNECTOR_JAR" com.college.attendance.Main
```
On Windows, the easiest method is to use the Java extension's Run button or Maven's `exec:java` after adding the Maven Exec Plugin. The project is also runnable with:
```bash
mvn clean package
```
Then use VS Code's Java Run action on `Main.java`.

## 5. Demo login
- Username: `admin`
- Password: `admin123`

The password is stored as a SHA-256 hash in the database. This is suitable for a classroom demonstration, not production authentication. For a real deployment, use a salted password-hashing algorithm such as BCrypt or Argon2 and add password-change/lockout controls.

## 6. Suggested demo sequence
1. Sign in with the demo administrator account.
2. Add two or three students using unique USNs.
3. Open **Mark Attendance**, choose today's date, and mark each student Present or Absent.
4. Open **Attendance History** and select a date to review entries.
5. Open **Reports** to view each student's attendance percentage.
6. Return to the Dashboard to show the summary.

## Notes / troubleshooting
- **Communications link failure:** confirm that MySQL Server is running and the port is 3306.
- **Access denied for user:** check `Database.java` username and password.
- **Unknown database:** execute `database/schema.sql`.
- **Duplicate USN:** every student must have a unique USN.
- **Duplicate attendance:** each student can have only one attendance entry per date. Marking again updates that day's status.
- **Maven dependency issue:** ensure internet access and run `mvn -U clean compile`.

## Project structure
```
StudentAttendanceManagementSystem/
├── pom.xml
├── README.md
├── database/
│   └── schema.sql
└── src/main/java/com/college/attendance/
    ├── Main.java
    ├── Database.java
    ├── AuthService.java
    └── DashboardFrame.java
```

## Academic project note
This is a working starter implementation for a Java micro-project. Test it with your own MySQL credentials and sample data before your demonstration. Add your college name, student details and guide details to the project report before submission.
