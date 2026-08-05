const BasePage = require('./BasePage');

class ExerciseScreen extends BasePage {
    get startButton() { return this.findByLabel('exercise_start_button'); }
    get cameraPreview() { return this.findByLabel('camera_preview'); }

    async startExercise() {
        const btn = await this.waitForDisplayed('exercise_start_button', 10000, 'Start Exercise');
        await this.click(btn);
    }

    async isCameraActive() {
        try {
            const preview = await this.waitForDisplayed('camera_preview', 10000);
            return await this.isDisplayed(preview);
        } catch (e) {
            return false;
        }
    }
}

module.exports = ExerciseScreen;
