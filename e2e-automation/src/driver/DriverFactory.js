const { remote } = require('webdriverio');
const config = require('../../config/appium-config');
const logger = require('../utils/Logger');

class DriverFactory {
    static async createDriver() {
        logger.info(`Initializing driver for Native Android: ${config.android['appium:deviceName']}`);
        const opts = {
            hostname: config.server.host,
            port: config.server.port,
            capabilities: config.android
        };
        this.driver = await remote(opts);
        return this.driver;
    }

    static async quitDriver() {
        if (this.driver) {
            await this.driver.deleteSession();
        }
    }
}

module.exports = DriverFactory;
