#!/bin/bash

echo "🚀 Deploying Loan Management System..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    print_error "Docker is not installed. Please install Docker first."
    exit 1
fi

# Check if Docker Compose is installed
if ! command -v docker-compose &> /dev/null; then
    print_error "Docker Compose is not installed. Please install Docker Compose first."
    exit 1
fi

print_status "Building and starting containers..."

# Navigate to backend directory
cd loan

# Build and start containers
if docker-compose up --build -d; then
    print_status "✅ Containers started successfully!"
    print_status ""
    print_status "🌐 Application URLs:"
    print_status "   Frontend: http://localhost"
    print_status "   Backend API: http://localhost:9090"
    print_status "   MySQL: localhost:3306"
    print_status ""
    print_status "📊 Container Status:"
    docker-compose ps
else
    print_error "❌ Failed to start containers"
    exit 1
fi

print_status ""
print_status "🔧 Useful commands:"
print_status "   Stop: docker-compose down"
print_status "   View logs: docker-compose logs -f"
print_status "   Restart: docker-compose restart"
print_status ""
print_status "📝 Note: Make sure to update your frontend API calls to point to:"
print_status "   Backend API: http://localhost:9090"
