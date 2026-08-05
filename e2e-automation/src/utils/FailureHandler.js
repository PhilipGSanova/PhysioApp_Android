const logger = require('./Logger');
const fs = require('fs');
const path = require('path');

class FailureHandler {
    static async handle(driver, testName) {
        try {
            const screenshotDir = path.join(process.cwd(), 'screenshots');
            if (!fs.existsSync(screenshotDir)) {
                fs.mkdirSync(screenshotDir);
            }

            const screenshot = await driver.takeScreenshot();
            const fileName = `${testName.replace(/ /g, '_')}_failed.png`;
            const filePath = path.join(screenshotDir, fileName);

            fs.writeFileSync(filePath, screenshot, 'base64');
            logger.error(`Test Failed: ${testName}. Screenshot saved at ${filePath}`);
        } catch (error) {
            logger.error(`Failed to capture screenshot for ${testName}: ${error.message}`);
        }
    }
}

module.exports = FailureHandler;
