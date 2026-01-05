# Harvy's - Luxury Costume Rental Android Application

<div align="center">
  <h3>🎭 Location de Costumes de Luxe 🎭</h3>
  <p>A professional Android application for luxury costume rental services</p>
</div>

---

## 📱 Application Information

- **App Name:** Harvy's
- **Package Name:** `com.costume.rental.app`
- **Language:** Java (100%)
- **Min SDK:** 21 (Android 5.0 Lollipop)
- **Target SDK:** 35 (Android 15)
- **Architecture:** MVVM (Model-View-ViewModel)

---

## ✨ Features

### 🔐 Authentication
- User registration and login
- Secure session management with SharedPreferences
- Role-based access control (User / Admin)

### 🏠 Home Screen
- Browse costume catalog in elegant grid layout
- Real-time search and filtering
- Pull-to-refresh functionality
- Beautiful costume cards with images, pricing, and availability

### 👗 Costume Details
- Full costume information display
- High-quality image viewing
- Price per day information
- Availability status with visual indicators
- Direct rental booking

### 📅 Rental Management
- Interactive date picker for rental start date
- Number of days selection
- Real-time total price calculation
- Rental submission to backend
- Success/error feedback

### 📦 My Rentals
- View all user rental history
- Rental status tracking (en location / retourné)
- Rental dates and duration display
- Total price information

### 👤 Profile
- User information display
- Admin panel access (for admin users)
- Logout functionality

### 🛠 Admin Panel (Admin Only)
- Add new costumes
- Delete existing costumes
- Role verification and access control
- Costume management dashboard

---

## 🏗 Architecture

### MVVM Pattern
```
app/
├── model/           # Data models with Gson annotations
│   ├── User.java
│   ├── Costume.java (Parcelable)
│   ├── Rental.java
│   └── ApiResponse.java
│
├── network/         # Retrofit configuration
│   ├── ApiService.java
│   └── RetrofitClient.java
│
├── repository/      # Repository pattern for data operations
│   ├── AuthRepository.java
│   ├── CostumeRepository.java
│   └── RentalRepository.java
│
├── viewmodel/       # ViewModels with LiveData
│   ├── AuthViewModel.java
│   ├── CostumeViewModel.java
│   └── RentalViewModel.java
│
├── ui/              # User interface components
│   ├── auth/        # Login, Register
│   ├── home/        # HomeFragment, CostumeAdapter
│   ├── detail/      # CostumeDetailActivity
│   ├── rental/      # RentalActivity
│   ├── myrentals/   # MyRentalsFragment, RentalsAdapter
│   ├── profile/     # ProfileFragment
│   ├── admin/       # AdminActivity, Adapters, Dialogs
│   └── MainActivity.java
│
└── utils/           # Utility classes
    ├── SessionManager.java
    └── Constants.java
```

---

## 🎨 UI/UX Design

### Color Palette (Luxury Theme)
- **Primary:** Dark Blue (`#0A1929`, `#1E3A5F`)
- **Accent:** Gold (`#D4AF37`, `#F4D03F`)
- **Background:** Black/White (with dark mode support)
- **Status Colors:** Green (available), Red (unavailable)

### Design Features
- Material Design 3 components
- Elegant card-based layouts
- Smooth animations and transitions
- Professional typography
- Light and Dark mode support
- French language interface

---

## 🌐 Backend Integration

### API Endpoints

#### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login

#### Costumes
- `GET /api/costumes` - Get all costumes
- `GET /api/costumes/{id}` - Get costume details
- `POST /api/costumes` - Create costume (Admin)
- `PUT /api/costumes/{id}` - Update costume (Admin)
- `DELETE /api/costumes/{id}` - Delete costume (Admin)

#### Rentals
- `GET /api/rentals` - Get user's rentals
- `POST /api/rentals` - Create new rental

### Configuration

**Update Backend URL:**
Edit `app/src/main/java/com/costume/rental/app/utils/Constants.java`:

```java
public static final String BASE_URL = "http://YOUR_IP_ADDRESS:5000";
```

For Android Emulator (localhost):
```java
public static final String BASE_URL = "http://10.0.2.2:5000";
```

