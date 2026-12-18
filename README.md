# School Management System

A desktop-based School Management System built with **Java 17**, **Swing**, **JDBC**, **SQLite**, and **Maven**. It is organized as a beginner-readable university semester project and demonstrates the main Object-Oriented Programming concepts in working code.

## Features

### Dashboard
- Live counts for students, teachers, and courses.
- Quick navigation to every module.
- People directory showing `Student` and `Teacher` profiles through the abstract `Person` type.

### Student Management
- Add, view, update, and delete student records.
- Search by roll number, student name, or class.
- Fields: roll number, name, class/grade, phone, email, and address.

### Teacher Management
- Add, view, update, and delete teacher records.
- Search by employee code, teacher name, or specialization.
- Fields: employee code, name, specialization, phone, and email.

### Course Management
- Add, view, update, and delete courses.
- Assign an existing teacher to a course or leave it unassigned.
- Search by course code, course name, or assigned teacher.

### Attendance Management
- Record Present or Absent attendance for a student and course.
- Select the attendance date using `YYYY-MM-DD` format.
- View, search, edit, and delete attendance records.
- The same student/course/date combination cannot be entered twice.

### Marks and Results
- Add, view, update, and delete exam marks.
- Validate that obtained marks are between zero and total marks.
- Calculate the percentage for each exam record.
- Open **Result Summary** to see accumulated obtained marks, total marks, and percentage grouped by student and course.

## OOP concepts used in the source code

| OOP concept | Actual implementation |
|---|---|
| Encapsulation | Model fields are `private`; access is provided through public getters and setters. See `Person`, `Student`, `Teacher`, `Course`, and other model classes. |
| Inheritance | `Student` and `Teacher` extend the abstract parent class `Person`. |
| Abstraction | `Person` is abstract and declares the abstract method `getRole()`. Its subclasses must provide their own implementation. |
| Polymorphism | `PeopleService` stores both `Student` and `Teacher` objects in a `List<Person>` and calls `getProfileSummary()`. The overridden method for each real object is selected at runtime. The dashboard displays the result. |
| Association | `Course` has an associated `Teacher`; `Enrollment` links a `Student` and a `Course`; attendance and marks records also refer to both a student and a course. These relationships are also enforced by SQLite foreign keys. |

## Technology

- Java 17
- Java Swing (desktop GUI)
- SQLite database
- SQLite JDBC driver (`org.xerial:sqlite-jdbc`)
- Maven

No paid APIs, online services, or non-Java application code are used.

## Database structure

The application automatically creates its database directory and tables on the first launch. The database is stored outside the project folder so it is not accidentally uploaded to GitHub.

| Table | Purpose | Main relationships |
|---|---|---|
| `students` | Student personal and class information | Parent records for attendance, marks, and enrollments |
| `teachers` | Teacher and employee information | Referenced by courses |
| `courses` | Course code, name, description | Optional `teacher_id` references `teachers.id` |
| `enrollments` | Student-course association | Composite primary key of `student_id` and `course_id` |
| `attendance` | Daily attendance | References one student and one course; unique per student/course/date |
| `marks` | Exam marks | References one student and one course; unique per student/course/exam |

Attendance and marks entry automatically creates the corresponding student-course enrollment. Deleting a student or course removes dependent attendance, marks, and enrollment rows. Deleting a teacher leaves the course in place and clears its teacher assignment.

**Database file location**

- Windows: `%USERPROFILE%\.school-management-system\school_management.db`
- Linux/macOS: `~/.school-management-system/school_management.db`

## Requirements before running

1. Install a 64-bit Java Development Kit (JDK) 17 or later.
2. Install Apache Maven 3.8 or later.
3. Use a computer with a graphical desktop because this is a Swing application.
4. The first Maven build needs access to Maven Central to download the SQLite JDBC and Maven build dependencies.

Check the installed tools:

```bash
java -version
mvn -version
```

## Run the application

Open a terminal in the folder containing `pom.xml`, then run:

```bash
mvn clean package
java -jar target/school-management-system-1.0.0.jar
```

The first command compiles the source and creates an executable JAR that includes the SQLite JDBC dependency. The second command launches the desktop application.

### Windows

```powershell
mvn clean package
java -jar target\school-management-system-1.0.0.jar
```

