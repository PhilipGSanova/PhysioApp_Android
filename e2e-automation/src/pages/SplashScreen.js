const BasePage = require('./BasePage');

class SplashScreen extends BasePage {
    get getStartedButton() { return this.findByLabel('get_started_button'); }

    async clickGetStarted() {
        const btn = await this.waitForDisplayed('get_started_button', 15000, 'Get Started');
        await this.click(btn);
    }
}

module.exports = SplashScreen;
