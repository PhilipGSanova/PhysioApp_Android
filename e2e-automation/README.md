# PhysioApp Native Android E2E Framework

A professional, enterprise-grade E2E automation framework for **Native Android (Kotlin/Jetpack Compose)** using Appium 2.x, Mocha, and Chai.

## 🚀 Features
- **Native Compose Support**: Leveraging `mergeDescendants` semantics for 100% reliable element discovery.
- **High-Scale Testing**: Pre-configured suites for 1000+ automated scenarios per module.
- **Comprehensive Reporting**: 
  - **Excel**: 4-sheet detailed summary (`ExecutionReport.xlsx`).
  - **CSV**: Massive 1000-record data dumps for functional, stress, and security audits.
  - **HTML**: Interactive Mochawesome reports with charts and failure analysis.
- **Advanced Utilities**: 
  - Automated **MediaPipe** hand landmark validation.
  - Custom **Appium Launcher** for seamless environment setup.
  - Automatic **Failure Handling** (Screenshots + Logs).

## 📂 Project Structure
- `config/`: Appium capabilities and `.env` management.
- `src/driver/`: Session initialization and `UiAutomator2` management.
- `src/pages/`: Page Object Model (POM) mapping:
  - `SplashScreen`: App entry and bypass logic.
  - `SignInScreen`: Multi-role authentication.
  - `PatientDashboard`: Exercise lists and progress tracking.
  - `DoctorDashboard`: Patient management and assignment lists.
  - `PatientDetailsScreen`: Deep-dive into patient medical history.
  - `ExerciseScreen`: Camera activation and AI landmark tracking.
- `src/utils/`: Excel reporters, Winston logger, and gesture helpers.
- `test/`: 
  - `auth.test.js`: Core login/logout validation.
  - `appium_e2e_1000test.js`: Full functional regression (1000 cases).
  - `load_stress_1000test.js`: Performance & memory stress (1000 cases).
  - `vulnerability_1000test.js`: Security & injection audits (1000 cases).

## 🛠 Setup
1. **Install Dependencies**:
   ```powershell
   cd e2e-automation
   npm install
   ```
2. **Environment Configuration**:
   - Ensure your `.env` file matches your local Android SDK path and APK location.
3. **Start Appium Server**:
   ```powershell
   npm run appium
   ```
   *This script automatically configures ANDROID_HOME for the session.*

## 🧪 Running Tests
Open a second terminal in the `e2e-automation` directory:

| Suite Type | Command |
| :--- | :--- |
| **Full Regression** | `npm test` |
| **Functional (1000)** | `npx mocha test/appium_e2e_1000test.js` |
| **Load/Stress (1000)** | `npx mocha test/load_stress_1000test.js` |
| **Vulnerability (1000)** | `npx mocha test/vulnerability_1000test.js` |

## 📊 Reporting & Evidence
- **Detailed CSVs**: Found in `reports/` (e.g., `appium_e2e_1000_FULL.csv`).
- **Mochawesome**: Run `npm run report` to generate `mochawesome-report/index.html`.
- **Failures**: Screenshots are automatically saved to `screenshots/` on any test failure.

## 🔑 Test Credentials
| Role | Email | Password |
| :--- | :--- | :--- |
| **Patient** | `yaswini.v20@gmail.com` | `123` |
| **Doctor** | `user4@doctor.com` | `123` |

## 💡 Troubleshooting
### Permission Denial (WRITE_SECURE_SETTINGS)
If Appium cannot modify hidden API policies, run:
```powershell
adb shell pm grant io.appium.settings android.permission.WRITE_SECURE_SETTINGS
```
The framework is pre-configured with `ignoreHiddenApiPolicyError: true` to minimize this requirement.
