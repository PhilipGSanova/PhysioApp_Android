const BasePage = require('./BasePage');
const logger = require('../utils/Logger');

class SignInScreen extends BasePage {
    get emailField() { return this.findByLabel('email_input'); }
    get passwordField() { return this.findByLabel('password_input'); }
    get loginButton() { return this.findByLabel('login_button'); }

    async login(email, password) {
        logger.info(`Entering credentials for: ${email}`);
        const emailEl = await this.waitForDisplayed('email_input', 10000, 'Email');
        const passwordEl = await this.waitForDisplayed('password_input', 5000, 'Password');
        const loginBtn = await this.waitForDisplayed('login_button', 5000, 'Sign In');

        await this.type(emailEl, email);
        await this.type(passwordEl, password);
        await this.click(loginBtn);
        logger.info('Login button clicked.');
    }
}

module.exports = SignInScreen;
