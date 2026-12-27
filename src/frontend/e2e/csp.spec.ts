import { expect, test, type Page } from '@playwright/test';

/**
 * Spec 010 T175a, NFR-010, research R2: the security headers of nginx and what they must not break. It runs against the
 * nginx of the Docker Compose stack (`E2E_BASE_URL=http://localhost:3000 npx playwright test csp`), because Vite does not
 * send them. The stack needs the bootstrap Administrator (admin@wikicook.test) for the avatar check.
 *
 * The browser checks listen for `securitypolicyviolation`: a blocked image or script raises it, a plain 404 does not.
 * That is why a picture that is not there is still a valid probe.
 */

const ADMIN = { email: 'admin@wikicook.test', password: 'Banhmi2026Admin' };

const REQUIRED_DIRECTIVES = [
  "default-src 'self'",
  "img-src 'self' https: data: blob:",
  "style-src 'self' 'unsafe-inline'",
  'frame-src https://www.youtube-nocookie.com https://www.tiktok.com',
  "frame-ancestors 'none'",
  "base-uri 'self'",
  "object-src 'none'",
];

type Violation = { directive: string; blocked: string };

/** Records every CSP violation of the page; read it back with `violations(page)`. */
async function watchViolations(page: Page): Promise<void> {
  await page.addInitScript(() => {
    const seen: Violation[] = [];
    (window as unknown as { __csp: Violation[] }).__csp = seen;
    document.addEventListener('securitypolicyviolation', (event) => {
      seen.push({ directive: event.effectiveDirective, blocked: event.blockedURI });
    });
  });
}

const violations = (page: Page) => page.evaluate(() => (window as unknown as { __csp: Violation[] }).__csp ?? []);

