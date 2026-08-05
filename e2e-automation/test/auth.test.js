const DriverFactory = require('../src/driver/DriverFactory');
const SplashScreen = require('../src/pages/SplashScreen');
const SignInScreen = require('../src/pages/SignInScreen');
const PatientDashboard = require('../src/pages/PatientDashboard');
const DoctorDashboard = require('../src/pages/DoctorDashboard');
const { expect } = require('chai');
const FailureHandler = require('../src/utils/FailureHandler');
const logger = require('../src/utils/Logger');

describe('Authentication Tests', function () {
    let driver;
    let splashScreen;
    let signInScreen;

    beforeEach(async function () {
        this.timeout(120000);
        logger.info('Starting Authentication Test Session');
        driver = await DriverFactory.createDriver();
        splashScreen = new SplashScreen(driver);
        signInScreen = new SignInScreen(driver);
    });

    afterEach(async function () {
        if (this.currentTest.state === 'failed') {
            const error = this.currentTest.err;
            logger.error(`Test Error: ${error.message}`);
            await FailureHandler.handle(driver, this.currentTest.title);
        }
        await DriverFactory.quitDriver();
    });

    it('should login successfully as a Patient', async function () {
        this.timeout(60000);
        logger.info('Executing: should login successfully as a Patient');

        await splashScreen.clickGetStarted();
        await signInScreen.login('yaswini.v20@gmail.com', '123');

        const dashboard = new PatientDashboard(driver);
        const isLoaded = await dashboard.isLoaded();
        expect(isLoaded, 'Patient Dashboard should be loaded after login').to.be.true;
    });

    it('should login successfully as a Doctor', async function () {
        this.timeout(60000);
        logger.info('Executing: should login successfully as a Doctor');

        await splashScreen.clickGetStarted();
        await signInScreen.login('user4@doctor.com', '123');

        const dashboard = new DoctorDashboard(driver);
        const isLoaded = await dashboard.isLoaded();
        expect(isLoaded, 'Doctor Dashboard should be loaded after login').to.be.true;
    });
});
