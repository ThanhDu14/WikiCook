# Instructions

- Following Playwright test failed.
- Explain why, be concise, respect Playwright best practices.
- Provide a snippet of code with the fix, if possible.

# Test info

- Name: recipe-detail.spec.ts >> retry by keyboard moves focus to the recovered recipe heading
- Location: e2e/recipe-detail.spec.ts:176:1

# Error details

```
Error: expect(locator).toBeVisible() failed

Locator: getByRole('button', { name: 'Thử lại', exact: true })
Expected: visible
Timeout: 5000ms
Error: element(s) not found

Call log:
  - Expect "toBeVisible" getByRole('button', { name: 'Thử lại', exact: true }) with timeout 5000ms
  - waiting for getByRole('button', { name: 'Thử lại', exact: true })

```

```yaml
- link "Bỏ qua đến nội dung chính":
  - /url: "#main-content"
- banner:
  - link "WikiCook":
    - /url: /
    - text: Wiki Cook
  - navigation "Điều hướng chính":
    - link "Khám phá":
      - /url: /
    - link "Thực đơn":
      - /url: /meal-planner
    - link "Đi chợ":
      - /url: /shopping-list
    - link "Đã lưu":
      - /url: /saved
  - textbox "Tìm kiếm" [disabled]:
    - /placeholder: Tìm món, nguyên liệu…
  - link "Viết công thức":
    - /url: /recipes/new
  - button "Thông báo" [disabled]
  - link "Tài khoản của tôi":
    - /url: /profile
- main:
  - navigation "Vị trí":
    - link "Khám phá":
      - /url: /
    - link "Món kho":
      - /url: /search?category=mon-kho
    - text: Gà kho gừng
  - img "Gà kho gừng"
  - paragraph: Món kho · Việt Nam
  - heading "Gà kho gừng" [level=1]
  - text: 25 phút Dễ 3 phần Chưa có đánh giá
  - paragraph: Sơ chế 10 phút · Nấu 15 phút
  - paragraph:
    - text: "Nguồn:"
    - link "Nguồn mẫu":
      - /url: https://source.example.test/recipe
  - paragraph: Món kho cho bữa cơm gia đình.
  - link "Bắt đầu nấu":
    - /url: /cooking/101
  - button "Thêm vào thực đơn"
  - button "Lưu công thức"
  - button "Lưu vào bộ sưu tập"
  - heading "Nguyên liệu" [level=2]
  - button "Bớt khẩu phần"
  - status: 3 người
  - button "Thêm khẩu phần"
  - heading "Phần kho" [level=3]
  - list "Phần kho":
    - listitem:
      - checkbox "500 g Thịt gà"
      - text: 500 g Thịt gà
      - paragraph: Chặt miếng
    - listitem:
      - checkbox "1 củ Gừng"
      - text: 1 củ Gừng
  - list:
    - listitem:
      - checkbox "Muối vừa đủ (tùy chọn)"
      - text: Muối vừa đủ (tùy chọn)
  - paragraph: Nguyên liệu tùy chọn không được thêm vào danh sách đi chợ.
  - button "Thêm vào danh sách đi chợ"
  - region "Dụng cụ":
    - heading "Dụng cụ" [level=2]
    - list:
      - listitem: Nồi
  - region "Các bước":
    - heading "Các bước" [level=2]
    - list:
      - listitem:
        - heading "Sơ chế" [level=3]
        - paragraph: Ướp gà với gừng.
        - text: ⏱ 1 phút 30 giây
        - img "Bước 1 – ảnh 1"
  - region "Video":
    - heading "Video" [level=2]
    - iframe
  - paragraph:
    - text: "Nguồn:"
    - link "Nguồn mẫu":
      - /url: https://source.example.test/recipe
  - region "Đánh giá":
    - heading "Đánh giá" [level=2]
    - region "Đánh giá công thức":
      - complementary:
        - strong: Chưa có điểm
        - paragraph: Điểm trung bình hiện khi có đánh giá đầu tiên.
      - heading "Chưa có đánh giá nào" [level=2]
      - paragraph: Hãy là người đầu tiên chia sẻ trải nghiệm!
      - button "Viết đánh giá"
- contentinfo:
  - link "WikiCook":
    - /url: /
    - text: Wiki Cook
  - text: Công thức nấu ăn do cộng đồng biên soạn
  - navigation "Liên kết chân trang": Giới thiệu Quy tắc cộng đồng Điều khoản Quyền riêng tư
  - status: "Backend: hoạt động"
```

# Test source

