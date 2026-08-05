const path = require('path');
require('dotenv').config({ path: path.join(__dirname, '../.env') });

// Dynamically resolve APK path to handle local (Windows) vs CI (Linux/macOS)
const resolveApkPath = (inputPath) => {
    if (!inputPath) return null;
    if (path.isAbsolute(inputPath)) return inputPath;
    return path.join(__dirname, '../../', inputPath);
};

const config = {
    android: {
        platformName: 'Android',
        'appium:automationName': 'UiAutomator2',
        'appium:deviceName': process.env.DEVICE_NAME || 'emulator-5554',
        'appium:app': resolveApkPath(process.env.APK_PATH) || resolveApkPath('app/build/outputs/apk/debug/app-debug.apk'),
        'appium:appPackage': process.env.APP_PACKAGE || 'com.example.physioappvii',
        'appium:appActivity': process.env.APP_ACTIVITY || '.MainActivity',
        'appium:noReset': false,
        'appium:fullReset': false,
        'appium:androidInstallTimeout': 90000,
        'appium:adbExecTimeout': 60000,
        'appium:ignoreHiddenApiPolicyError': true,
        'appium:newCommandTimeout': 300
    },
    server: {
        host: process.env.APPIUM_HOST || 'localhost',
        port: parseInt(process.env.APPIUM_PORT) || 4723,
    }
};

module.exports = config;
