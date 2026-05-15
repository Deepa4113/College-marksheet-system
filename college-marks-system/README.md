# 🏫 EduMarks — College Mark Management System

A full-stack college marks management system with role-based access for Admin, Teacher, and Student.

---

## 🗂️ Project Structure

```
college-marks/
├── backend/                    # Java Spring Boot REST API
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/college/marks/
│       │   ├── entity/         # JPA entities (Student, Teacher, Marks...)
│       │   ├── repository/     # Spring Data JPA repos
│       │   ├── service/        # Business logic
│       │   ├── controller/     # REST endpoints
│       │   ├── security/       # JWT Auth
│       │   └── config/         # Spring Security config
│       └── resources/
│           ├── application.properties
│           └── schema.sql      # PostgreSQL schema
│
└── frontend/
    └── index.html              # Complete React SPA
```

---

## ⚙️ Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL 14+
- Node.js (optional, for dev server)

---

## 🐘 Database Setup

```sql
-- 1. Create database
CREATE DATABASE college_marks;

-- 2. Run schema
psql -U postgres -d college_marks -f backend/src/main/resources/schema.sql
```

---

## 🔧 Backend Setup

### 1. Update `application.properties`
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/college_marks
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD
```

### 2. Run the application
```bash
cd backend
mvn spring-boot:run
```

Backend will start at **http://localhost:8080**

---

## 🖥️ Frontend Setup

### Option A — Direct browser
Open `frontend/index.html` directly in browser.

### Option B — Simple HTTP server (recommended for API calls)
```bash
cd frontend
npx serve .
# or
python3 -m http.server 3000
```

Frontend runs at **http://localhost:3000**

---

## 🔐 Authentication

| Role    | Username          | Password                |
|---------|-------------------|-------------------------|
| Admin   | admin@college.edu | Admin@123               |
| Teacher | Teacher ID        | Set during creation     |
| Student | Register Number   | Date of Birth (YYYY-MM-DD) |

---

## 📡 API Endpoints

### Auth
| Method | Endpoint       | Description  |
|--------|----------------|--------------|
| POST   | /api/auth/login | Login (all roles) |

**Request:**
```json
{ "username": "admin@college.edu", "password": "Admin@123", "role": "ADMIN" }
{ "username": "TCH001", "password": "mypass", "role": "TEACHER" }
{ "username": "21CS001", "password": "2003-05-15", "role": "STUDENT" }
```

### Admin Endpoints (require ADMIN role)
| Method | Endpoint                    | Description          |
|--------|-----------------------------|----------------------|
| POST   | /api/admin/teachers         | Add teacher          |
| GET    | /api/admin/teachers         | List all teachers    |
| PUT    | /api/admin/teachers/{id}    | Update teacher       |
| DELETE | /api/admin/teachers/{id}    | Deactivate teacher   |
| POST   | /api/admin/students         | Add student          |
| GET    | /api/admin/students         | List students        |
| PUT    | /api/admin/students/{id}    | Update student       |
| POST   | /api/admin/subjects         | Add subject          |
| GET    | /api/admin/subjects         | List subjects        |
| GET    | /api/admin/departments      | List departments     |
| GET    | /api/admin/years            | List years           |

### Marks Endpoints
| Method | Endpoint                    | Role Required        | Description          |
|--------|-----------------------------|----------------------|----------------------|
| POST   | /api/marks/enter            | TEACHER/ADMIN        | Enter single marks   |
| POST   | /api/marks/bulk             | TEACHER/ADMIN        | Bulk marks entry     |
| GET    | /api/marks/my               | STUDENT              | Student's own marks  |
| GET    | /api/marks/student/{id}     | TEACHER/ADMIN        | Marks for student    |
| GET    | /api/marks/subject/{id}     | TEACHER/ADMIN        | Marks by subject     |

---

## 🏛️ Departments Supported

| Code      | Department                          |
|-----------|-------------------------------------|
| CSE       | Computer Science & Engineering      |
| CSE_AIML  | CSE - AI & Machine Learning         |
| BIOTECH   | Biotechnology                       |
| BIM       | Biomedical & Instrumentation        |
| AIDS      | Artificial Intelligence & Data Science |
| CSBS      | Computer Science & Business Systems |
| IT        | Information Technology              |
| CIVIL     | Civil Engineering                   |
| CHEMICAL  | Chemical Engineering                |
| MECH      | Mechanical Engineering              |

---

## 📊 Marks Schema

| Component    | Max Marks |
|-------------|-----------|
| Internal 1   | 25        |
| Internal 2   | 25        |
| Internal 3   | 25        |
| Practical    | 25        |
| Semester Exam| 75        |
| **Total**    | **175**   |

### Grade Scale
| Grade | Range     |
|-------|-----------|
| O     | 90 – 175  |
| A+    | 80 – 89   |
| A     | 70 – 79   |
| B+    | 60 – 69   |
| B     | 50 – 59   |
| C     | 40 – 49   |
| F     | Below 40  |

---

## 🔄 Adding Missing Repositories

The `Repositories.java` file uses package-private interfaces. Split them into separate files for production:
- `AdminRepository.java`
- `TeacherRepository.java`
- `StudentRepository.java`
- `SubjectRepository.java`
- `MarksRepository.java`
- `DepartmentRepository.java`
- `YearRepository.java`

---

## 🛡️ Security Notes

- JWT tokens expire after 24 hours (configurable)
- Passwords hashed with BCrypt (strength 12)
- Students authenticate with Register Number + Date of Birth
- Each role has separate permission scopes
- CORS configured for localhost:3000 and localhost:5173