```ts
  83  | async function trap(page: Page, dialog: Locator) {
  84  |   await expect.poll(() => dialog.evaluate(node => node.contains(document.activeElement))).toBe(true);
  85  |   for (const key of ['Tab', 'Shift+Tab']) for (let i = 0; i < 14; i++) {
  86  |     await page.keyboard.press(key);
  87  |     expect(await dialog.evaluate(node => node.contains(document.activeElement))).toBe(true);
  88  |   }
  89  | }
  90  | 
  91  | test('normal detail, cover/step image and video fit 360 px @phone', async ({ page }, info) => {
  92  |   await setup(page);
  93  |   await page.goto('/recipes/101');
  94  |   await expect(page.getByRole('heading', { name: 'Gà kho gừng', level: 1 })).toBeVisible();
  95  |   await expect(page.getByRole('img', { name: 'Bước 1 – ảnh 1' })).toBeVisible();
  96  |   await capture(page, info, 'normal-360');
  97  |   await noOverflow(page);
  98  |   for (const target of [page.getByRole('img', { name: 'Gà kho gừng' }), page.getByRole('img', { name: 'Bước 1 – ảnh 1' }), page.getByTitle('Video: Gà kho gừng')]) {
  99  |     const b = await target.boundingBox();
  100 |     expect(b!.x).toBeGreaterThanOrEqual(0); expect(b!.x + b!.width).toBeLessThanOrEqual(360);
  101 |   }
  102 | });
  103 | 
  104 | test('maximum-length unbroken recipe text wraps inside 360 px @phone', async ({ page }, info) => {
  105 |   await setup(page, recipe(true));
  106 |   await page.goto('/recipes/101');
  107 |   await expect(page.getByRole('heading', { level: 1, name: 'C'.repeat(100) })).toBeVisible();
  108 |   await capture(page, info, 'long-content-360');
  109 |   await noOverflow(page);
  110 |   const nodes = page.locator('.wx-detail h1, .wx-detail__desc, .wx-step__body, .wx-detail .wx-panel');
  111 |   for (const node of await nodes.all()) {
  112 |     const b = await node.boundingBox(); expect(b!.x + b!.width).toBeLessThanOrEqual(360);
  113 |     expect(await node.evaluate(n => n.scrollWidth <= n.clientWidth + 1)).toBe(true);
  114 |   }
  115 | });
  116 | 
  117 | test('long import dialog fits 360 px and traps/restores keyboard focus @phone', async ({ page }, info) => {
  118 |   await setup(page, recipe(true));
  119 |   await page.goto('/recipes/101');
  120 |   const opener = page.getByRole('button', { name: 'Thêm vào danh sách đi chợ', exact: true });
  121 |   await expect(opener).toBeVisible(); await tabTo(page, opener); await page.keyboard.press('Enter');
  122 |   const dialog = page.getByRole('dialog', { name: 'Thêm vào danh sách đi chợ' });
  123 |   await expect(dialog).toBeVisible(); await capture(page, info, 'import-360');
  124 |   const b = await dialog.boundingBox();
  125 |   expect(b!.x).toBeGreaterThanOrEqual(0); expect(b!.x + b!.width).toBeLessThanOrEqual(360);
  126 |   expect(await dialog.evaluate(n => n.scrollWidth <= n.clientWidth + 1)).toBe(true);
  127 |   await trap(page, dialog); await page.keyboard.press('Escape');
  128 |   await expect(dialog).toHaveCount(0); await expect(opener).toBeFocused();
  129 | });
  130 | 
  131 | test('keyboard reaches servings/checklist/save/import/plan controls and returns from dialogs', async ({ page }) => {
  132 |   const calls = await setup(page);
  133 |   await page.goto('/recipes/101');
  134 |   const plus = page.getByRole('button', { name: 'Thêm khẩu phần' });
  135 |   await expect(plus).toBeVisible(); await tabTo(page, plus);
  136 |   expect(await plus.evaluate(n => getComputedStyle(n).outlineStyle)).not.toBe('none');
  137 |   await page.keyboard.press('Enter'); await expect(page.getByText('3,5 người', { exact: true })).toBeVisible();
  138 |   const check = page.getByRole('checkbox', { name: /Thịt gà/ });
  139 |   await tabTo(page, check); await page.keyboard.press('Space'); await expect(check).toBeChecked();
  140 |   const save = page.getByRole('button', { name: 'Lưu công thức', exact: true });
  141 |   await tabTo(page, save); await page.keyboard.press('Enter');
  142 |   await expect(page.getByRole('button', { name: 'Đã lưu', exact: true })).toHaveAttribute('aria-pressed', 'true');
  143 |   expect(calls.saves).toBe(1);
  144 |   const opener = page.getByRole('button', { name: 'Thêm vào danh sách đi chợ', exact: true });
  145 |   await tabTo(page, opener); await page.keyboard.press('Enter');
  146 |   const dialog = page.getByRole('dialog', { name: 'Thêm vào danh sách đi chợ' });
  147 |   await expect(dialog).toBeVisible(); await trap(page, dialog); await page.keyboard.press('Escape');
  148 |   await expect(dialog).toHaveCount(0); await expect(opener).toBeFocused();
  149 |   await page.keyboard.press('Enter'); await expect(dialog).toBeVisible();
  150 |   await expect(dialog.getByText('3,5 người', { exact: true })).toBeVisible();
  151 |   await tabTo(page, dialog.getByRole('checkbox', { name: 'Gừng' })); await page.keyboard.press('Space');
  152 |   await tabTo(page, dialog.getByRole('button', { name: 'Thêm 1 món', exact: true })); await page.keyboard.press('Enter');
  153 |   await expect(dialog).toHaveCount(0); await expect(opener).toBeFocused();
  154 |   expect(calls.imports).toEqual([{ recipeId: 101, targetServings: 3.5, excludedIngredientIds: [31] }]);
  155 |   await expect(page.getByRole('status').filter({ hasText: 'Đã thêm 1 món' })).toBeVisible();
  156 |   const plan = page.getByRole('button', { name: 'Thêm vào thực đơn', exact: true });
  157 |   await tabTo(page, plan); await page.keyboard.press('Enter');
  158 |   const planDialog = page.getByRole('dialog'); await expect(planDialog).toBeVisible();
  159 |   await trap(page, planDialog); await page.keyboard.press('Escape'); await expect(plan).toBeFocused();
  160 | });
  161 | 
  162 | test('loading has a named status and remains within 360 px @phone', async ({ page }, info) => {
  163 |   await setup(page);
  164 |   let release!: () => void;
  165 |   const gate = new Promise<void>(resolve => { release = resolve; });
  166 |   await page.route('**/api/v1/recipes/101', async route => { await gate; await route.fulfill({ json: recipe() }); });
  167 |   try {
  168 |     await page.goto('/recipes/101');
  169 |     await expect(page.getByTestId('detail-skeleton')).toBeVisible();
  170 |     await capture(page, info, 'loading-360'); await noOverflow(page);
  171 |     await expect(page.getByRole('status', { name: 'Đang tải công thức' })).toBeVisible();
  172 |   } finally { release(); }
  173 |   await expect(page.getByRole('heading', { name: 'Gà kho gừng', level: 1 })).toBeVisible();
  174 | });
  175 | 
  176 | test('retry by keyboard moves focus to the recovered recipe heading', async ({ page }, info) => {
  177 |   await setup(page);
  178 |   let attempts = 0;
  179 |   await page.route('**/api/v1/recipes/101', route => ++attempts === 1
  180 |     ? route.fulfill({ status: 500, json: { status: 500, code: 'TEST_FAILURE' } }) : route.fulfill({ json: recipe() }));
  181 |   await page.goto('/recipes/101');
  182 |   const retry = page.getByRole('button', { name: 'Thử lại', exact: true });
> 183 |   await expect(retry).toBeVisible(); await tabTo(page, retry); await page.keyboard.press('Enter');
      |                       ^ Error: expect(locator).toBeVisible() failed
  184 |   const title = page.getByRole('heading', { name: 'Gà kho gừng', level: 1 });
  185 |   await expect(title).toBeVisible(); await capture(page, info, 'retry-desktop');
  186 |   await expect(title).toBeFocused();
  187 | });
  188 | 
  189 | test('404 fits 360 px and its home action works by keyboard @phone', async ({ page }, info) => {
  190 |   await setup(page);
  191 |   await page.route('**/api/v1/recipes/999', route => route.fulfill({ status: 404, json: { status: 404, code: 'NOT_FOUND' } }));
  192 |   await page.goto('/recipes/999');
  193 |   await expect(page.getByRole('heading', { name: 'Công thức này không còn tồn tại' })).toBeVisible();
  194 |   await capture(page, info, '404-360'); await noOverflow(page);
  195 |   const back = page.getByRole('link', { name: 'Về Khám phá', exact: true });
  196 |   await tabTo(page, back); await page.keyboard.press('Enter'); await expect(page).toHaveURL(/\/$/);
  197 | });
  198 | 
```