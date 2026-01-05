#!/bin/bash

echo "🚀 Starting Microloan Application Deployment..."

# Check if Railway CLI is installed
if ! command -v railway &> /dev/null; then
    echo "📦 Installing Railway CLI..."
    curl -fsSL https://railway.app/install.sh | sh
fi

# Login to Railway
echo "🔐 Please login to Railway:"
railway login

# Deploy Backend
echo "📤 Deploying Backend..."
cd loan
railway init
railway up

# Get Backend URL
BACKEND_URL=$(railway domain)
echo "✅ Backend deployed at: $BACKEND_URL"

# Deploy Frontend
echo "📤 Deploying Frontend..."
cd ../loan-frontend
railway init
railway up

# Get Frontend URL
FRONTEND_URL=$(railway domain)
echo "✅ Frontend deployed at: $FRONTEND_URL"

echo ""
echo "🎉 Deployment Complete!"
echo "🌐 Frontend: $FRONTEND_URL"
echo "🔗 Backend API: $BACKEND_URL"
echo ""
echo "📝 Next Steps:"
echo "1. Update your frontend API configuration to point to: $BACKEND_URL"
echo "2. Set up your environment variables in Railway dashboard"
echo "3. Configure your domain (optional)"
