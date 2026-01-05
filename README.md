# Loan Management System

A full-stack loan management application with React frontend and Spring Boot backend.

## 🚀 Quick Start

### Local Development

1. **Prerequisites:**
   - Docker and Docker Compose
   - Node.js 18+ (for frontend development)

2. **Setup Environment:**
   ```bash
   # Copy environment template and update values
   cp .env.example .env
   # Edit .env with your actual credentials
   ```

3. **Run Application:**
   ```bash
   # Make sure you're in the project root directory
   ./deploy.sh
   ```

4. **Access Application:**
   - Frontend: http://localhost
   - Backend API: http://localhost:9090
   - MySQL: localhost:3306

## 🐳 Containerization

### Backend (Spring Boot)
- **Base Image:** eclipse-temurin:21-jdk-jammy
- **Port:** 9090
- **Database:** MySQL 8
- **Features:** Multi-stage build, environment-based configuration

### Frontend (React)
- **Base Image:** nginx:alpine
- **Port:** 80
- **Features:** Optimized nginx configuration, React Router support

### Services
- **MySQL Database:** Persistent data storage
- **Spring Boot API:** RESTful backend services
- **React Frontend:** Modern web interface

## 🚀 Railway Deployment (Free Platform)

### Prerequisites
```bash
# Install Railway CLI
npm install -g @railway/cli
```

### Deploy to Railway

1. **Login to Railway:**
   ```bash
   railway login
   ```

2. **Deploy Backend:**
   ```bash
   cd loan
   railway up
   ```

3. **Deploy Frontend:**
   ```bash
   cd ../loan-frontend
   railway up
   ```

4. **Set Environment Variables:**
   - Go to Railway dashboard
   - Add all variables from your `.env` file
   - Update database URLs to use Railway MySQL

### Railway Configuration Files
- `loan/railway.toml` - Backend deployment config
- `loan-frontend/railway.toml` - Frontend deployment config

## 🔧 Environment Variables

Create a `.env` file in the project root:

```env
# Database Configuration
MYSQL_DATABASE=loan_db
MYSQL_ROOT_PASSWORD=your_mysql_password
MYSQL_USER=root
MYSQL_PASSWORD=your_mysql_password

# Email Configuration
SPRING_MAIL_HOST=smtp.gmail.com
SPRING_MAIL_PORT=587
SPRING_MAIL_USERNAME=your_email@gmail.com
SPRING_MAIL_PASSWORD=your_app_password

# Cloudinary Configuration
CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_API_KEY=your_api_key
CLOUDINARY_API_SECRET=your_api_secret

# Razorpay Configuration
RAZORPAY_KEY=your_razorpay_key
RAZORPAY_SECRET=your_razorpay_secret

# JWT Configuration
JWT_SECRET=your_jwt_secret

# File Upload Configuration
FILE_UPLOAD_DIR=uploads

# Server Configuration
SERVER_PORT=9090

# Spring Configuration
SPRING_PROFILES_ACTIVE=production
SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/loan_db
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=your_mysql_password
SPRING_JPA_HIBERNATE_DDL_AUTO=update
```

## 📊 Application Features

### Backend Features
- User authentication and authorization
- Loan application processing
- EMI calculation and tracking
- Payment integration (Razorpay)
- Document management (Cloudinary)
- Email notifications
- Admin dashboard
- Transaction management

### Frontend Features
- Modern React interface
- Responsive design
- User dashboard
- Admin panel
- Loan application forms
- Payment processing
- Document upload
- Real-time notifications

## 🔧 Development Commands

### Backend
```bash
cd loan
mvn clean install
mvn spring-boot:run
```

### Frontend
```bash
cd loan-frontend
npm install
npm run dev
```

### Docker
```bash
# Build and run all services
docker-compose -f loan/docker-compose-new.yml up --build

# Stop all services
docker-compose -f loan/docker-compose-new.yml down

# View logs
docker-compose -f loan/docker-compose-new.yml logs -f
```

## 📁 Project Structure

```
Microloan/
├── loan/                          # Backend (Spring Boot)
│   ├── src/main/java/com/loan/
│   ├── src/main/resources/
│   ├── Dockerfile
│   ├── docker-compose-new.yml
│   └── railway.toml
├── loan-frontend/                 # Frontend (React)
│   ├── src/
│   ├── public/
│   ├── Dockerfile
│   ├── nginx.conf
│   └── railway.toml
├── .env                          # Environment variables
├── deploy.sh                     # Deployment script
└── README.md
```

## 🔒 Security Notes

1. **Never commit `.env` file** - Add it to `.gitignore`
2. **Use environment variables** for all sensitive data
3. **Update default passwords** before production deployment
4. **Use HTTPS** in production
5. **Regular security updates** for dependencies

## 📞 Support

For issues or questions:
1. Check the logs: `docker-compose logs -f`
2. Verify environment variables are set correctly
3. Ensure all services are running: `docker-compose ps`
4. Check Railway dashboard for deployment issues

## 📝 License

This project is for educational purposes.
