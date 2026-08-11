# Blood Donation Management System

A full-stack DBMS mini project built with HTML, CSS, JavaScript, Bootstrap, Java Servlets, JDBC, MySQL, and Apache Tomcat.

## Features

- Admin login and dashboard
- Donor registration, login, profile update, delete, and search
- Hospital registration and login
- Blood stock management with low-stock alerts
- Blood request approval and rejection workflow
- Donation tracking and certificate generation
- Contact form and request history
- Blood group compatibility checker
- Date-wise donation reports and dashboard analytics

## Folder Structure

```text
BloodDonationManagement/
├── pom.xml
├── README.md
├── sql/
│   └── blood_donation_db.sql
├── lib/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/blooddonation/
│       │       ├── database/
│       │       ├── dao/
│       │       ├── model/
│       │       ├── servlet/
│       │       └── util/
│       └── webapp/
│           ├── css/
│           ├── js/
│           └── pages/
└── report/
    └── PROJECT_REPORT_FORMAT.md
```

## Step-by-Step VS Code Setup

1. Install Java JDK 8 or 11.
2. Install Apache Tomcat 9 in VS Code.
3. Install the Java Extension Pack and Tomcat for Java extension.
4. Open this folder in VS Code.
5. Import the MySQL script from `sql/blood_donation_db.sql` into MySQL Workbench or the MySQL CLI.
6. Update database credentials if needed in `DBConnection.java`.
7. Run `mvn clean package`.
8. Deploy the generated WAR file to Tomcat.
9. Open `index.html` and the page files under `src/main/webapp/pages` in the browser through Tomcat.

## Apache Tomcat Configuration

1. Install Tomcat 9.
2. In VS Code, open the Tomcat Server view.
3. Add the Tomcat installation folder.
4. Start the server from VS Code.
5. Deploy the project WAR file.
6. Access the app at `http://localhost:8080/blood-donation-management-system`.

## Database Setup

Run the SQL file:

```sql
source sql/blood_donation_db.sql;
```

Database name: `blood_donation_db`

## ER Diagram Explanation

- `admins` manages system logins and request approvals.
- `hospitals` place blood requests.
- `donors` store donor profiles and eligibility data.
- `blood_stock` stores blood group-wise inventory.
- `blood_requests` stores request lifecycle data linked to hospitals and admins.
- `donations` stores each donation linked to a donor.
- `contact_messages` stores communication from donors and hospitals.

## Normalization

The schema is designed up to Third Normal Form.

- 1NF: Each table stores atomic values.
- 2NF: Non-key attributes depend on the full primary key.
- 3NF: Transitive dependencies are removed by separating donors, hospitals, requests, stock, and donations.

## DBMS Concepts Used

- Primary key
- Foreign key
- Referential integrity
- SQL constraints
- CRUD operations
- PreparedStatement
- Session management
- Transactions at application level
- Reporting and aggregation

## Viva Questions and Answers

1. What is JDBC?
   JDBC is the Java API used to connect Java applications to databases.

2. Why use PreparedStatement?
   It prevents SQL injection and improves query reuse.

3. What is normalization?
   It is the process of organizing tables to reduce redundancy.

4. What is a foreign key?
   A foreign key links one table to another and preserves relationships.

5. What is session management?
   It tracks a logged-in user across multiple requests.

6. Why use Tomcat?
   Tomcat is a servlet container that runs Java web applications.

## Future Enhancements

- SMS and email notifications
- Role-based access control
- Barcode-based donation certificates
- Advanced analytics charts
- Online payment support for blood camp donations
- Mobile app integration

## Sample Login Accounts

- Admin: `admin` / `Admin@123`
- Hospital: `citycare@example.com` / `Hospital@123`
- Donor: `rahul@example.com` / `Donor@123`

## Notes

- This project uses servlet annotations and works with Tomcat 9.
- Passwords are hashed with SHA-256 in the application.
- Frontend pages communicate with backend servlets using `fetch`.