For Physical Device:
```java
public static final String BASE_URL = "http://192.168.X.X:5000";
```

---

## 📦 Dependencies

### Core Libraries
- **AndroidX AppCompat:** 1.6.1
- **Material Design Components:** 1.11.0
- **ConstraintLayout:** 2.1.4

### Networking
- **Retrofit:** 2.9.0
- **Gson Converter:** 2.9.0
- **OkHttp Logging Interceptor:** 4.11.0

### Image Loading
- **Glide:** 4.16.0

### Architecture Components
- **Lifecycle ViewModel:** 2.7.0
- **Lifecycle LiveData:** 2.7.0

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 8 or higher
- Android SDK API 35
- Flask backend server running

### Installation Steps

1. **Clone or Open the Project**
   ```
   Open Android Studio → Open → Navigate to Harvys folder
   ```

2. **Gradle Sync**
   - Android Studio will automatically start Gradle sync
   - Wait for dependencies to download

3. **Configure Backend URL**
   - Open `Constants.java`
   - Update `BASE_URL` with your Flask backend address

4. **Run the Application**
   - Connect an Android device or start an emulator
   - Click Run (▶) or `Shift + F10`

---

## 📱 Running on Device

### Android Emulator
```
Base URL: http://10.0.2.2:5000
```

### Physical Device
1. Ensure device and computer are on same Wi-Fi network
2. Find your computer's IP address:
   - Windows: `ipconfig`
   - Mac/Linux: `ifconfig`
3. Update Base URL: `http://YOUR_IP:5000`

---

## 🔒 Security

- Network Security Configuration allows HTTP for local development
- Authentication token automatically added to API requests
- Session management with SharedPreferences
- Role-based access control for admin features

---

## 🌍 Localization

- **Default Language:** French
- All UI strings defined in `strings.xml`
- Easy to add additional languages

---

## 🎯 Key Features Highlights

✅ Complete authentication flow  
✅ Elegant costume browsing with search  
✅ Detailed costume information display  
✅ Interactive rental booking system  
✅ Personal rental history tracking  
✅ Admin dashboard for costume management  
✅ Professional luxury-themed UI  
✅ Light and Dark mode support  
✅ Offline-friendly session management  
✅ Error handling and user feedback  

---

## 📊 Screen Flow

```
Login/Register → Main (Bottom Navigation)
                    ↓
    ┌───────────────┼───────────────┐
    ↓               ↓               ↓
  Home          My Rentals      Profile
    ↓                               ↓
Costume Detail               Admin Panel
    ↓                        (Admin Only)
Rental Form
    ↓
Rental Success
```

---

## 🛠 Troubleshooting

### Common Issues

**1. Cannot connect to backend**
- Verify backend server is running
- Check BASE_URL in Constants.java
- Ensure firewall allows connections
- For emulator, use 10.0.2.2 instead of localhost

**2. Images not loading**
- Check internet permission in AndroidManifest
- Verify image URLs from backend are valid
- Check network security configuration

**3. Gradle sync failed**
- Check internet connection
- File → Invalidate Caches → Restart
- Update Android Studio to latest version

---

## 👨‍💻 Development Notes

### Code Quality
- Clean architecture with MVVM pattern
- Separation of concerns
- Repository pattern for data management
- LiveData for reactive UI updates
- Proper error handling

### Best Practices
- Material Design guidelines
- Consistent naming conventions
- Commented code for clarity
- Modular and reusable components

---

## 📄 License

This project is for educational purposes as a final-year project.

---

## 🎓 Final Year Project

This application was designed and developed as a complete, professional Android application suitable for academic evaluation and demonstration.

**Project Type:** Final Year University Project  
**Domain:** Mobile Application Development  
**Technologies:** Java, Android SDK, Retrofit, MVVM Architecture  

---

## 📧 Support

For questions about backend integration or configuration, please ensure:
1. Backend API is accessible
2. All endpoints match the expected format
3. Authentication returns user data with `id`, `name`, `email`, `role`, and `token`

---

<div align="center">
  <p>Made with ❤️ for luxury costume rental services</p>
  <p><strong>Harvy's - Where elegance meets convenience</strong></p>
</div>
