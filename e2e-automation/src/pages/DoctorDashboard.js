const BasePage = require('./BasePage');

class DoctorDashboard extends BasePage {
    get welcomeMessage() {
        return this.findByLabel('dashboard_header');
    }

    async isLoaded() {
        try {
            const element = await this.waitForDisplayed('dashboard_header', 10000, 'Available Exercises');
            return await this.isDisplayed(element);
        } catch (e) {
            return false;
        }
    }
}

module.exports = DoctorDashboard;
