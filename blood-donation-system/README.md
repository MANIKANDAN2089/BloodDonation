# Blood Donation Management System

A comprehensive blood donation management system built with Spring Boot backend and React TypeScript frontend.

## 🚀 Features

### Backend (Spring Boot)
- **User Management**: Registration and authentication for donors, recipients, and admins
- **Profile Management**: Separate profiles for donors and recipients with blood group and location
- **Donation Requests**: Complete lifecycle management of blood donation requests
- **Blood Inventory**: Admin management of blood stock by blood group
- **RESTful APIs**: Well-structured REST endpoints with proper error handling
- **Database Integration**: MySQL database with JPA/Hibernate

### Frontend (React + TypeScript)
- **Responsive UI**: Material-UI components with responsive design
- **Role-based Dashboards**: Different dashboards for donors, recipients, and admins
- **Authentication**: Login and registration with role selection
- **State Management**: React Context for global state management
- **API Integration**: Axios for HTTP requests to backend

## 📋 Prerequisites

- **Java 17** or higher
- **Node.js 16** or higher
- **MySQL 8.0** or higher
- **Maven 3.6** or higher

## 🛠️ Installation & Setup

### Backend Setup

1. **Navigate to backend directory**:
   ```bash
   cd blood-donation-system/backend
   ```

2. **Configure MySQL Database**:
   - Create a MySQL database named `blood_donation_db`
   - Update `src/main/resources/application.properties` with your MySQL credentials:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/blood_donation_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

3. **Run the Spring Boot Application**:
   ```bash
   mvn spring-boot:run
   ```
   Or build and run:
   ```bash
   mvn clean package
   java -jar target/blood-donation-system-1.0.0.jar
   ```

   The backend will start on `http://localhost:8080`

### Frontend Setup

1. **Navigate to frontend directory**:
   ```bash
   cd blood-donation-system/frontend/blood-donation-frontend
   ```

2. **Install dependencies**:
   ```bash
   npm install
   ```

3. **Start the React development server**:
   ```bash
   npm start
   ```

   The frontend will start on `http://localhost:3000`

## 🏗️ Project Structure

### Backend Structure
```
backend/
├── src/main/java/com/blooddonation/app/
│   ├── BloodDonationApplication.java      # Main application class
│   ├── controller/                        # REST controllers
│   │   ├── AuthController.java
│   │   ├── DonorController.java
│   │   ├── DonationRequestController.java
│   │   └── AdminController.java
│   ├── entity/                           # JPA entities
│   │   ├── User.java
│   │   ├── DonorProfile.java
│   │   ├── RecipientProfile.java
│   │   ├── DonationRequest.java
│   │   └── BloodInventory.java
│   ├── repository/                       # Data repositories
│   │   ├── UserRepository.java
│   │   ├── DonorProfileRepository.java
│   │   ├── RecipientProfileRepository.java
│   │   ├── DonationRequestRepository.java
│   │   └── BloodInventoryRepository.java
│   ├── service/                          # Business logic
│   │   ├── UserService.java
│   │   ├── DonorProfileService.java
│   │   ├── RecipientProfileService.java
│   │   ├── DonationRequestService.java
│   │   └── BloodInventoryService.java
│   └── exception/                        # Exception handling
│       └── GlobalExceptionHandler.java
└── src/main/resources/
    └── application.properties            # Configuration
```

### Frontend Structure
```
frontend/blood-donation-frontend/src/
├── components/
│   └── Navbar.tsx                       # Navigation component
├── context/
│   └── AuthContext.tsx                  # Authentication context
├── pages/
│   ├── Home.tsx                         # Landing page
│   ├── Login.tsx                        # Login page
│   ├── Register.tsx                     # Registration page
│   ├── DonorDashboard.tsx              # Donor dashboard
│   ├── RecipientDashboard.tsx          # Recipient dashboard
│   └── AdminDashboard.tsx              # Admin dashboard
└── App.tsx                             # Main app component
```

## 🔌 API Endpoints

### Authentication APIs
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `GET /api/auth/user/{id}` - Get user profile

### Donation Request APIs
- `GET /api/donation-requests` - Get all donation requests
- `POST /api/donation-requests` - Create new donation request
- `PUT /api/donation-requests/{id}/status` - Update request status
- `GET /api/donation-requests/donor/{donorId}` - Get requests by donor
- `GET /api/donation-requests/pending` - Get pending requests

### Donor APIs
- `GET /api/donors` - Get all donors
- `GET /api/donors/blood-group/{bloodGroup}` - Get donors by blood group
- `GET /api/donors/eligible` - Get eligible donors
- `GET /api/donors/compatible` - Get compatible donors

### Admin APIs
- `GET /api/admin/users` - Get all users
- `GET /api/admin/donation-requests` - Manage donation requests
- `GET /api/admin/inventory` - Manage blood inventory
- `POST /api/admin/inventory` - Create/update inventory
- `GET /api/admin/stats` - Get dashboard statistics

## 👥 User Roles

### Donor
- Register with blood group and location
- View and respond to donation requests
- Track donation history and eligibility
- Update profile information

### Recipient
- Register with required blood group and urgency
- Create blood donation requests
- Track request status
- View compatible donors

### Admin
- Manage all users (donors and recipients)
- Approve/reject donation requests
- Manage blood inventory
- View system statistics and reports

## 🩸 Blood Group Compatibility

The system implements blood group compatibility logic:
- **A+**: Can receive from A+, A-, O+, O-
- **A-**: Can receive from A-, O-
- **B+**: Can receive from B+, B-, O+, O-
- **B-**: Can receive from B-, O-
- **AB+**: Universal recipient (can receive from all)
- **AB-**: Can receive from A-, B-, AB-, O-
- **O+**: Can receive from O+, O-
- **O-**: Can only receive from O-

## 🔒 Security Features

- Input validation and sanitization
- Password encryption (in production, implement bcrypt)
- Role-based access control
- CORS configuration for cross-origin requests
- SQL injection prevention through JPA

## 📱 Usage

1. **Registration**: New users can register as either donors or recipients
2. **Login**: Existing users can login with email and password
3. **Dashboard**: Role-specific dashboards provide relevant functionality
4. **Donation Process**: Recipients can request blood, donors can respond
5. **Admin Management**: Admins can oversee the entire system

## 🔧 Development

### Running Tests
```bash
# Backend tests
cd backend
mvn test

# Frontend tests
cd frontend/blood-donation-frontend
npm test
```

### Building for Production
```bash
# Backend
cd backend
mvn clean package

# Frontend
cd frontend/blood-donation-frontend
npm run build
```

## 🚀 Deployment

### Backend Deployment
- Package as JAR file using Maven
- Deploy to cloud platforms (AWS, Heroku, etc.)
- Configure production database

### Frontend Deployment
- Build static files using `npm run build`
- Deploy to static hosting (Netlify, Vercel, etc.)
- Update API base URL for production

## 📝 Future Enhancements

- JWT authentication for better security
- Email notifications for donors and recipients
- GPS-based location matching
- Blood bank management
- Mobile app development
- Real-time chat between donors and recipients
- Advanced reporting and analytics
- Blood drive event management

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License.

## 🆘 Support

For support and questions, please create an issue in the repository or contact the development team.

---

**Note**: This is a development version. For production use, implement proper security measures including JWT authentication, password hashing, rate limiting, and comprehensive input validation.