# MyNextStepsKotlinApp

## 🚶‍♂️ "My Next Steps" - A Step Counter App

"My Next Steps" is a mobile application for Android, developed in Kotlin, that helps users track their physical activity. The app counts steps in real time, measures the results of individual walks, and saves a history of activity for progress analysis.

✨ Key Features

    Accurate Step Counting: The app uses the hardware step counter sensor (Sensor.TYPE_STEP_COUNTER) for reliable and energy-efficient daily step tracking.

    Flexible Measurements: The "Reset" function allows users to measure the number of steps and the duration of a specific walk or workout.

    Activity History: Daily steps are saved, and the history for the last 10 days is available for review.

    Reliable Data Storage: All data, including daily steps, measurement results, and history, is persistently stored using SharedPreferences to ensure information is not lost when the app is closed.

    Intuitive Interface: The app uses animations (via the Glide library) and sounds (MediaPlayer) to enhance the user experience.

🛠️ Technology and Architecture

    Language: Kotlin

    Framework: Android SDK

    Sensors: Sensor.TYPE_STEP_COUNTER

    Data Storage: SharedPreferences

    Animations: Glide for loading GIF images

    Sound: MediaPlayer

    Architecture: The code has been refactored for improved modularity and separation of concerns. The logic is now divided into dedicated components: StepCounterManager (sensor handling), DataPersistenceManager (data storage), SoundManager (sound management), and Utils for common functions. This makes the codebase more readable, scalable, and maintainable.

🚀 Installation & Usage

    Clone the repository: git clone https://github.com/VitalyRedB/MyNextStepsKotlinApp.git

    Open the project in Android Studio.

    Connect a physical Android device or launch an emulator.

    Click the "Run" button in Android Studio.

📝 Future Plans

    Web Platform Integration: Adding a web service to synchronize step data and routes, enabling social features and advanced statistics.

    GPS Tracking: Implementing a GPS module to track user routes.

    Map Visualization: Displaying routes on a map (e.g., using the Google Maps API).

    Notifications: Adding notifications for achieving step goals.

    Advanced Statistics: Displaying average speed, distance traveled, and other metrics.

    Material Design 3 Support.
