# EquipEase — Equipment Lending Management System

A console-based Java project for managing college equipment lending.

## Requirements
- JDK 17 or later
- No database, SQL, JDBC, HTML, CSS, XML, GUI, or external frameworks

## Features
- Student registration and login
- First-time admin account setup
- Password hashing using Java's built-in PBKDF2 support
- Equipment inventory and search
- Student equipment requests
- Admin approval/rejection and equipment issue
- Return recording and overdue-loan tracking
- Persistent storage using Java object serialization

## Run in VS Code / terminal
Open a terminal in the `EquipEase` folder and run:

```bash
javac -d out src/*.java
java -cp out Main
```

On Windows PowerShell, the same commands work if the JDK `bin` folder is on PATH.

## First run
1. Run the program.
2. Choose `4` to create the first admin account.
3. Choose `1` to register a student account.
4. Choose `3` to log in as admin and add equipment.
5. Choose `2` to log in as a student and request equipment.
6. Choose `3` to log in as admin and approve and issue the request.
7. Record the return using the generated loan ID.

## Data storage
The program creates `data/equipease.dat` automatically. It stores the application data locally using Java serialization. Keep a backup of this file. Do not delete it unless you want to reset the project data.

## Important notes
- This is an academic console-project starter, not a production lending platform.
- Equipment issue duration is currently 7 days.
- Data is saved after successful changes.
- If the data file becomes corrupted, the application starts with empty data; keep backups.
