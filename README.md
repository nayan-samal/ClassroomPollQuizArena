# Classroom Poll & Quiz Arena (Spring Boot + MySQL)

## Technology Stack
- Java 17 & Spring Boot 3.2.5
- Spring Web MVC (`@Controller`)
- Spring JDBC (`JdbcTemplate`)
- MySQL Database (`classroom_poll_db`)
- Thymeleaf HTML Templates
- Maven & Eclipse IDE

## How to Run in Eclipse IDE
1. Start **MySQL** (e.g., via XAMPP Control Panel or MySQL Service on port `3306`).
2. Check `src/main/resources/application.properties`:
   - Default username is `root` and password is empty (standard XAMPP setup). Add your password if configured.
   - Database `classroom_poll_db`, tables (`polls`, `poll_options`), and 3 sample polls are created automatically on startup (you can also run `database.sql` manually).
3. In Eclipse: **File -> Import -> Maven -> Existing Maven Projects** -> select `ClassroomPollArena` -> **Finish**.
4. Right-click `ClassroomPollApplication.java` -> **Run As -> Java Application**.
5. Open `http://localhost:8080/` in your browser.
