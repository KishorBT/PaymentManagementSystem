Payments Management System

    A console-based application built with Java for managing financial payments with role-based access control. The system connects directly to a PostgreSQL database using JDBC and provides a command-line interface for admins, finance managers, and viewers.

✨ Key Features

    Role-Based Access Control: Three distinct user roles (Admin, Finance Manager, Viewer) with specific permissions.
    
    User Management: Admins can create and list other user accounts.
    
    Payment Transactions: Finance Managers can add new payments (incoming/outgoing) and update the status of existing ones.
    
    Financial Reporting: Generate monthly and quarterly reports.
    
    Audit Trail: Automatically logs key actions like user creation and payment modifications for accountability.
    
    Automatic Database Setup: Creates the required tables and a default admin user on the first run.

🛠️ Technology Stack

    Language: Java (JDK 11+)
    
    Build Tool: Apache Maven
    
    Database: PostgreSQL
    
    Driver: PostgreSQL JDBC Driver

📋 How to Run the Code

Step 1: Clone the Repository

    git clone [https://github.com/KishorBT/PaymentManagementSystem.git](https://github.com/KishorBT/PaymentManagementSystem.git)
    
    cd PaymentManagementSystem

Step 2: Set Up the PostgreSQL Database

    Connect to your PostgreSQL instance using psql or a GUI tool like pgAdmin.
    
    Create a new database for the project. The code defaults to the name db.
    
    CREATE DATABASE db;
    
    Create a user and grant it privileges. The code defaults to the user kishorbhushant with the password root.
    
    CREATE USER kishorbhushant WITH PASSWORD 'root';
    ALTER DATABASE db OWNER TO kishorbhushant;
    
    Note: If you use a different database name, username, or password, you must update the connection string in the next step.

Step 3: Configure the Database Connection

    Open the project in your favorite IDE or text editor.
    
    Navigate to the file: src/main/java/com/project/DbConnection.java.
    
    Locate the JDBC_URL string and update it with your database details if they are different from the default.
    
    // In DbConnection.java
    private static final String JDBC_URL = "jdbc:postgresql://localhost:5432/db?currentSchema=public&user=YOUR_USERNAME&password=YOUR_PASSWORD";

Step 4: Build the Project

    Open a terminal in the root directory of the project (where the pom.xml file is located) and run the following Maven command to compile the code and download dependencies.
    
    mvn compile

Step 5: Run the Application

    Use the following Maven command to run the application:
    
    mvn exec:java -Dexec.mainClass="com.project.Main"
    
    The application will now start in your console. On the first run, it will automatically create the necessary tables and a default admin user.

⚙️ Usage
    
    Once the application is running, you can interact with it through the console.
    
    Log in as the Default Admin:
    
    Username: admin
    
    Password: admin123

Create New Users:

    As the admin, you can create FINANCE_MANAGER and VIEWER accounts.
    
    Log in with Other Roles:
    
    Exit the admin menu and log in with the credentials you just created to access the features for other roles.
