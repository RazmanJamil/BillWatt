# BillWatt

BillWatt is an Android app that estimates monthly electricity bills using a block tariff. It was built for the ICT602 Mobile Technology and Development individual assignment.

## Download

Install the APK on an Android phone. You may need to allow installs from unknown sources.

[Download BillWatt APK](https://github.com/RazmanJamil/BillWatt/raw/master/app/release/BillWatt_ICT602_2023960051.apk)

## Features

- Choose the month, enter electricity used (1 to 1000 kWh) and set a rebate (0% to 5%).
- Calculate first. The app shows a breakdown by tariff block, total charges, rebate and final cost.
- Save the bill only if you want to keep it.
- Saved bills are stored in a local SQLite database and listed by month and final cost.
- Tap a record to view its details (month, unit, total charges, rebate and final cost), then edit or delete it.
- About page with student information, a link to this repository and instructions on how to use the app.
- Input checks with clear error messages and helper text.
- Custom theme, title bar and app icon.

## Tariff

| Block | Rate (sen/kWh) |
|---|---|
| First 200 kWh (1 - 200) | 21.8 |
| Next 100 kWh (201 - 300) | 33.4 |
| Next 300 kWh (301 - 600) | 51.6 |
| Next 300 kWh (601 - 1000) | 54.6 |

Final cost = total charges - (total charges x rebate %)

Example: 467 kWh with no rebate

| Block | Calculation | Charge |
|---|---|---|
| Block 1 | 200 x 0.218 | RM 43.60 |
| Block 2 | 100 x 0.334 | RM 33.40 |
| Block 3 | 167 x 0.516 | RM 86.17 |
| Total | | RM 163.17 |

## How to use

1. Select the month.
2. Enter the electricity used, from 1 to 1000 kWh.
3. Drag the slider to set the rebate, from 0% to 5%.
4. Tap **Calculate** to see the breakdown, total charges and final cost.
5. Tap **Save Bill** to keep the result. Change any input to calculate again.
6. Tap **Saved Bills** to view the list.
7. Tap a record to see its details. Tap **Edit** to change it, or **Delete** and confirm to remove it.

## Built with

- Java
- Android Studio
- SQLite (SQLiteOpenHelper)
- Material Components

Minimum SDK: API 24 (Android 7.0)

## Run the project

1. Clone this repository.
2. Open it in Android Studio and wait for Gradle to sync.
3. Run the app on an emulator or an Android phone.

## Author

Muhammad Razman bin Jamil
Student ID: 2023960051
Course : ICT602 - Mobile Technology and Development
UiTM Shah Alam
