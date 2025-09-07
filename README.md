# Vacation Scheduler

## Purpose
Vacation Scheduler is an Android application (Java, Android Studio, Room framework) that allows travelers to track vacations and excursions. The app supports full CRUD operations, input validation, alerts, and sharing features so users can manage trips in one place.

---

## Features
- **Vacations**
    - Add, edit, and delete vacations.
    - Prevent deletion if excursions are associated.
    - Vacation details include: **title**, **hotel/accommodation**, **start date**, **end date**.
    - Validation ensures:
        - Dates use correct `YYYY-MM-DD` format.
        - End date is after start date.
    - Set alerts that trigger on start and end dates.
    - Share vacation details via email, clipboard, or SMS with fields pre-populated.

- **Excursions**
    - Add, edit, and delete excursions tied to a vacation.
    - Excursion details include: **title** and **date**.
    - Validation ensures:
        - Date is formatted correctly.
        - Date is within the associated vacation range.
    - Set alerts that trigger on excursion dates.

- **Interface**
    - Home/List of vacations.
    - Detailed vacation view/edit screen.
    - List of excursions per vacation.
    - Detailed excursion view/edit screen.
    - Clean navigation across all screens.

---

## How to Operate
1. **Home Screen**: shows all vacations.
    - Tap **+** to add a vacation.
    - Tap a vacation to edit it.
    - Long-press a vacation to delete it.
2. **Vacation Detail**:
    - Enter title, hotel, start and end dates.
    - Tap **Save** to create or update.
    - Tap **Set Start Alert** or **Set End Alert** to schedule notifications.
    - Tap **Share Vacation** to share details.
    - Tap **Manage Excursions** to view or add excursions.
3. **Excursion List**:
    - Shows excursions tied to a selected vacation.
    - Tap **+** to add an excursion.
    - Tap an excursion to edit it.
    - Long-press to delete.
4. **Excursion Detail**:
    - Enter title and date.
    - Tap **Save** to create or update.
    - Tap **Set Excursion Alert** to schedule notification.

---

## Android Version
- Minimum SDK: **26 (Android 8.0 Oreo)**
- Target SDK: **36**
- Tested on emulators running API 26, API 33, and API 34.

---

## Repository
GitLab repository URL:  
👉 https://gitlab.com/wgu-gitlab-environment/student-repos/marnol34/d308-mobile-application-development-android/-/tree/working_branch?ref_type=heads

---

## Deployment
- The project builds with Android Studio (Groovy DSL).
- Room Framework is used as an abstraction over SQLite.
- A signed **release APK** is included in submission, with screenshots showing the signing process.
