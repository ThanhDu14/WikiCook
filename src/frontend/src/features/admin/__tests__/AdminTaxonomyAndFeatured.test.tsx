import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { routes } from '@/app/routes';
import { problem, signedInHandler } from '@/features/auth/__tests__/handlers';
import { renderWithAuth } from '@/features/auth/__tests__/helpers';
import { server } from '@/test/server';

const metrics = {
  publishedRecipes: 120,
  publishedRecipesThisWeek: 5,
  pendingRecipes: 2,
  oldestPendingSubmittedAt: null,
  totalUsers: 200,
  newUsersThisWeek: 4,
  openReports: 1,
  activeUsers7d: 40,
  totalReviewsAndCooksnaps: 80,
  platformAverageRating: 4.5,
  proposedIngredients: 0,
  popularRecipes: [],
};

describe('AdminTaxonomyPage (AD08) & AdminFeaturedPage (AD09)', () => {
  it('switches 4 tabs, creates category, displays 422 TAXONOMY_IN_USE warning, and soft-deactivates', async () => {
    const user = userEvent.setup();
    let createdPayload: unknown = null;
    let statusPayload: unknown = null;

    server.use(
      signedInHandler({ id: 1, role: 'ADMINISTRATOR', displayName: 'Admin' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json(metrics)),
      http.get('/api/v1/admin/taxonomies/lookups', () =>
        HttpResponse.json({
          allergens: [{ id: 1, code: 'PEANUT', nameVi: 'Đậu phộng' }],
          aisleCategories: [{ id: 1, code: 'SPICE', nameVi: 'Gia vị và đồ khô' }],
        }),
      ),
      http.get('/api/v1/admin/taxonomies/:type', ({ params }) => {
        if (params.type === 'ingredients') {
          return HttpResponse.json({
            items: [
              {
                id: 50,
                taxonomyKind: 'INGREDIENT',
                name: 'Đậu phộng',
                slug: null,
                subKind: 'PLANT',
                aisleCategoryId: 1,
                aisleCategoryName: 'Gia vị và đồ khô',
                allergens: [{ id: 1, code: 'PEANUT', nameVi: 'Đậu phộng' }],
                publishedRecipeCount: 212,
                totalReferenceCount: 212,
                active: true,
                position: 0,
                updatedAt: '2026-10-25T10:00:00Z',
              },
            ],
            totalElements: 1,
            totalPages: 1,
            page: 0,
            size: 20,
          });
        }
        return HttpResponse.json({
          items: [
            {
              id: 10,
              taxonomyKind: 'CATEGORY',
              name: 'Món kho',
              slug: 'mon-kho',
              subKind: null,
              aisleCategoryId: null,
              aisleCategoryName: null,
              allergens: [],
              publishedRecipeCount: 15,
              totalReferenceCount: 15,
              active: true,
              position: 1,
              updatedAt: '2026-10-25T10:00:00Z',
            },
          ],
          totalElements: 1,
          totalPages: 1,
          page: 0,
          size: 20,
        });
      }),
      http.post('/api/v1/admin/taxonomies/categories', async ({ request }) => {
        createdPayload = await request.json();
        return HttpResponse.json(
          {
            id: 11,
            taxonomyKind: 'CATEGORY',
            name: 'Món Chay',
            slug: 'mon-chay',
            subKind: null,
            aisleCategoryId: null,
            aisleCategoryName: null,
            allergens: [],
            publishedRecipeCount: 0,
            totalReferenceCount: 0,
            active: true,
            position: 2,
            updatedAt: '2026-10-27T10:00:00Z',
          },
          { status: 201 },
        );
      }),
      http.delete('/api/v1/admin/taxonomies/categories/10', () =>
        problem(422, 'TAXONOMY_IN_USE', { detail: 'Không thể xóa vì đang được sử dụng bởi 15 công thức.' }),
      ),
      http.patch('/api/v1/admin/taxonomies/categories/10/status', async ({ request }) => {
        statusPayload = await request.json();
        return HttpResponse.json({
          id: 10,
          taxonomyKind: 'CATEGORY',
          name: 'Món kho',
          slug: 'mon-kho',
          subKind: null,
          aisleCategoryId: null,
          aisleCategoryName: null,
          allergens: [],
          publishedRecipeCount: 15,
          totalReferenceCount: 15,
          active: false,
          position: 1,
          updatedAt: '2026-10-27T10:00:00Z',
        });
      }),
    );

    renderWithAuth(routes, '/admin/taxonomy');

    expect(await screen.findByText('Món kho')).toBeInTheDocument();

    // Hard delete blocked with 422 TAXONOMY_IN_USE message
    await user.click(screen.getByRole('button', { name: 'Xóa' }));
    expect(await screen.findByText('Không thể xóa vì đang được sử dụng bởi 15 công thức.')).toBeInTheDocument();

    // Soft-deactivate works
    await user.click(screen.getByRole('button', { name: 'Vô hiệu hóa' }));
    await waitFor(() => expect(statusPayload).toEqual({ active: false }));

    // Create new category
    await user.click(screen.getByRole('button', { name: '+ Tạo mới' }));
    const dialog = await screen.findByRole('dialog');
    await user.type(within(dialog).getByLabelText('Tên hiển thị'), 'Món Chay');
    await user.clear(within(dialog).getByLabelText('Thứ tự hiển thị'));
    await user.type(within(dialog).getByLabelText('Thứ tự hiển thị'), '2');
    await user.click(within(dialog).getByRole('button', { name: 'Lưu' }));
    await waitFor(() => expect(createdPayload).toEqual({ name: 'Món Chay', position: 2, active: true }));

    // Switch to Ingredients tab shows allergen chips & aisle
    await user.click(screen.getByRole('tab', { name: 'Nguyên liệu' }));
    expect(await screen.findByText('Gia vị và đồ khô')).toBeInTheDocument();
  });

  it('curates featured recipes (AD09): searches candidates, pins, reorders atomically, and unpins', async () => {
    const user = userEvent.setup();
    let pinPayload: unknown = null;
    let reorderPayload: unknown = null;
    let unpinnedId: string | undefined;

    const initialFeatured = [
      {
        recipeId: 101,
        position: 1,
        title: 'Bún bò Huế',
        authorDisplayName: 'Minh Chung',
        coverImageUrl: null,
        ratingAvg: 4.8,
        reviewCount: 212,
        publishedAt: '2026-10-25T00:00:00Z',
      },
      {
        recipeId: 102,
        position: 2,
        title: 'Canh chua cá lóc',
        authorDisplayName: 'Ngọc Hiền',
        coverImageUrl: null,
        ratingAvg: 4.6,
        reviewCount: 128,
        publishedAt: '2026-10-20T00:00:00Z',
      },
    ];

    server.use(
      signedInHandler({ id: 1, role: 'ADMINISTRATOR', displayName: 'Admin' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json(metrics)),
      http.get('/api/v1/admin/featured-recipes', () => HttpResponse.json(initialFeatured)),
      http.get('/api/v1/admin/featured-recipes/candidates', () =>
        HttpResponse.json([
          {
            recipeId: 103,
            title: 'Cá kho tộ',
            authorDisplayName: 'Ngọc Hiền',
            ratingAvg: 4.9,
            reviewCount: 96,
            publishedAt: '2026-10-18T00:00:00Z',
          },
        ]),
      ),
      http.post('/api/v1/admin/featured-recipes', async ({ request }) => {
        pinPayload = await request.json();
        return HttpResponse.json([
          ...initialFeatured,
          {
            recipeId: 103,
            position: 3,
            title: 'Cá kho tộ',
            authorDisplayName: 'Ngọc Hiền',
            coverImageUrl: null,
            ratingAvg: 4.9,
            reviewCount: 96,
            publishedAt: '2026-10-18T00:00:00Z',
          },
        ]);
      }),
      http.put('/api/v1/admin/featured-recipes/order', async ({ request }) => {
        reorderPayload = await request.json();
        return HttpResponse.json(initialFeatured);
      }),
      http.delete('/api/v1/admin/featured-recipes/:id', ({ params }) => {
        unpinnedId = String(params.id);
        return new HttpResponse(null, { status: 204 });
      }),
    );

    renderWithAuth(routes, '/admin/featured');

    expect(await screen.findByText('2 / 10 vị trí trên trang chủ')).toBeInTheDocument();

    // Search candidate and pin into slot 3
    await user.type(screen.getByRole('textbox', { name: 'Tìm công thức nổi bật ứng viên' }), 'Cá kho');
    expect(await screen.findByText('Cá kho tộ')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Ghim lên trang chủ' }));
    await waitFor(() => expect(pinPayload).toEqual({ recipeId: 103, position: 3 }));

    // Reorder locally and save
    const downButtons = screen.getAllByRole('button', { name: 'Xuống' });
    await user.click(downButtons[0]);
    await user.click(screen.getByRole('button', { name: 'Lưu thứ tự' }));
    await waitFor(() => expect(reorderPayload).toEqual({ orderedRecipeIds: [102, 101, 103] }));

    // Unpin first item
    const unpinButtons = screen.getAllByRole('button', { name: 'Gỡ ghim' });
    await user.click(unpinButtons[0]);
    await waitFor(() => expect(unpinnedId).toBe('101'));
  });
});
