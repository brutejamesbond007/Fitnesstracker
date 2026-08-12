CREATE DATABASE IF NOT EXISTS fitness_tracker;

USE fitness_tracker;

CREATE TABLE IF NOT EXISTS cardio_workout (
    workout_id INT AUTO_INCREMENT PRIMARY KEY,
    workout_date DATE NOT NULL,
    machine VARCHAR(50) NOT NULL,
    minutes INT NOT NULL,
    calories_burned INT NOT NULL
);
