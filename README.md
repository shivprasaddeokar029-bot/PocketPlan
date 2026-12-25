# PocketPlan – Monthly Budget Tracker for Students

## About the Project

PocketPlan is an Android application designed to help students manage their monthly expenses and budgets. It allows users to set spending limits, record daily expenses, and check how much money is left in each category.

The main aim of PocketPlan is to make expense tracking simple and help students understand their spending habits.

## Features

- **User Authentication:** Register and log in securely.
- **Monthly Budget:** Set a budget for each month.
- **Expense Tracking:** Add and manage daily expenses.
- **Category-wise Budget:** Set separate spending limits for different categories.
- **Dashboard:** View total budget, total expenses, and remaining balance.
- **Spending Progress:** Track expenses using category-wise progress bars.
- **Overspending Alert:** Identify categories where spending exceeds the budget.
- **Month Navigation:** Move between previous and next months.
- **Cloud Storage:** Store user budgets and expenses using Firebase.

## Expense Categories

PocketPlan currently supports these categories:

- Food
- Travel
- Books
- Fun
- Other

## Technologies Used

| Technology | Purpose |
|---|---|
| Kotlin | Android application development |
| XML | User interface design |
| Android Studio | Development environment |
| Firebase Authentication | User authentication |
| Cloud Firestore | Cloud database |
| Git | Version control |
| GitHub | Source code management |

## Project Structure

```text
PocketPlan/
│
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   │   └── com/shivprasad/pocketplan/
│       │   │       ├── data/
│       │   │       └── ui/
│       │   └── res/
│       │       └── layout/
│       │
│       └── test/
│           └── java/
│               └── com/shivprasad/pocketplan/
│
├── README.md
└── build.gradle.kts
```

## Development Progress

### Week 1 – Project Setup and Basic Features

- Set up the Android Studio project.
- Connected Firebase with the application.
- Implemented user registration and login.
- Started monthly budget management.
- Created the expense entry functionality.
- Worked on Firestore integration and security rules.
- Performed initial testing.

### Week 2 – Dashboard and Budget Management

- Created data models for expenses and monthly budgets.
- Implemented month and date helper functions.
- Developed budget calculation logic.
- Created repository and ViewModel components for dashboard data.
- Designed the main dashboard.
- Added category-wise spending progress bars.
- Implemented overspending indicators.
- Worked on previous and next month navigation.
- Performed testing and bug fixing.

## Current Dashboard

The dashboard displays:

- Total monthly budget.
- Total expenses.
- Remaining balance.
- Category-wise spending.
- Progress bars.
- Overspending indicators.

## Future Improvements

- Improve the overall UI/UX with a more colourful design.
- Add recurring expense management.
- Add spending charts and monthly reports.
- Improve budget editing for previous months.
- Add more detailed spending insights.
- Test the application on different Android devices.

## How to Run the Project

1. Download or clone this repository.
2. Open the project in Android Studio.
3. Configure Firebase for the application using your own Firebase project.
4. Complete the required Firebase configuration.
5. Sync the Gradle files.
6. Connect an Android device or start an emulator.
7. Run the application.

## Developer

**Project Name:** PocketPlan

**Package Name:** `com.shivprasad.pocketplan`

**Platform:** Android

**Language:** Kotlin

**UI:** XML

**Database:** Firebase Cloud Firestore

---

*PocketPlan – Making student expense management simple.*

## Screenshots

### Login
![Login](screenshots/login.png)

### Dashboard
![Dashboard](screenshots/dashboard.png)

### Budget Setup
![Budget Setup](screenshots/budget_setup.png)

### Add Expense
![Add Expense](screenshots/add_expense.png)

### Overspending Indicator
![Overspending](screenshots/overspending.png)

### Firebase Expense
![Firebase Expense](screenshots/firebase_expense.png)