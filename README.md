Event-Driven Banking Fraud Detection Platform

A Java microservices platform for account management, fund transfers, real-time fraud detection, payments, and customer notifications. Transfers are processed through asynchronous Kafka events: suspicious transfers trigger OTP verification, risky accounts get blocked, and failed transfers are automatically refunded using a saga-style compensation flow.

Status: Portfolio project / platform prototype. See Limitations & Future Work.

Features
Six independent microservices: Account, Transaction, Fraud Detection, Payment, Notification, and API Gateway
Saga-style money transfers: debit sender, publish event, fraud check, then complete (credit receiver) or compensate (refund)
Rule-based fraud engine on Redis:
High transaction velocity (too many transfers in the last minute)
Unusually high amount compared with recent behaviour
Transfer exceeding a configurable share of account balance (90% by default)
OTP step-up verification for suspicious transfers, stored in Redis with a 5-minute expiry
Automatic account blocking and refund on invalid or expired OTP
API Gateway (Spring Cloud Gateway) as the single entry point, with Redis-backed rate limiting
Razorpay integration: payment order creation and webhook handling for success/failure events
Event-driven notifications for transfers, OTPs, refunds, and payment outcomes
Architecture
transaction.initiated
fraud decision / OTP /refund events
Client
API Gateway
Account Service
Transaction Service
Payment Service
Kafka
Fraud Detection Service
Redis
Notification Service
MySQL
Transfer flow
The client calls the Transaction Service through the gateway.
The Transaction Service debits the sender and saves the transaction as PROCESSING, then publishes transaction.initiated to Kafka.
The Fraud Detection Service consumes the event and runs the fraud rules.
Clean transfer: the transaction is completed and the receiver is credited.
Suspicious transfer: status becomes PENDING_VERIFICATION and an OTP is generated and stored in Redis (5-minute TTL).
Correct OTP: the transaction completes.
Invalid or expired OTP: the account is blocked and the sender is refunded (compensation).
The Notification Service consumes the events and alerts the customer at each step.
Tech Stack
Area	Technology
Language	Java 21
Framework	Spring Boot, Spring MVC
Gateway / service calls	Spring Cloud Gateway, OpenFeign
Database	MySQL, Spring Data JPA, Hibernate
Messaging	Apache Kafka (Spring Kafka), ZooKeeper
Cache / state	Redis (fraud rules, OTP, rate limiting)
Payments	Razorpay Java SDK
Validation	Jakarta Bean Validation
Monitoring	Spring Boot Actuator
Build	Maven
Local infrastructure	Docker Compose
Getting Started
Prerequisites
Java 21
Maven 3.9+
Docker and Docker Compose
MySQL running locally
A Razorpay test account (only needed for the Payment Service)
1. Clone the repository
bash
git clone https://github.com/ShivathejS/frauddetection.git
cd frauddetection
2. Start the infrastructure (Kafka, ZooKeeper, Redis)
bash
docker-compose up -d redis zookeeper kafka
3. Configure the services

Create the MySQL database(s) and update each service's application.properties (or application.yml) with your values:

Setting	Description
MySQL URL, username, password	Database connection
Kafka bootstrap servers	Defaults to localhost:9092
Redis host and port	Defaults to localhost:6379
Razorpay key ID and secret	Test keys, Payment Service only

Never commit real credentials. Use environment variables or an untracked local config file.

4. Run the services

Build and start each service from its own directory:

bash
mvn clean install
mvn spring-boot:run

Start order: Account, Transaction, Fraud Detection, Payment, Notification, then the API Gateway.

API Overview

All requests go through the API Gateway. Add your actual routes and example requests here:

Method	Endpoint	Description
POST	/<accounts-route>	Create an account
POST	/<transactions-route>/transfer	Initiate a fund transfer
POST	/<transactions-route>/verify-otp	Verify OTP for a flagged transfer
POST	/<payments-route>/create-order	Create a Razorpay payment order
POST	/<payments-route>/webhook	Razorpay webhook receiver
<!-- Replace the placeholder routes above with the real ones from your controllers. -->
Project Structure
frauddetection/
├── account-service/
├── transaction-service/
├── fraud-detection-service/
├── payment-service/
├── notification-service/
├── api-gateway/
└── docker-compose.yml
<!-- Adjust the folder names to match the repository. -->
Limitations & Future Work

This is a prototype. Before production use it would need:

JWT-based authentication and authorization
Secrets management instead of config-file credentials
Full unit and integration test coverage
Durable storage for notifications
Observability (centralized logging, metrics, tracing)
Deployment automation (CI/CD, containerized services)
Author

Shivathej S Gowda GitHub | LinkedIn
