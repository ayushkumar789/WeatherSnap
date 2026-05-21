# WeatherSnap - Weather Reporting Android App

A production-quality Android application for searching weather data, capturing photo reports, and managing weather observations locally.

## Features

- **Real-time Weather Search**: City autocomplete with Open-Meteo Geocoding API
- **In-Memory Caching**: Prevents duplicate API calls for city suggestions
- **Live Weather Display**: Temperature, humidity, wind speed, and pressure
- **Custom Camera**: Built with CameraX (no device camera intent)
- **Image Compression**: Automatic JPEG compression (75% quality)
- **Local Persistence**: Room database with reactive Flow queries
- **Configuration Change Handling**: Survives rotation and process death
- **Material 3 Dark Theme**: Professional olive-lime accent design
- **Smooth Animations**: Loading states, transitions, and state changes

## Tech Stack

### Core
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose + Material 3
- **Architecture**: MVVM (Model-View-ViewModel)
- **Async**: Kotlin Coroutines + Flow

### Libraries
- **DI**: Hilt (Dependency Injection)
- **Navigation**: Navigation Compose
- **Networking**: Retrofit + Gson + OkHttp Logging
- **Database**: Room with Flow-based queries
- **Camera**: CameraX (Custom implementation)
- **Image Loading**: Coil Compose
- **State Management**: StateFlow + collectAsStateWithLifecycle

## Requirements Met

Kotlin  
Jetpack Compose  
MVVM + ViewModel + StateFlow  
Coroutines  
Hilt DI  
Navigation Compose  
Retrofit + Gson + OkHttp  
Room Database  
CameraX Custom Camera  
Material 3  
Image Compression  
Configuration Change Handling  
All 4 Screens Implemented  
Animations & Polish  

## Architecture

### Project Structure
WeatherSnap/  
│  
├── app/   
│   ├── src/  
│   │   └── main/  
│   │       ├── java/com/weathersnap/app/  
│   │       │   ├── WeatherSnapApp.kt          # Application class  
│   │       │   ├── MainActivity.kt             # Entry point  
│   │       │   │  
│   │       │   ├── data/  
│   │       │   │   ├── local/  
│   │       │   │   │   ├── WeatherDatabase.kt  
│   │       │   │   │   ├── ReportDao.kt  
│   │       │   │   │   └── entity/  
│   │       │   │   │       └── ReportEntity.kt  
│   │       │   │   │  
│   │       │   │   ├── remote/  
│   │       │   │   │   ├── GeocodingApi.kt  
│   │       │   │   │   ├── WeatherApi.kt  
│   │       │   │   │   └── dto/  
│   │       │   │   │       ├── GeocodingResponse.kt  
│   │       │   │   │       └── WeatherResponse.kt  
│   │       │   │   │  
│   │       │   │   └── repository/  
│   │       │   │       ├── WeatherRepository.kt  
│   │       │   │       └── ReportRepository.kt  
│   │       │   │  
│   │       │   ├── domain/  
│   │       │   │   └── model/  
│   │       │   │       ├── City.kt  
│   │       │   │       ├── Weather.kt  
│   │       │   │       └── Report.kt  
│   │       │   │  
│   │       │   ├── di/  
│   │       │   │   ├── NetworkModule.kt  
│   │       │   │   ├── DatabaseModule.kt  
│   │       │   │   └── RepositoryModule.kt  
│   │       │   │  
│   │       │   ├── ui/  
│   │       │   │   ├── screens/    
│   │       │   │   │   ├── weather/  
│   │       │   │   │   │   ├── WeatherScreen.kt  
│   │       │   │   │   │   └── WeatherViewModel.kt  
│   │       │   │   │   │  
│   │       │   │   │   ├── create/  
│   │       │   │   │   │   ├── CreateReportScreen.kt  
│   │       │   │   │   │   └── CreateReportViewModel.kt  
│   │       │   │   │   │  
│   │       │   │   │   ├── camera/  
│   │       │   │   │   │   ├── CameraScreen.kt  
│   │       │   │   │   │   └── CameraViewModel.kt  
│   │       │   │   │   │  
│   │       │   │   │   └── reports/  
│   │       │   │   │       ├── ReportsScreen.kt  
│   │       │   │   │       └── ReportsViewModel.kt  
│   │       │   │   │  
│   │       │   │   ├── navigation/  
│   │       │   │   │   └── NavGraph.kt  
│   │       │   │   │  
│   │       │   │   └── theme/  
│   │       │   │       ├── Color.kt  
│   │       │   │       ├── Theme.kt  
│   │       │   │       └── Type.kt  
│   │       │   │  
│   │       │   └── util/  
│   │       │       ├── ImageCompressor.kt  
│   │       │       └── FileManager.kt  
│   │       │  
│   │       ├── res/    
│   │       │   ├── drawable/             # App icons/graphics  
│   │       │   ├── mipmap-anydpi-v26/    # Launcher icons  
│   │       │   ├── values/               # Strings, colors, themes  
│   │       │   └── xml/                  # Backup rules, data extraction  
│   │       │  
│   │       └── AndroidManifest.xml       # App configuration    
│   │  
│   ├── build.gradle.kts                  # App-level Gradle config    
│   └── proguard-rules.pro                # ProGuard rules
│    
├── gradle/    
│   └── wrapper/                          # Gradle wrapper files    
│    
├── .gitignore                            # Git ignore rules    
├── build.gradle.kts                      # Project-level Gradle config    
├── settings.gradle.kts                   # Project settings    
├── gradle.properties                     # Gradle properties    
├── gradlew                               # Gradle wrapper script (Unix)    
├── gradlew.bat                           # Gradle wrapper script (Windows)    
└── README.md                             # Project documentation    


