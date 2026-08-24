# Real-Time Sentiment Analysis Dashboard

A full-stack, Dockerized application for analyzing customer feedback and presenting sentiment insights through an interactive dashboard.

> This project was developed collaboratively as a **CDAC student group project**. It represents the combined work of the complete team listed below.

## Overview

The system accepts customer feedback through CSV upload, processes it using an AI/NLP service, stores the analyzed results in MongoDB, and displays meaningful insights through dashboards and charts.

It helps users understand whether customer feedback is positive, negative, or neutral, identify frequently mentioned keywords, track sentiment trends, and monitor negative-feedback alerts.

## Key Features

- User registration, login, OTP verification, and password reset
- Google sign-in support
- Separate Client and Admin roles
- CSV upload for customer reviews
- Automatic sentiment classification: Positive, Negative, and Neutral
- DistilBERT-based sentiment analysis with TextBlob fallback
- Keyword extraction using RAKE
- Interactive sentiment dashboard with charts and statistics
- Date-range filtering and recent-feedback table
- CSV and PDF report export
- Negative sentiment alerts
- Client-specific data separation
- Clean Slate option for clients to remove their own uploaded feedback
- MongoDB-based persistent data storage
- Docker Compose support for running the complete project anywhere

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React.js, Tailwind CSS, Chart.js, Axios |
| Backend | Java 17, Spring Boot, Maven, Spring Security, JWT |
| AI / NLP Service | Python, FastAPI, Transformers, DistilBERT, TextBlob, RAKE |
| Database | MongoDB |
| Containerization | Docker, Docker Compose |

## System Architecture

```text
React Frontend
      |
      | HTTP / API requests
      v
Spring Boot Backend
      |
      | Sends feedback for NLP processing
      v
FastAPI NLP Service
      |
      v
MongoDB Database
Project Structure
real-time-sentiment-analysis/
├── frontend/                  # React frontend application
├── backend/                   # Spring Boot backend application
├── nlp-services/              # Python FastAPI NLP service
├── docker-compose.yml         # Docker Compose configuration
├── .env.example               # Environment variable template
├── .gitignore
└── README.md
Run the Complete Project Using Docker
Docker is the recommended way to run this project because it starts the frontend, backend, NLP service, and MongoDB together.
Prerequisites
Install the following:
Docker Desktop
Git, if you are cloning the repository
Ensure Docker Desktop is open and shows that the Docker Engine is running.
Step 1: Clone the Repository
git clone https://github.com/aks-ajayKsingh/Real-Time-Sentiment-Analysis.git
cd Real-Time-Sentiment-Analysis
Step 2: Create the Environment File
Create a file named .env in the project root folder.
You can copy the example file:
Copy-Item .env.example .env
Open .env and enter your own values:
MONGODB_URI=mongodb://mongo:27017/sentiment_db
NLP_SERVICE_URL=http://nlp-service:8000

MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-gmail-app-password
GOOGLE_CLIENT_ID=your-google-client-id.apps.googleusercontent.com

JWT_SECRET=replace-with-a-long-random-secret
JWT_EXPIRATION=86400000
Never upload the real .env file to GitHub. It contains private credentials. The project .gitignore excludes it automatically.

Step 3: Build and Start the Application
docker compose up -d --build
The first build may take time because Docker downloads required images and the NLP model dependencies.
Step 4: Check Running Containers
docker compose ps
All services should show as running.
Step 5: Open the Application
Open the following URL in a browser:
http://localhost:3000
Useful service URLs:
Service	URL
Frontend Application	http://localhost:3000
NLP Health Check	http://localhost:8000/health
MongoDB	mongodb://localhost:27017


Stop the Application
docker compose down
To stop the application and permanently remove all locally stored MongoDB data:
docker compose down -v
docker compose down -v deletes the local database volume. Use it only when you want a complete fresh start.

Run Without Docker (Development Mode)
1. Start MongoDB
Install and start MongoDB locally, or use Docker:
docker compose up -d mongo
2. Start the NLP Service
cd nlp-services
python -m pip install -r requirements.txt
uvicorn main:app --reload
The NLP service runs on:
http://localhost:8000
3. Start the Spring Boot Backend
Open a new terminal:
cd backend
mvn clean install
mvn spring-boot:run
4. Start the React Frontend
Open another terminal:
cd frontend
npm install
npm start
The frontend runs on:
http://localhost:3000
CSV Upload Format
The CSV file must include a column named feedback or review.
Example:
feedback,source,date
"The application is very easy to use and reliable.",Website,2026-07-01
"Customer support took too long to respond.",Support,2026-07-02
"The dashboard design is excellent.",Mobile App,2026-07-03
How the System Works
A client registers and logs in to the application.
The client uploads a CSV file containing customer feedback.
The Spring Boot backend sends feedback text to the FastAPI NLP service.
The NLP service cleans the text, performs sentiment analysis, and extracts keywords.
The backend stores the analyzed feedback in MongoDB.
The dashboard displays sentiment counts, charts, trends, keywords, alerts, and recent feedback.
Each client sees only their own uploaded feedback data.
Team Members
This project was created as a collaborative CDAC group project by:
Team Member
Hariom Gupta
Aaftab Khan
Ajay Kumar Singh
Jayant Hundet


Notes
This project is intended for academic learning, demonstration, and evaluation purposes.
Use your own Gmail App Password, JWT secret, and Google Client ID in .env.
Do not commit passwords, API credentials, or local .env files to GitHub.

