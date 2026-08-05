class GestureUtils {
    constructor(driver) {
        this.driver = driver;
    }

    async swipeUp() {
        const size = await this.driver.getWindowSize();
        const startX = size.width / 2;
        const startY = size.height * 0.8;
        const endY = size.height * 0.2;

        await this.driver.touchAction([
            { action: 'press', x: startX, y: startY },
            { action: 'wait', ms: 500 },
            { action: 'moveTo', x: startX, y: endY },
            { action: 'release' }
        ]);
    }

    async scrollIntoView(finder) {
        await this.driver.execute('flutter:scrollIntoView', finder, { alignment: 0.1 });
    }

    async tap(finder) {
        await this.driver.elementClick(finder);
    }
}

module.exports = GestureUtils;
