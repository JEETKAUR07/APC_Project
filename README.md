Updated Railway Reservation - Spring Boot (with simple frontend)

How to run:

1. Backend (Spring Boot)
   cd backend
   mvn spring-boot:run
   (Java 17+ recommended)

2. Frontend
   Open frontend/index.html in browser (or use Live Server in VS Code)

Notes:
- Uses H2 in-memory database by default. Data resets on restart.
- To use MySQL, change application.properties and add connector dependency.