### Data Flow
UI (Composable)
↓ collects StateFlow
ViewModel
↓ calls suspend functions
Repository
↓ fetches from
API / Room Database

## Developer Judgment Challenge

### Problem
Handle in-progress report state across configuration changes (rotation) and process death without creating duplicate reports or losing data.

### Solution: SavedStateHandle in CreateReportViewModel

```kotlin
@HiltViewModel
class CreateReportViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: ReportRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(
        savedStateHandle.get<CreateReportUiState>("draft") 
            ?: CreateReportUiState(weather = /* from nav args */)
    )
    
    init {
        viewModelScope.launch {
            uiState.collect { state ->
                savedStateHandle["draft"] = state
            }
        }
    }
    
    fun saveReport() {
        // Save to Room
        // Clear draft ONLY after successful save
        savedStateHandle.remove<CreateReportUiState>("draft")
    }
}
```

### Why This Works
- **Weather data** stored in SavedStateHandle (not re-fetched)
- **Image URI** persists across rotation/process death
- **Notes** survive configuration changes
- **Draft cleared** only after successful database insertion
- **No duplicates** created on save

### Tradeoffs

**Pros:**
- Simple implementation (built into ViewModel)
- Handles both rotation and process death
- Automatic serialization by Android

**Cons:**
- Size limit (~1MB) - but weather + URI fits easily
- Data must be Parcelable/Serializable

**Alternative Considered:**
Room draft table - more complex, unnecessary for this use case. SavedStateHandle is sufficient.

### File Management
- Captured images: `cacheDir/captured_images/`
- Compressed images: `filesDir/compressed_images/`
- Temporary files cleaned after successful save
- Cache directory cleared on app uninstall

## API Integration

### Open-Meteo (No API Key Required)

**Geocoding (City Search)**
GET https://geocoding-api.open-meteo.com/v1/search?name={query}&count=5

**Weather Forecast**
GET https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}
&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m,surface_pressure

### Caching Strategy
City suggestions cached in-memory using `Map<String, List<City>>`. Cache persists for app session, cleared on restart.

## Setup & Run

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17 or higher
- Android SDK 24+ (API Level 24)
- Physical device or emulator

### Installation

1. **Clone the repository**
```bash
git clone https://github.com/ayushkumar789/WeatherSnap.git
cd WeatherSnap
```

2. **Open in Android Studio**
- File → Open → Select WeatherSnap folder
- Wait for Gradle sync

3. **Run the app**
- Connect device or start emulator
- Click Run button (▶) or press Shift+F10
- Grant camera permission when prompted

### Build Commands
```bash
# Debug build
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Clean build
./gradlew clean build
```

## Screenshots

### Weather Search
- City autocomplete with suggestions
- Weather card with metrics
- Loading/Error/Empty states

### Create Report
- Weather summary
- Photo capture preview
- Notes input

### Custom Camera
- Live camera preview
- Capture button
- CameraX implementation

### Saved Reports
- Report list with photos
- Weather snapshots
- Image compression details

## Testing Checklist

- [x] City autocomplete after 2+ characters
- [x] City suggestions cached
- [x] Weather loads correctly
- [x] Create Report enabled only with weather
- [x] Camera shows live preview
- [x] Image capture works
- [x] Compression reduces size significantly
- [x] Sizes display correctly
- [x] Notes save with report
- [x] Reports screen shows all data
- [x] Empty state displays properly
- [x] Rotation preserves in-progress report
- [x] Reports persist after restart
- [x] Navigation flows smoothly
- [x] Loading states animate
- [x] Error states show messages

## Design

- **Theme**: Dark with olive-lime accents
- **Colors**: 
  - Background: #1A1A1A
  - Surface: #2A2A2A
  - Primary: #A4B963 (Olive-lime)
  - Secondary: #5C8B8A (Teal)
  - Tertiary: #D4A574 (Amber)
- **Typography**: Material 3 defaults
- **Animations**: Fade, slide, expand transitions

## Minimum Requirements

- Android 7.0 (API 24) or higher
- Camera hardware
- Internet connection for weather data
- ~50MB storage for app + cached images

## Author

**Ayush Kumar Panigrahi**  
B.Tech Computer Science (Data Science) - Anurag University

- GitHub: [@ayushkumar789](https://github.com/ayushkumar789)
- LinkedIn: [ayush-kumar-panigrahi](https://linkedin.com/in/ayush-kumar-panigrahi)
- Portfolio: [ayushkumarpanigrahi.in](https://ayushkumarpanigrahi.in)

## License

This project was created as part of an Android internship assignment.

## Acknowledgments

- Open-Meteo for free weather API
- Anthropic for development assistance
- Android community for libraries and tools
