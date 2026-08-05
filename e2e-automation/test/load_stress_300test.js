const DriverFactory = require('../src/driver/DriverFactory');
const logger = require('../src/utils/Logger');
const FailureHandler = require('../src/utils/FailureHandler');
const SplashScreen = require('../src/pages/SplashScreen');
const SignInScreen = require('../src/pages/SignInScreen');
const PatientDashboard = require('../src/pages/PatientDashboard');
const ExerciseScreen = require('../src/pages/ExerciseScreen');

describe('Load & Stress Performance - 300 Scenarios', function () {
    this.timeout(0);
    let driver;
    let splashScreen, signInScreen, patientDashboard, exerciseScreen;

    const PERFORMANCE_THRESHOLD_MS = 3000;

    before(async function () {
        driver = await DriverFactory.createDriver();
        splashScreen = new SplashScreen(driver);
        signInScreen = new SignInScreen(driver);
        patientDashboard = new PatientDashboard(driver);
        exerciseScreen = new ExerciseScreen(driver);
    });

    after(async function () {
        await DriverFactory.quitDriver();
    });

    for (let i = 1; i <= 300; i++) {
        it(`Performance Scenario #${i}: Stress Testing App Components`, async function () {
            const startTime = Date.now();
            try {
                logger.info(`Starting Stress Iteration #${i}`);

                // Rapid navigation
                await splashScreen.clickGetStarted();

                // Repetitive Login/Logout simulation
                await signInScreen.login('stress_test@physio.com', 'StressPass123');

                // Sustained camera usage / heavy polling
                if (i % 5 === 0) {
                    await exerciseScreen.startExercise();
                    logger.info('Simulating sustained camera active state for 2 seconds...');
                    await driver.pause(2000);
                }

                // Tracking duration
                const duration = Date.now() - startTime;
                logger.info(`Iteration #${i} duration: ${duration}ms`);

                if (duration > PERFORMANCE_THRESHOLD_MS) {
                    logger.warn(`PERFORMANCE WARNING: Scenario #${i} took ${duration}ms, exceeding threshold of ${PERFORMANCE_THRESHOLD_MS}ms`);
                }

            } catch (error) {
                await FailureHandler.handle(driver, `Stress_Scenario_${i}`);
                throw error;
            }
        });
    }
});
