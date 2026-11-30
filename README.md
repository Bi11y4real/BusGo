# BusGo – Bus Ticket Booking Application

## 1. About the Project

BusGo is an Android application that makes booking bus tickets easier and more convenient. Users can search for available buses, select seats, enter passenger details, and make payments through M-Pesa.

The application aims to simplify bus reservations while reducing the need for physical ticket booking.

## 2. Key Features

- **User Authentication:** Users can register and log in.
- **Bus Search:** Search for buses based on departure location, destination, and travel date.
- **Seat Selection:** View and select available seats.
- **Passenger Details:** Enter passenger information before booking.
- **M-Pesa Integration:** Make payments using Safaricom Daraja API (STK Push).
- **Booking Management:** Store passenger and booking information in Firebase Firestore.
- **Ticket Details:** View purchased ticket information.
- **Pickup Location:** Select a pickup location using Google Maps.

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Kotlin | Main programming language |
| Jetpack Compose | User interface development |
| Firebase Authentication | User authentication |
| Firebase Firestore | Database and booking storage |
| Safaricom Daraja API | M-Pesa payments |
| Node.js & Express | Payment backend |
| Google Maps API | Pickup location selection |
| Android Studio | Development environment |

## 4. Project Structure

```text
BusGo/
├── app/
│   └── src/main/
│       ├── java/com/example/busgo/
│       │   ├── data/
│       │   ├── navigation/
│       │   ├── ui/
│       │   │   ├── screens/
│       │   │   ├── components/
│       │   │   └── theme/
│       │   └── MainActivity.kt
│       └── AndroidManifest.xml
├── server/
│   ├── server.js
│   ├── package.json
│   └── .env
└── README.md
```

## 5. Getting Started

### Requirements

- Android Studio
- Android SDK
- Firebase project
- Node.js and npm
- Safaricom Daraja API sandbox credentials

### Installation

1. Clone the repository:

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

2. Open the project in Android Studio.

3. Configure Firebase by adding your `google-services.json` file to the app directory.

4. Configure the required Google Maps API key.

5. Sync Gradle and run the application.

### Starting the Payment Backend

Navigate to the backend directory:

```bash
npm install
```

Configure your `.env` file with your Daraja credentials:

```env
CONSUMER_KEY=your_consumer_key
CONSUMER_SECRET=your_consumer_secret
PASSKEY=your_passkey
PORT=5000
```

Start the server:

```bash
node server.js
```

For local testing, expose the backend using ngrok:

```bash
ngrok http 5000
```

Update the Android application's backend URL with the generated ngrok HTTPS forwarding address.

## 6. Payment Process

1. The user selects a bus and available seat.
2. Passenger details are submitted.
3. The application calculates the total fare.
4. An M-Pesa STK Push request is sent.
5. The passenger confirms payment on their phone.
6. Safaricom sends a payment callback to the backend.
7. Successful payments are verified and booking details are stored in Firestore.
8. The passenger can access their ticket details.

## 7. Database

BusGo uses Firebase Firestore to store information such as:

- Bus details and routes.
- Available and booked seats.
- Passenger information.
- Booking records.
- Payment information.

## 8. Future Improvements

- Generate downloadable tickets with QR codes.
- Provide real-time booking updates.
- Add booking cancellation functionality.
- Integrate live payment verification.
- Add booking history and notifications.

## 9. Authors

Developed as an academic software development project.

**Project:** BusGo – Bus Ticket Booking Application

