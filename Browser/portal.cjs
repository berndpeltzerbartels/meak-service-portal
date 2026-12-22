const assert = require('node:assert/strict');
const { mkdirSync } = require('node:fs');
const { chromium } = require('playwright');

const password = process.env.DEMO_PASSWORT;
assert(password, 'Set DEMO_PASSWORT to the demo password before running this test.');
const title = 'Verbindungsabbrüche im Büro';
const reply = 'Wir prüfen die Leitung heute um 15 Uhr.';
const portal = 'http://localhost:18702/index.html';
mkdirSync('screens', { recursive: true });

async function login(browser, username, forbidden, mobile = false) {
    // Each new page has its own browser context and cookies.
    const page = await browser.newPage({
        locale: 'de-DE',
        viewport: mobile ? { width: 390, height: 844 } : { width: 1320, height: 880 }
    });
    page.setDefaultTimeout(10000);
    await page.goto(portal);
    await page.getByText('Zentrale Anmeldung', { exact: true }).first().waitFor();
    assert.equal(new URL(page.url()).port, '18701');
    if (username === 'anna.keller') await page.screenshot({path: 'screens/login.png'});
    await page.fill('#username', username);
    await page.fill('#password', password);
    const [model] = await Promise.all([
        page.waitForResponse(r => new URL(r.url()).port === '18703' &&
            r.url().includes('/frontlet/model') && r.ok()),
        page.click('button[type=submit]')
    ]);
    await page.locator('.card').first().waitFor();
    assert.equal(new URL(page.url()).port, '18702');
    if (forbidden) {
        assert(!(await model.text()).includes(forbidden));
        assert.equal(await page.locator('#ticketId').count(), 0);
    }
    return page;
}

async function run(browser) {
    const anna = await login(browser, 'anna.keller', 'Software-Update fehlgeschlagen');
    const ben = await login(browser, 'ben.wagner', 'Router startet nicht mehr', true);
    const support = await login(browser, 'lea.brandt');
    if (!process.argv.includes('--after-restart')) {
        const previous = await support.locator('.card').count();
        await anna.fill('#betreff', title);
        await anna.fill('#beschreibung', 'Die Verbindung bricht seit Montag immer wieder ab.');
        await anna.getByText('Ticket absenden', {exact: true}).click();
        await support.locator('.card').nth(previous).waitFor();
        const option = support.locator('#ticketId option').filter({hasText: title}).first();
        const id = await option.getAttribute('value');
        await support.selectOption('#ticketId', id);
        await support.fill('#text', reply);
        await support.getByText('Antwort senden', {exact: true}).click();
        await anna.locator('#ticket-' + id).filter({hasText: reply}).waitFor();
    }
    for (const [view, page] of Object.entries({anna, ben, support})) {
        if (page === ben) {
            assert(!(await page.innerText('body')).includes(title));
        } else {
            await page.locator('.card').filter({hasText: title}).filter({hasText: reply}).first().waitFor();
        }
        assert(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
        await page.screenshot({path: 'screens/' + view + '.png', fullPage: true});
    }
}

(async () => {
    const browser = await chromium.launch();
    try { await run(browser); } finally { await browser.close(); }
})().catch(error => { console.error(error.message); process.exitCode = 1; });
