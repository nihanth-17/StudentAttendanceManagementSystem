# 📚 Student Attendance Management System

A console-based Java application designed for a class teacher to record and manage student attendance for a 5-day teaching week. 

## ✨ Features

- **Role-Based Access:** Separate menus for the Teacher (admin) and Students.
- **Student Registration:** Validates names, departments, and ensures unique roll numbers.
- **Attendance Tracking:** Allows the teacher to mark or correct attendance (Present, Absent, or Not Marked) for Monday through Friday.
- **Percentage Calculation:** Dynamically calculates attendance percentages based *only* on marked days (ignoring unmarked days to prevent misleading totals).
- **Class Reports:** Generates a class-wide summary report showing total present/absent entries and individual student percentages.
- **Data Persistence:** Automatically saves and loads records using text files (`data/students.txt`, `data/report.txt`).

## 🛠️ Core Java Skills Demonstrated

- **OOP:** Abstract classes (`User`), inheritance (`Teacher`, `Student`), encapsulation (private fields with defensive array cloning), and polymorphism (`showProfile()`).
- **Arrays:** Uses `int[5]` to store the 5-day attendance record for each student.
- **Collections:** `ArrayList` for dynamic student storage and `HashSet` for enforcing unique roll numbers.
- **File I/O:** Reading/writing UTF-8 text files using Java NIO (`Files.newBufferedReader`), with atomic saves (`Files.move`) to prevent data corruption.
- **String Manipulation:** Parsing comma-separated strings into integer arrays.

## 🚀 How to Run

### Prerequisites
- **Java Development Kit (JDK):** JDK 21 or higher.
- **IDE:** IntelliJ IDEA, Eclipse, or VS Code.

### Steps
1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/StudentAttendanceManagementSystem.git
