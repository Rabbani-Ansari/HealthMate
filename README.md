# HealthMate - Health Tracking Android App

A modern Android health tracking application built with Kotlin, Room Database, and Material Design 3.

## Features

### Core Functionality
- **Daily Health Tracking**: Log weight, steps, water intake, sleep hours, calories, mood, and notes
- **Visual Dashboard**: Modern 2x3 grid showing key health metrics
- **Entry Management**: Add, edit, and delete health entries with intuitive bottom sheet dialogs
- **Data Persistence**: All data stored locally using Room Database

### ⭐ TODAY'S PROGRESS TRACKING (New - Most Impressive Feature!)
- **Live Progress Indicators**: Real-time progress bars on Steps, Water, Sleep, and Calories cards
- **Color-Coded Feedback**: 
  - 🔴 Red (<50% of goal) - Need more effort
  - 🟠 Orange (50-99% of goal) - Getting there
  - 🟢 Green (≥100% of goal) - Goal achieved!
- **Today's Values Display**: Shows "Today: X / Goal" for each metric
- **Goal Achievement Celebrations**: Emoji toast notifications when you hit your goals (🎉)
- **Automatic Daily Reset**: Progress resets at midnight for new day tracking

### Daily Goals & Targets
- **Custom Goal Setting**: Set daily targets for steps, water, sleep, and calories
- **Comprehensive Validation**: User-friendly error messages with realistic ranges
- **Goal Persistence**: Goals saved in SharedPreferences and persist across app restarts
- **Settings Screen**: Dedicated activity for managing health goals with emoji icons

### Enhanced Health Summary
- **Time Period Filtering**: View averages for All Time, Last 7 Days, or Last 30 Days
- **Date Range Display**: Shows the actual date range for filtered periods
- **Expanded Metrics**: Now includes Calories average and Total Entries count
- **2x3 Grid Layout**: 
  - Row 1: Weight | Steps ⭐
  - Row 2: Water ⭐ | Sleep ⭐
  - Row 3: Calories ⭐ | Total Entries
  ⭐ = Includes today's progress tracking

## Architecture

**Pattern**: MVVM (Model-View-ViewModel)

### Data Layer
- `HealthEntry`: Room entity for health records
- `HealthDao`: Database access object with filtered queries
- `HealthRepository`: Abstraction layer with time-based filtering
- `GoalsPreferences`: SharedPreferences manager for goals
- `HealthGoals`, `DailyTotals`, `HealthAverages`: Data classes

### ViewModel Layer
- `HealthViewModel`: Manages UI state, filtering, and goal tracking
- Supports reactive updates via LiveData/Flow
- Calculates progress percentages and color states

### UI Layer
- `MainActivity`: Dashboard with metric cards and filter chips
- `SettingsActivity`: Goal management screen
- `AddEditHealthEntry

Dialog`: Bottom sheet for data entry
- `HealthEntryAdapter`: RecyclerView adapter for entry list

## Usage

### Setting Goals
1. Tap the settings icon (gear) in the top-right corner
2. Enter your daily targets for steps, water, sleep, and calories
3. Tap "Save Goals"
4. Goals are immediately applied to the dashboard

### Filtering Metrics
1. On the main dashboard, tap one of the filter chips:
   - **All Time**: View averages across all recorded entries
   - **Last 7 Days**: View averages for the past week
   - **Last 30 Days**: View averages for the past month
2. Averages update automatically based on selection
3. Date range displayed below the chips

### Adding Health Entries
1. Tap the floating "+" button at the bottom-right
2. Select date and mood
3. Enter health metrics (weight, steps, water, sleep, calories)
4. Optionally add notes
5. Tap "Add Record"

### Editing Entries
1. Tap any entry card in the list
2. Modify values as needed
3. Save changes

### Deleting Entries
1. Tap the delete icon on an entry card
2. Confirm deletion

## Technical Details

- **Min SDK**: API 26 (Android 8.0)
- **Language**: Kotlin
- **Database**: Room (SQLite)
- **UI Framework**: Material Design 3 Components
- **Storage**: 
  - Health entries: Room Database
  - User goals: SharedPreferences
- **No External Dependencies**: Fully offline, no network calls

## Edge Cases Handled

- **No Data States**: Displays "--" when no entries exist
- **Empty Filtered Periods**: Shows "Based on 0 records" message
- **Limited Data Warning**: Comment in code for 1-2 entries (can be enhanced)
- **Invalid Goal Input**: Validates ranges and shows error messages
- **Date Range Formatting**: Handles leap years and varying month lengths automatically

## Color Scheme

- **Weight Card**: Green (#F0F9F7)
- **Steps Card**: Orange (#FEF6ED)
- **Water Card**: Blue (#E8F5FF)
- **Sleep Card**: Purple (#F3F0FF)
- **Calories Card**: Yellow-Orange (#FFF4E8)
- **Total Entries Card**: Neutral Gray (#F5F5F5)

## Default Goals

- Steps: 10,000 steps/day
- Water: 2,000 ml/day
- Sleep: 8.0 hours/day
- Calories: 2,000 kcal/day

## Future Enhancements (Not Implemented)

- Trend arrows showing improvement over time
- Export data to CSV
- Charts and graphs
- Reminders and notifications

## License

This project is for educational purposes.