### Run from an IDE

**IntelliJ IDEA**
1. Choose **File → Open** and select this project folder (the folder containing `pom.xml`).
2. Allow IntelliJ to import the Maven project and resolve dependencies.
3. Set the project SDK to Java 17 or later.
4. Open `src/main/java/com/schoolmanagement/Main.java`.
5. Run the `main` method.

**NetBeans**
1. Choose **File → Open Project** and select the project folder.
2. Wait for Maven dependencies to resolve.
3. Set the project JDK to Java 17 or later.
4. Run the project. The main class is `com.schoolmanagement.Main`.

**VS Code**
1. Install the Java Extension Pack.
2. Open the project folder.
3. Allow the Java and Maven extensions to import the project.
4. Open `Main.java` and run its `main` method, or use the Maven command shown above.

## Project structure

```text
SchoolManagementSystem/
├── pom.xml
├── README.md
├── .gitignore
├── run.sh
├── run.bat
└── src/
    └── main/
        └── java/
            └── com/schoolmanagement/
                ├── Main.java
                ├── database/
                │   ├── Database.java
                │   └── DatabaseException.java
                ├── model/
                │   ├── Person.java
                │   ├── Student.java
                │   ├── Teacher.java
                │   ├── Course.java
                │   ├── Enrollment.java
                │   ├── AttendanceRecord.java
                │   ├── MarksRecord.java
                │   └── StudentResult.java
                ├── dao/
                │   ├── StudentDAO.java
                │   ├── TeacherDAO.java
                │   ├── CourseDAO.java
                │   ├── AttendanceDAO.java
                │   ├── MarksDAO.java
                │   ├── EnrollmentDAO.java
                │   └── DashboardDAO.java
                ├── service/
                │   ├── Validation.java
                │   ├── StudentService.java
                │   ├── TeacherService.java
                │   ├── CourseService.java
                │   ├── AttendanceService.java
                │   ├── MarksService.java
                │   ├── DashboardService.java
                │   └── PeopleService.java
                └── gui/
                    ├── MainFrame.java
                    ├── components/
                    │   ├── ComboItem.java
                    │   ├── CrudPanel.java
                    │   └── UiTheme.java
                    ├── dialogs/
                    │   ├── FormUtils.java
                    │   ├── StudentFormDialog.java
                    │   ├── TeacherFormDialog.java
                    │   ├── CourseFormDialog.java
                    │   ├── AttendanceFormDialog.java
                    │   └── MarksFormDialog.java
                    └── panels/
                        ├── DashboardPanel.java
                        ├── StudentsPanel.java
                        ├── TeachersPanel.java
                        ├── CoursesPanel.java
                        ├── AttendancePanel.java
                        └── MarksPanel.java
```

## Build verification note

The complete Java source tree has been compiled in Java 17 compatibility mode (`javac --release 17`). The SQLite schema and its key relationships (table creation, attendance/marks joins, result aggregation, teacher `SET NULL`, and student/course dependent-row cascades) were also exercised with SQLite. A full Maven package and live Swing/JDBC launch could not be run in the generation environment because Maven was not installed and outbound network access was unavailable to retrieve the JDBC dependency. Run the Maven commands above on a computer with Maven and internet access for the first dependency download.

## Input validation and data safety

- Required fields are checked in the service layer.
- Optional email values are checked when provided.
- Numeric marks must be valid; total marks must be greater than zero; obtained marks cannot exceed the total.
- Attendance dates must be valid ISO dates (`YYYY-MM-DD`).
- Duplicate roll numbers, employee codes, course codes, attendance dates, and exam records are rejected by SQLite constraints.
- SQL statements use prepared statements.
- Database connections and statements are closed with try-with-resources.
- SQLite foreign-key enforcement is enabled for every connection.

## GitHub upload

Upload the complete `SchoolManagementSystem` project folder. Do not upload the generated `target/` folder or the local database file. Both are ignored by `.gitignore`.

Suggested GitHub description:

> A Java 17 desktop School Management System built with Swing, SQLite, JDBC, and Maven. Includes student, teacher, course, attendance, and marks management with OOP concepts.

## Screenshots

Screenshots are not bundled because a graphical desktop session was not available in the build environment. Run the application on your computer to capture genuine screenshots of the dashboard and modules.