test.describe('security headers (NFR-010)', () => {
  for (const [name, path] of [
    ['the home page', '/'],
    ['a client-side route', '/shopping-list'],
    ['an unknown route (the SPA answers it too)', '/nowhere'],
  ] as const) {
    test(`C-1: ${name} has the Content-Security-Policy and Referrer-Policy`, async ({ request }) => {
      const response = await request.get(path);
      expect(response.status()).toBe(200);
      const csp = response.headers()['content-security-policy'] ?? '';
      for (const directive of REQUIRED_DIRECTIVES) expect(csp, directive).toContain(directive);
      expect(response.headers()['referrer-policy']).toBe('no-referrer');
    });
  }

  test('C-1: a hashed file under /assets/ has them, and keeps its cache header', async ({ request }) => {
    const html = await (await request.get('/')).text();
    const asset = /\/assets\/[^"']+\.js/.exec(html)?.[0];
    expect(asset, 'index.html references a script under /assets/').toBeTruthy();

    const response = await request.get(asset!);

    expect(response.status()).toBe(200);
    expect(response.headers()['content-security-policy']).toContain("default-src 'self'");
    expect(response.headers()['referrer-policy']).toBe('no-referrer');
    expect(response.headers()['cache-control']).toContain('immutable');
  });

  test('C-3: a missing file (404) has them too', async ({ request }) => {
    const response = await request.get('/assets/does-not-exist.js');

    expect(response.status()).toBe(404);
    expect(response.headers()['content-security-policy']).toContain("default-src 'self'");
    expect(response.headers()['referrer-policy']).toBe('no-referrer');
  });

  test('C-2: the proxied API and actuator carry the Referrer-Policy and the policy', async ({ request }) => {
    for (const path of ['/api/v1/auth/me', '/actuator/health']) {
      const response = await request.get(path);
      expect(response.headers()['content-security-policy'], path).toContain("default-src 'self'");
      expect(response.headers()['referrer-policy'], path).toBe('no-referrer');
    }
  });
});

test.describe('what the policy must not break (C-4 – C-9)', () => {
  test('C-4: the sign-in page loads, with its own script, styles and font, and no violation', async ({ page }) => {
    await watchViolations(page);
    const failures: string[] = [];
    page.on('console', (message) => {
      if (message.type() === 'error' && /content security policy/i.test(message.text())) failures.push(message.text());
    });

    await page.goto('/login');
    await expect(page.getByRole('button', { name: 'Đăng nhập' }).first()).toBeVisible();
    await page.evaluate(() => document.fonts.ready);

    expect(await violations(page)).toEqual([]);
    expect(failures).toEqual([]);
    const font = await page.evaluate(() => {
      let loaded = 0;
      document.fonts.forEach((face) => {
        if (face.status === 'loaded') loaded += 1;
      });
      return loaded;
    });
    expect(font, 'a bundled font was loaded from /assets/').toBeGreaterThan(0);
  });

  test('C-5, C-6: https, data: and blob: pictures (recipe photos, previews) and own pictures are allowed', async ({ page }) => {
    await watchViolations(page);
    await page.goto('/login');

    await page.evaluate(async () => {
      const canvas = document.createElement('canvas');
      canvas.width = canvas.height = 8;
      const blob = await new Promise<Blob>((resolve) => canvas.toBlob((b) => resolve(b!), 'image/png'));
      const sources = [
        URL.createObjectURL(blob), // CooksnapUploader preview
        canvas.toDataURL('image/png'),
        'https://cdn.angingon.com/recipes/probe/images/image-001.jpg', // recipe photos
        '/api/v1/media/cooksnaps/probe.webp', // Cooksnap, same origin
        '/api/v1/media/avatars/probe.webp', // avatar, same origin
      ];
      await Promise.all(
        sources.map(
          (src) =>
            new Promise<void>((resolve) => {
              const img = new Image();
              img.onload = img.onerror = () => resolve();
              img.src = src;
            }),
        ),
      );
    });

    expect(await violations(page)).toEqual([]);
  });

  test('C-5: the policy is really on: a plain http picture and a script from another site are blocked', async ({ page }) => {
    await watchViolations(page);
    await page.goto('/login');

    await page.evaluate(async () => {
      await new Promise<void>((resolve) => {
        const img = new Image();
        img.onload = img.onerror = () => resolve();
        img.src = 'http://example.invalid/insecure.png';
      });
      await new Promise<void>((resolve) => {
        const script = document.createElement('script');
        script.onload = script.onerror = () => resolve();
        script.src = 'https://example.invalid/evil.js';
        document.head.append(script);
      });
    });

    const blocked = await violations(page);
    expect(blocked.map((v) => v.directive)).toEqual(expect.arrayContaining(['img-src', 'script-src-elem']));
  });

  test('C-7: the real avatar of an account is shown on the account page', async ({ page }) => {
    await watchViolations(page);
    await page.goto('/login');
    const picture = await page.evaluate(() => {
      const canvas = document.createElement('canvas');
      canvas.width = canvas.height = 200;
      const context = canvas.getContext('2d')!;
      context.fillStyle = '#c0392b';
      context.fillRect(0, 0, 200, 200);
      return canvas.toDataURL('image/png').split(',')[1];
    });
    const login = await page.request.post('/api/v1/auth/login', {
      data: { email: ADMIN.email, password: ADMIN.password, rememberMe: false },
      headers: { 'X-WikiCook-Client': 'web' },
    });
    expect(login.status()).toBe(200);
    const { accessToken, account } = await login.json();
    const current = await page.request.get('/api/v1/me/profile', { headers: { Authorization: `Bearer ${accessToken}` } });
    const { version } = await current.json();
    const saved = await page.request.post('/api/v1/me/profile', {
      headers: { Authorization: `Bearer ${accessToken}` },
      multipart: {
        profile: {
          name: 'profile.json',
          mimeType: 'application/json',
          buffer: Buffer.from(JSON.stringify({ displayName: account.displayName, bio: null, removeAvatar: false, version })),
        },
        avatar: { name: 'avatar.png', mimeType: 'image/png', buffer: Buffer.from(picture, 'base64') },
      },
    });
    expect(saved.status(), await saved.text()).toBe(200);

    await page.goto('/profile');
    const avatar = page.locator('img[src*="/api/v1/media/avatars/"]').first();
    await expect(avatar).toBeVisible();
    await expect.poll(() => avatar.evaluate((img: HTMLImageElement) => img.complete && img.naturalWidth > 0)).toBe(true);
    expect(await violations(page)).toEqual([]);
  });

  test('C-8: the Google button is a plain navigation; it raises no violation (real Google is not checked here)', async ({
    page,
  }) => {
    await watchViolations(page);
    await page.goto('/login');

    await page.getByRole('link', { name: 'Tiếp tục với Google' }).first().click();

    // Without a Google client the backend sends the user back with a neutral message; with one (a local OAuth client, see
    // docs/test/google-real-client-guide.md) the browser lands on accounts.google.com. Either way the click is a plain navigation.
    await page.waitForURL(/accounts\.google\.com|\/login\?error=google_unavailable/);
    if (page.url().includes('/login')) expect(await violations(page)).toEqual([]);
  });

  test('C-9: the page cannot be framed (frame-ancestors none)', async ({ page, baseURL }) => {
    await page.goto('/login');
    const framed = await page.evaluate(
      (url) =>
        new Promise<boolean>((resolve) => {
          const frame = document.createElement('iframe');
          frame.src = url;
          frame.onload = () => {
            try {
              // a blocked frame ends up on an error page of the browser, which has no readable document of ours
              resolve(Boolean(frame.contentDocument?.querySelector('#root')));
            } catch {
              resolve(false);
            }
          };
          document.body.append(frame);
          setTimeout(() => resolve(false), 5000);
        }),
      `${baseURL}/login`,
    );

    expect(framed).toBe(false);
  });
});

/**
 * C-6 with a real Cooksnap: the clean stack has no recipe, so this test runs only when `E2E_COOKSNAP_RECIPE_ID` names a published
 * recipe whose review has a Cooksnap. Seed it with SQL (cuisine and category rows, a PUBLISHED recipe, a review, a `cooksnaps` row
 * with `storage_key = 'cs_seed_real.png'`) and copy a PNG to `/var/lib/wikicook/media/cooksnaps/cs_seed_real.png` and
 * `thumb_cs_seed_real.png` in the `app` container (owner `wikicook`).
 */
test('C-6: a real Cooksnap of a review is shown on the recipe page, without a policy violation', async ({ page }) => {
  const recipeId = process.env.E2E_COOKSNAP_RECIPE_ID;
  test.skip(!recipeId, 'set E2E_COOKSNAP_RECIPE_ID to a recipe with a real Cooksnap');
  await watchViolations(page);

  await page.goto(`/recipes/${recipeId}`);
  const picture = page.locator('img[src*="/api/v1/media/cooksnaps/"]').first();

  await expect(picture).toBeVisible();
  await expect.poll(() => picture.evaluate((img: HTMLImageElement) => img.complete && img.naturalWidth > 0)).toBe(true);
  expect(await violations(page)).toEqual([]);
});
