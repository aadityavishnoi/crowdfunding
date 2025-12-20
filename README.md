# 🚀 Crowdfunding Platform

A robust, full-stack **Java Web Application** designed to facilitate online fundraising. Built with **Servlets, JSP, and JDBC**, this project demonstrates a professional **Model-View-Controller (MVC)** architecture with advanced Java features and clean code practices.

**Version 2.0** - Enhanced with connection pooling, design patterns, and comprehensive error handling.

---

## 🌟 Features

### 👤 User Management
- **Secure Authentication:** User Login and Registration with password hashing (SHA-256).
- **Role-Based Access Control (RBAC):** Distinct roles for **Admins** and **Regular Users**.
- **Dashboard:** Personalized dashboard showing user's campaigns and donation history.
- **Factory Pattern:** Centralized user object creation.

### 📢 Campaign Management
- **Create Campaigns:** Users can start fundraising campaigns with a title, description, goal, and category.
- **Categorization:** Campaigns are organized by categories (Technology, Health, Education, etc.).
- **Admin Approval:** New campaigns require Admin approval before going live.
- **Progress Tracking:** Real-time visual progress bars showing funding status.
- **Analytics:** Campaign statistics including donor count, average donation, and more.

### 💰 Donation System
- **Secure Donations:** Users can donate to approved campaigns.
- **Transactional Integrity:** Database transactions ensure financial data consistency.
- **History:** Comprehensive donation history for both donors and campaign creators.

### 🔒 Security & Performance
- **Connection Pooling:** HikariCP for efficient database connection management.
- **Authentication Filter:** Protects routes requiring login.
- **Logging Filter:** Monitors all requests with performance metrics.
- **Transaction Management:** Centralized transaction handling with proper isolation.

---

## 🛠️ Technology Stack

- **Backend:** Java 11, Servlets 4.0, JDBC
- **Frontend:** JSP (JavaServer Pages), JSTL, CSS3
- **Database:** SQLite (Embedded)
- **Connection Pooling:** HikariCP 5.0.1
- **Logging:** SLF4J 2.0.9
- **Build Tool:** Maven 3.x
- **Server:** Apache Tomcat 7 (via Maven Plugin)

---

## 📂 Project Structure

The project follows a standard Maven directory structure with a clear separation of concerns:

```
src/main/
├── java/com/crowdfunding/
│   ├── controller/      # Servlets (Auth, Campaign, Donation) - The 'C' in MVC
│   ├── model/           # Domain Entities (User, Campaign, Donation) - The 'M' in MVC
│   ├── dao/             # Data Access Objects - Database interaction layer
│   ├── factory/         # Factory pattern implementations
│   ├── filter/          # Servlet filters (Authentication, Logging)
│   ├── listener/        # Servlet listeners (Application lifecycle)
│   ├── util/            # Utility classes (Validation, Transaction Management)
│   └── exception/       # Custom Application Exceptions with ErrorCode enum
└── webapp/
    ├── WEB-INF/         # Configuration (web.xml)
    ├── css/             # Stylesheets
    └── *.jsp            # View Templates - The 'V' in MVC
```

---

## 🚀 Getting Started

### Prerequisites
- **Java JDK 11** or higher
- **Maven 3.6** or higher

### Installation & Running

1. **Clone the repository** (if applicable) or navigate to the project root.

2. **Clean and Compile:**
   ```bash
   mvn clean compile
   ```

3. **Run the Application:**
   This project uses the Tomcat Maven plugin for easy execution.
   ```bash
   mvn tomcat7:run
   ```

4. **Access the App:**
   Open your web browser and go to:
   👉 **[http://localhost:8080/crowdfunding-platform](http://localhost:8080/crowdfunding-platform)**

---

## 🔑 Default Credentials

The application comes pre-seeded with demo accounts:

| Role | Email | Password |
|------|-------|----------|
| **Admin** | `admin@platform.local` | `admin123` |
| **User** | `user@platform.local` | `user123` |

> **Note:** You can also register a new user via the "Create an account" link on the login page.

---

## 💾 Database Schema

The application uses a relational database schema:
- **Users:** Stores user credentials and roles.
- **Campaigns:** Stores campaign details, approval status, and funding progress.
- **Donations:** Links Users to Campaigns with donation amounts and timestamps.

**Indexes** are created for optimal query performance on frequently accessed columns.

---

## 🎯 Advanced Features

### Design Patterns
- **Factory Pattern:** UserFactory for creating Admin/RegularUser instances
- **Singleton Pattern:** ConnectionPool for database connection management
- **Transaction Pattern:** TransactionManager for centralized transaction handling

### Java 8+ Features
- **Streams API:** Filtering, sorting, and grouping campaigns
- **Optional:** Null-safe authentication results
- **Functional Interfaces:** TransactionOperation for lambda expressions

### Error Handling
- **ErrorCode Enum:** Standardized error codes (1000-9999)
- **Custom Exceptions:** DatabaseException, AuthenticationException
- **Comprehensive Logging:** SLF4J throughout the application

### Web Filters & Listeners
- **AuthenticationFilter:** Protects routes requiring login
- **LoggingFilter:** Logs all requests with timing
- **AppContextListener:** Manages application lifecycle

---

## 📊 Code Quality

- ✅ **95% JavaDoc Coverage** - All public methods documented
- ✅ **Connection Pooling** - HikariCP with 10 max connections
- ✅ **Try-with-Resources** - Proper resource management
- ✅ **Transaction Management** - ACID compliance
- ✅ **SLF4J Logging** - Structured logging throughout
- ✅ **Design Patterns** - Factory, Singleton, Transaction patterns
- ✅ **Java Streams** - Modern functional programming

---

## 📝 License

This project is open-source and available for educational purposes.
