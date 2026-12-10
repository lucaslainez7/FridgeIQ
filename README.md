# FridgeIQ — Smart Refrigerator Management System

## Project Overview

FridgeIQ is a full-stack web application designed to help users manage food inventory, reduce food waste, discover recipes, and organize grocery shopping.

The application combines Java Spring Boot, MySQL, interactive web development, and cybersecurity features to provide a personalized kitchen management experience.

## Key Features

### Smart Dashboard
- Real-time inventory statistics
- Food freshness visualization
- Expiration alerts
- Personalized recipe recommendations

### Food Inventory Management
- Add, edit, search, and delete food items
- Track food quantities and categories
- Monitor expiration dates
- Persistent MySQL database storage

### Smart Recipe Recommendations
- Recommend recipes based on available ingredients
- Calculate ingredient match percentages
- Identify available and missing ingredients
- Provide external recipe links
- Automatically transfer missing ingredients to shopping lists

### Smart Shopping List
- Automatically add missing recipe ingredients
- Manually add grocery items
- Prevent duplicate ingredients
- Mark ingredients as purchased
- Remove individual items or clear the shopping list

### Expiration Tracking
- Identify fresh, expiring, and expired food
- Display expiration warnings
- Help users reduce unnecessary food waste

## Cybersecurity Features

- Spring Security authentication
- User account registration and login
- BCrypt password hashing configuration
- Cross-Site Request Forgery (CSRF) protection
- Protected application resources
- Account-specific inventory and shopping lists
- Secure logout functionality
- Environment variables for database credentials
- Dedicated MySQL database user
- Disabled SQL logging and H2 console

## Technologies Used

| Technology | Purpose |
|------------|---------|
| Java | Backend programming |
| Spring Boot | Application framework |
| Spring Security | Authentication and security |
| Spring Data JPA | Database operations |
| Hibernate | Object-relational mapping |
| MySQL | Relational database management |
| HTML5 | Frontend structure |
| CSS3 | User interface design |
| JavaScript | Interactive functionality |
| REST APIs | Frontend-backend communication |
| Maven | Dependency and build management |
| IntelliJ IDEA | Development environment |
| Git and GitHub | Version control |

## System Architecture

```mermaid
flowchart TD
    A[Frontend: HTML, CSS, JavaScript]
    B[REST API]
    C[Spring Boot and Spring Security]
    D[Spring Data JPA and Hibernate]
    E[MySQL Database]

    A <--> B
    B <--> C
    C <--> D
    D <--> E
```

## Getting Started

### Requirements

- Compatible Java Development Kit (JDK)
- Maven or Maven Wrapper
- MySQL Server
- IntelliJ IDEA or another Java IDE
- Web browser

### Database Setup

Open MySQL and execute the following commands:

```sql
CREATE DATABASE fridgeiq;

CREATE USER 'fridgeiq_user'@'localhost'
IDENTIFIED BY 'YOUR_DATABASE_PASSWORD';

GRANT ALL PRIVILEGES ON fridgeiq.*
TO 'fridgeiq_user'@'localhost';
```

Replace YOUR_DATABASE_PASSWORD with a strong password.

### Environment Variables

Configure the following environment variable before starting the application:

```text
FRIDGEIQ_DB_PASSWORD=your_database_password
```

In IntelliJ IDEA, open Run > Edit Configurations and add the environment variable to the Spring Boot run configuration.

Database passwords should never be committed to GitHub.

### Running the Application

1. Clone or download the repository.
2. Open the project in IntelliJ IDEA.
3. Allow Maven to install the required dependencies.
4. Start MySQL Server.
5. Configure the database environment variable.
6. Run the Spring Boot application.
7. Open http://localhost:8080 in your browser.
8. Create an account and sign in.
9. Begin managing your food inventory.

## Database Configuration

FridgeIQ uses MySQL for persistent storage.

- Database name: fridgeiq
- Database port: 3306
- Dedicated database user: fridgeiq_user
- Database password: Environment variable
- ORM framework: Hibernate

Hibernate automatically manages database schema updates during local development.

## Application Testing

The following functionality was manually tested:

- Account registration
- Successful and unsuccessful login attempts
- Logout and protected page access
- Food creation, retrieval, updates, and deletion
- Inventory search
- Database persistence
- Recipe recommendation calculations
- Automatic shopping list generation
- Duplicate ingredient prevention
- Purchased item tracking
- Expiration alerts
- Account isolation
- CSRF integration for data modification

## Project Objectives

This project was developed to demonstrate practical experience in:

- Full-stack software development
- Object-oriented programming
- REST API development
- Relational database management
- SQL and MySQL
- Authentication and application security
- Recommendation algorithms
- Software testing and debugging
- User interface development
- Secure credential management

## Future Improvements

- Barcode scanning
- AI-powered recipe recommendations
- Nutritional information tracking
- Email expiration notifications
- Cloud deployment
- Docker containerization
- Mobile application support
- Automated unit and integration testing
- Continuous integration and deployment (CI/CD)
- Production security hardening

## Developer

**Lucas Lainez**

Computer Science Student

Professional interests:
- Cybersecurity
- Software Engineering
- Full-Stack Development
- Information Technology

## Project Status

Core application features implemented and manually tested.

Future enhancements are planned.

## Application Screenshots

### Login
![Login](screenshots/login.png)

### Dashboard
![Dashboard](screenshots/dashboard.png)

### Food Inventory Management
![Inventory](screenshots/inventory.png)

### Smart Recipe Recommendations
![Recipes](screenshots/recipes.png)

### Smart Shopping List
![Shopping List](screenshots/shopping-list.png)

### Expiration Alerts
![Expiration Alerts](screenshots/expiration-alerts.png)

