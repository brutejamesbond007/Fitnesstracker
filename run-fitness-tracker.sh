#!/bin/bash

cd "$HOME/FitnessTracker"


java -cp "src:lib/mysql-connector-j-26.7.0.jar:lib/pdfbox-app-3.0.8.jar" FitnessTrackerGUI
