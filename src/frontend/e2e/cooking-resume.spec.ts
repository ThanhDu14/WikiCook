import { expect, test } from '@playwright/test';

// Measure rendered colors after both Tailwind and the shared .wk-dialog rules apply.
function luminance(rgb: string) {
  const [r, g, b] = rgb.match(/\d+/g)!.map(value => {
    const c = Number(value) / 255;
    return c <= 0.04045 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4;
  });
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}

for (const colorScheme of ['light', 'dark'] as const) {
  for (const device of ['desktop', '@phone']) {
    test(`SCRUM-148 resume prompt stays legible in ${colorScheme} mode on ${device}`, async ({ page }) => {
      await page.emulateMedia({ colorScheme });
      await page.route('**/api/v1/**', route => {
        if (!route.request().url().endsWith('/recipes/148')) return route.fulfill({ status: 401, json: {} });
        return route.fulfill({ json: {
          id: 148, status: 'PUBLISHED', title: 'Canh rau', servings: 2, ingredientGroups: [],
          steps: ['Rửa rau', 'Đun nước', 'Cho rau vào'].map((content, index) => ({
            position: index + 1, content, timerSeconds: null, imageUrls: [],
          })),
        } });
      });
      await page.goto('/cooking/148');
      const step = page.getByLabel('Chuyển đến bước');
      await step.selectOption('2');
      await expect(step).toHaveValue('2');
      await page.reload();

      const dialog = page.getByRole('dialog', { name: /Bước 3/ });
      await expect(dialog).toBeVisible();
      const colors = await dialog.locator('.wk-dialog').evaluate(panel => ({
        background: getComputedStyle(panel).backgroundColor,
        title: getComputedStyle(panel.querySelector('h2')!).color,
        description: getComputedStyle(panel.querySelector('p')!).color,
      }));
      const bg = luminance(colors.background);
      for (const name of ['title', 'description'] as const) {
        const fg = luminance(colors[name]);
        const contrast = (Math.max(fg, bg) + 0.05) / (Math.min(fg, bg) + 0.05);
        expect.soft(contrast, name).toBeGreaterThanOrEqual(4.5);
      }

      const resume = dialog.getByRole('button', { name: 'Tiếp tục' });
      await expect(resume).toBeFocused();
      await resume.click();
      await expect(step).toHaveValue('2');
      await page.reload();
      await dialog.getByRole('button', { name: 'Bắt đầu lại' }).click();
      await expect(step).toHaveValue('0');
    });
  }
}
