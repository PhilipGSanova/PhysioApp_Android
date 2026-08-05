const BasePage = require('./BasePage');

class PatientDetailsScreen extends BasePage {
    get header() {
        return this.findByLabel('patient_details_header');
    }

    async isLoaded() {
        try {
            const element = await this.waitForDisplayed('patient_details_header', 10000);
            return await this.isDisplayed(element);
        } catch (e) {
            return false;
        }
    }
}

module.exports = PatientDetailsScreen;
