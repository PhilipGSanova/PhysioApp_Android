const config = require('../../config/appium-config');
const logger = require('../utils/Logger');

class BasePage {
    constructor(driver) {
        this.driver = driver;
    }

    /**
     * Find element by Text
     */
    async findByText(text) {
        return await this.driver.$(`android=new UiSelector().text("${text}")`);
    }

    /**
     * Find element by Accessibility ID (semantics contentDescription)
     */
    async findByLabel(label) {
        return await this.driver.$(`~${label}`);
    }

    /**
     * Wait for an element by Label to be displayed.
     * Falls back to text if provided.
     */
    async waitForDisplayed(label, timeout = 10000, fallbackText = null) {
        try {
            const el = await this.findByLabel(label);
            await el.waitForDisplayed({ timeout });
            return el;
        } catch (e) {
            if (fallbackText) {
                logger.info(`Label ~${label} not found, trying fallback text: "${fallbackText}"`);
                const el = await this.findByText(fallbackText);
                await el.waitForDisplayed({ timeout });
                return el;
            }
            throw e;
        }
    }

    async click(element) {
        await element.click();
    }

    async type(element, text) {
        // For Jetpack Compose TextFields, sometimes we need to click first
        await element.click();
        await element.setValue(text);

        // Hide keyboard if it remains open
        if (await this.driver.isKeyboardShown()) {
            await this.driver.hideKeyboard();
        }
    }

    async isDisplayed(element) {
        try {
            return await element.isDisplayed();
        } catch (e) {
            return false;
        }
    }
}

module.exports = BasePage;
