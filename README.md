# 🎓 University Management System (Java)

> A modular, object-oriented university administration system built with Core Java.

![Java](https://img.shields.io/badge/Java-11%2B-orange) ![Interface](https://img.shields.io/badge/Interface-CLI-blue) ![Storage](https://img.shields.io/badge/Storage-CSV-green) ![Dependencies](https://img.shields.io/badge/Dependencies-None-purple)

---

## 🔄 Workflow

Launch Application  
↓  
Load Existing CSV Records  
↓  
Display Main Menu  
↓  
Select Management Operation  
↓  
Validate User Input & Business Rules  
↓  
Process Records through Service Layer  
↓  
Save Changes to CSV Files  
↓  
Display Results & Reports

---

## 📌 Project Overview

The **University Management System** is a console-based Java application designed to simplify academic administration. It manages departments, students, faculty, courses, enrollments and grades through a unified menu-driven interface.

The system uses a layered architecture, object-oriented programming and persistent CSV storage. No external libraries or build tools are required.

## 🧠 Problem Statement

Managing university records manually can lead to duplicate entries, inconsistent records and difficulties tracking academic performance. This project addresses these challenges through:

- Centralized academic record management
- Automated validation and unique identifiers
- Course enrollment and capacity management
- Credit-weighted GPA calculation
- Persistent data storage and academic reporting

---

## 📂 Project Structure

```text
University-Management-System/
├── src/com/university/
│   ├── Main.java
│   ├── AppContext.java
│   ├── SampleData.java
│   ├── model/
│   ├── repository/
│   ├── service/
│   ├── ui/
│   ├── exception/
│   └── util/
├── test/com/university/
│   └── SmokeTest.java
├── scripts/
│   ├── build.sh
│   ├── run.sh
│   ├── test.sh
│   ├── build.bat
│   └── run.bat
├── data/                     # CSV storage
└── README.md
```

## 🧩 Project Components

### 🏢 Department Management
- Add, list, update and delete departments.
- Prevent deletion when dependent students, faculty or courses exist.

### 👨‍🎓 Student Management
- Register students with automatically generated IDs (`S0001`, `S0002`, ...).
- Search, view, list, update and delete student records.
- Validate email addresses and prevent duplicates.
- Remove associated enrollments when a student is deleted.

### 👨‍🏫 Faculty Management
- Register faculty with automatically generated IDs (`F0001`, `F0002`, ...).
- View faculty records and courses taught.
- Remove faculty and unassign their courses.

### 📚 Course Management
- Create and list courses, filter by department and assign faculty.
- Modify course capacity and delete courses.

### 📝 Enrollment & Grade Management
- Enroll or drop students from courses.
- Prevent duplicate enrollments and enforce course capacity.
- Record marks between 0 and 100.
- Generate transcripts, GPA and course rosters.

### 📊 Reports & Analytics
- University-wide summary counts.
- Top-performing students by GPA.
- Course occupancy and department-wise student counts.

---

## 🏗️ System Architecture

```mermaid
flowchart TD
    A[User] --> B[Console UI]
    B --> C[Service Layer]
    C --> D[Repository Layer]
    D --> E[(CSV File Storage)]
```

| Layer | Responsibility |
|---|---|
| UI | ConsoleUI, InputHelper and TablePrinter |
| Service | Business rules and validation |
| Repository | Generic CSV persistence and entity repositories |
| Model | Person, Student, Faculty, Department, Course, Enrollment and Grade |
| Exception | Custom domain and storage errors |
| Utility | CsvUtil, Validator and IdGenerator |

`AppContext` wires the application components together. The UI delegates business logic to services.

## 💡 OOP Concepts Implemented

| Concept | Implementation |
|---|---|
| Abstraction | `Repository<T>`, `Identifiable`, abstract `Person` |
| Inheritance | Student and Faculty extend Person |
| Polymorphism | Concrete repositories extend FileRepository |
| Encapsulation | Private fields and accessors |
| Generics | Reusable `FileRepository<T>` persistence engine |
| Exception Handling | Custom UniversityException hierarchy |

---

## 🛠️ Tech Stack

### 💻 Programming Language
- Java (JDK 11 or newer)

### ⚙️ Core Technologies
- Object-Oriented Programming
- Java Collections, generics and file handling
- Custom exception handling
- CSV-based persistent storage

### 🖥️ Interface & Execution
- Command Line Interface (CLI)
- Shell scripts for macOS/Linux
- Batch scripts for Windows
- VS Code with Java support (optional)

## 💾 Data Storage

| File | Contents |
|---|---|
| `departments.csv` | Department records |
| `students.csv` | Student records |
| `faculty.csv` | Faculty records |
| `courses.csv` | Course records |
| `enrollments.csv` | Enrollment and grade records |

Records are loaded at startup and saved after every change. Temporary-file writes reduce the risk of incomplete file updates. Failed writes roll back the corresponding in-memory change. Special characters are escaped, and corrupt lines are reported with their file name and line number.

## 🎯 Grading System

| Marks | Grade | Grade Points |
|---|---|---|
| 90–100 | A | 4.0 |
| 80–89 | B | 3.0 |
| 70–79 | C | 2.0 |
| 60–69 | D | 1.0 |
| Below 60 | F | 0.0 |

**GPA = Σ(Course Credits × Grade Points) / Σ(Course Credits)**

GPA is calculated over graded courses only. The grading scale can be modified in `model/Grade.java`.

---

## 🚀 Installation & Execution

Install JDK 11 or newer and open a terminal in the project root.

```bash
javac -version
```

### macOS / Linux

```bash
./scripts/build.sh
./scripts/run.sh
```

### Windows

```bat
scripts\build.bat
scripts\run.bat
```

### Manual compilation (macOS / Linux)

```bash
mkdir -p out
javac -d out $(find src test -name '*.java')
java -cp out com.university.Main
```

### Custom data directory

```bash
./scripts/run.sh /some/dir
```

**Quick start:** Select **7. Load sample data** from the main menu to explore the application.

## 🧪 Testing

```bash
./scripts/test.sh
```

The dependency-free `SmokeTest.java` contains 19 checks, reported as passing in the project summary.

## 🔮 Future Enhancements

- [ ] JDBC-based database integration
- [ ] Graphical or web-based user interface
- [ ] Attendance and examination management
- [ ] Fee management module
- [ ] CSV import functionality

---

## 👤 Author

**Harshit Kumar Rai**  
Java | HTML5, CSS3 | AI & ML Enthusiast

## ⭐ Acknowledgement

Thanks to the Java ecosystem and its documentation for supporting the development of this project.

## 🚀 Connect With Me

- [LinkedIn](https://www.linkedin.com/in/harshit-kumar-rai-7b292b321)
- [GitHub](https://github.com/Harshit-Kr-Rai)

---

⭐ Thanks for checking out this project! If you find it useful, consider giving the repository a star.
