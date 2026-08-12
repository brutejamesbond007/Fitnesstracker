# FitnessTracker

FitnessTracker is a Java desktop application designed to track workouts,
gym activity, strength-training progress, and body composition metrics over
time.

The application combines workout tracking, body-metric monitoring,
progress visualization, database persistence, and PDF reporting into a
single desktop application.

## Application Screenshots

### Workout Tracker

The Workout Tracker provides a centralized interface for recording and
reviewing gym sessions, cardio workouts, strength training, hold training,
and exercise progress.

![FitnessTracker Workout Tracker](resources/screenshots/WorkoutTracker.png)

### Body Metrics

The Body Metrics section allows users to record body-composition
measurements from multiple smart scales and visualize changes over time.

![FitnessTracker Body Metrics](resources/screenshots/BodyMetrics.png)

## System Architecture

FitnessTracker uses a modular architecture separating application models,
database access, user-interface components, progress visualization, and
report generation.

![FitnessTracker UML Diagram](uml/FitnessTracker.png)
## Features

### Workout Tracking

FitnessTracker supports multiple types of workout data, including:

- Gym sessions
- Cardio workouts
- Strength training
- Hold/isometric training
- Weight-training progress
- Machine comparisons

Users can record workout dates, exercises, equipment, resistance,
sets, repetitions, assistance, workout duration, and calories burned.

### Gym Session Tracking

Users can record:

- Check-in time
- Check-out time
- Total gym duration
- Workout date

The application also supports quick Check In Now and Check Out Now
functionality.

### Body Metrics Tracking

FitnessTracker supports manual entry of body-composition measurements
from multiple smart scales.

Currently supported scale sources include:

- Starfit
- FITINDEX

Tracked body metrics include:

- Weight
- BMI
- Body Fat Percentage
- Muscle Rate
- Lean Body Mass
- Subcutaneous Fat
- Visceral Fat
- Body Water
- Skeletal Muscle Rate
- Muscle Mass
- Bone Mass
- Protein Percentage
- Basal Metabolism / BMR
- Body Age
- Body Fat Mass
- Water Content
- Protein Mass
- Standard Weight
- Obesity Level
- Body Type

The database can store measurements from different scales on the same
measurement date.

### Progress Visualization

The application generates progress charts for workout and body-metric
data.

Body metrics can be analyzed using:

- Weekly views
- Monthly views
- Yearly views
- Individual scale data
- Combined scale data

Metrics shared between different scales can be compared using a common
progress chart, while scale-specific measurements can be tracked
independently.

### PDF Reports

FitnessTracker can generate PDF reports for:

- Workout records
- Body-metric records
- Body-metric progress charts

Workout reports and body-metric reports are stored separately.

### Database

FitnessTracker uses MySQL for persistent data storage.

The application uses a DAO (Data Access Object) architecture to separate
database operations from the user interface and application models.

## Technologies

- Java
- Java Swing
- MySQL
- JDBC
- Apache PDFBox
- PlantUML
- Git
- GitHub
- Linux

## Architecture

The project separates responsibilities between:

- Model classes
- DAO/database classes
- Swing user-interface panels
- Progress/chart components
- PDF exporters
- Database connection management

This separation helps keep the application modular and maintainable.

## Project Structure

```text
FitnessTracker/
|
+-- src/
|   +-- Application source code
|
+-- sql/
|   +-- MySQL database schema
|
+-- uml/
|   +-- PlantUML source
|   +-- Generated UML diagram
|
+-- resources/
|   +-- Application resources and images
|
+-- lib/
|   +-- Required Java libraries
|
+-- run-fitness-tracker.sh
+-- README.md
