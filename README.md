# Student Management System

A comprehensive Java-based Student Management System with authentication, CRUD operations, attendance tracking, and result management.

## Features

### Core Modules
- **Authentication Module**: Admin and Student login with role-based access
- **Student Management**: Add, update, delete, view, search, and filter students
- **Attendance Module**: Mark attendance, view records, calculate percentages
- **Marks/Results Module**: Add marks, calculate grades, view results, top performers
- **Dashboard**: Statistics overview with department-wise breakdown
- **Search & Filter**: Search by name, filter by department

### Technical Highlights
- Object-Oriented Programming (OOP) principles
- JDBC for MySQL database connectivity
- Exception handling throughout
- Collections Framework (ArrayList, HashMap)
- Modular software design
- Java Swing for GUI

## Tech Stack

- **Language**: Java
- **Database**: MySQL
- **JDBC Driver**: MySQL Connector/J
- **UI Framework**: Java Swing
- **Version Control**: Git/GitHub
- **IDE**: IntelliJ IDEA or VS Code

## Project Structure

```
Student-Management-System/
├── src/
│   ├── model/           # Data models (User, Student, Attendance, Marks)
│   ├── database/       # Database connection utility
│   ├── services/       # Business logic layer
│   ├── ui/            # Swing UI components
│   └── main/          # Main entry point
├── database_schema.sql # MySQL database schema
├── README.md          # This file
└── .gitignore         # Git ignore rules
```

## Prerequisites

- Java Development Kit (JDK) 8 or higher
- MySQL Server 5.7 or higher
- MySQL JDBC Driver (mysql-connector-java)
- Git

## Setup Instructions

### 1. Clone the Repository

```bash
git clone <repository-url>
cd Student-Management-System
```

### 2. Set Up MySQL Database

1. Start MySQL Server
2. Execute the database schema:

```bash
mysql -u root -p < database_schema.sql
```

Or run the SQL commands manually in MySQL Workbench or command line:

```sql
CREATE DATABASE student_management_system;
USE student_management_system;

-- Create tables (see database_schema.sql)
```

3. Update database credentials in `src/database/DatabaseConnection.java`:
   - URL: `jdbc:mysql://localhost:3306/student_management_system`
   - Username: Your MySQL username (default: root)
   - Password: Your MySQL password

### 3. Add MySQL JDBC Driver

Download the MySQL JDBC Driver and add it to your project:

**For IntelliJ IDEA:**
1. File → Project Structure → Modules → Dependencies
2. Click "+" → JARs or directories
3. Add `mysql-connector-java-x.x.x.jar`

**For VS Code:**
1. Create `lib` folder in project root
2. Add `mysql-connector-java-x.x.x.jar` to lib folder
3. Configure classpath in `.classpath` or use Maven

**Download Link:** https://dev.mysql.com/downloads/connector/j/

### 4. Compile and Run

**Using IntelliJ IDEA:**
1. Open the project
2. Right-click `src/main/Main.java`
3. Select "Run 'Main.main()'"

**Using Command Line:**

```bash
# Compile
javac -cp ".;lib/mysql-connector-java-x.x.x.jar" src/model/*.java src/database/*.java src/services/*.java src/ui/*.java src/main/*.java

# Run
java -cp ".;src;lib/mysql-connector-java-x.x.x.jar" main.Main
```

## Default Credentials

### Admin Account
- **Username**: admin
- **Password**: admin123

### Student Account
- **Username**: student1
- **Password**: student123

## Usage Guide

### Admin Features
1. **Login** with admin credentials
2. **Dashboard** shows system statistics
3. **Student Management**:
   - Add new students with user account creation
   - View all students in a table
   - Search students by name
   - Filter students by department
4. **Attendance**:
   - Mark attendance for any date
   - View attendance records with percentages
5. **Marks/Results**:
   - Add marks for students
   - View results with grades
   - See top performers

### Student Features
1. **Login** with student credentials
2. **Dashboard** shows personal statistics
3. View personal information (to be extended)

## Database Schema

### Tables
- **users**: User authentication (user_id, username, password, role)
- **students**: Student information (student_id, name, email, phone, department, semester, user_id)
- **attendance**: Attendance records (attendance_id, student_id, date, status)
- **marks**: Marks/grades (mark_id, student_id, subject, marks_obtained, total_marks, exam_date)

## Engineering Concepts Demonstrated

1. **OOP Concepts**: Classes, Objects, Encapsulation, Inheritance, Abstraction
2. **Exception Handling**: try-catch blocks for database and input errors
3. **JDBC Connectivity**: Connection management, PreparedStatements, ResultSets
4. **Collections Framework**: ArrayList for data storage, HashMap for statistics
5. **Modular Design**: Separation of concerns (Model, Service, UI layers)
6. **Singleton Pattern**: Database connection management

## Future Enhancements

- Password hashing (BCrypt)
- Session management
- Email notifications
- Export to CSV/PDF
- Dark mode UI
- Charts and graphs
- REST API version (Spring Boot)
- Mobile app integration

## Troubleshooting

### Database Connection Issues
- Ensure MySQL server is running
- Verify database credentials in `DatabaseConnection.java`
- Check if database `student_management_system` exists

### JDBC Driver Issues
- Ensure MySQL JDBC driver is in classpath
- Verify driver version compatibility with MySQL version

### Compilation Issues
- Ensure all source files are in correct package structure
- Check Java version compatibility (JDK 8+ required)

## Contributing

This is a portfolio project demonstrating Java development skills. Feel free to fork and enhance.

## License

This project is for educational purposes.

## Author

Developed as a portfolio project to demonstrate:
- Java application development
- Database integration with JDBC
- Object-oriented programming
- Software engineering best practices

## Contact

For questions or suggestions, please open an issue in the repository.
