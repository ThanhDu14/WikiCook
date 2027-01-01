import { useDraftPrivacy } from '@/features/recipe-editor/useDraftPrivacy';
import type { ComponentProps, ReactNode } from 'react';
import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { AccountMenu } from '@/features/auth/components/AccountMenu';
import { EmailVerificationBanner } from '@/features/auth/components/EmailVerificationBanner';
import { SessionExpiredDialog } from '@/features/auth/components/SessionExpiredDialog';
import { hasRole } from '@/features/auth/lib/roles';
import { strings as authStrings } from '@/features/auth/strings.vi';
import { useAuth } from '@/features/auth/useAuth';
import { Icon as UiIcon } from '@/shared/ui/Icon';
import { BagIcon, BellIcon, BookmarkIcon, CalendarIcon, CompassIcon, PenIcon, SearchIcon, UserIcon } from './navIcons';

type Icon = (props: { size?: 24 }) => ReactNode;

/** The main destinations of the screens; those without `to` belong to modules that are not built yet. */
const MAIN: { label: string; icon: Icon; to?: string }[] = [
  { label: 'Khám phá', icon: CompassIcon, to: '/' },
  { label: 'Thực đơn', icon: CalendarIcon, to: '/meal-planner' },
  { label: 'Đi chợ', icon: BagIcon, to: '/shopping-list' },
  { label: 'Đã lưu', icon: BookmarkIcon, to: '/saved' },
];

const SOON = 'Sắp có';

/** `.wk-bottomnav a` of the design, for the tabs that are not links yet. */
const SOON_TAB = {
  display: 'grid',
  justifyItems: 'center',
  gap: 2,
  minHeight: 56,
  paddingTop: 'var(--space-2)',
  color: 'var(--color-ink-muted)',
  font: 'var(--text-caption)',
  cursor: 'default',
} as const;

function Logo({ small }: { small?: boolean }) {
  return (
    <NavLink to="/" className="wk-logo" aria-label="WikiCook" style={small ? { fontSize: 20 } : undefined}>
      Wiki<span>Cook</span>
    </NavLink>
  );
}

/** Desktop header of W-MP01: logo, main links, search, "Viết công thức", notifications and account. */
/** "Khám phá" also covers the search results, which have an address of their own. */
function MainLink(props: ComponentProps<typeof Link>) {
  const { pathname } = useLocation();
  if (props.to === '/' && pathname === '/search') return <Link {...props} aria-current="page" />;
  return <NavLink {...props} end={props.to === '/'} />;
}

function Header() {
  const { account } = useAuth();
  const canAccessAdmin = hasRole(account, 'MODERATOR');
  return (
    <header className="wx-nav">
      <div className="wx-wrap wx-nav__in">
        <Logo />
        <nav className="wx-nav__links" aria-label="Điều hướng chính">
          {MAIN.map(({ label, icon: ItemIcon, to }) =>
            to ? (
              <MainLink key={label} to={to} className="wk-navlink">
                <ItemIcon />
                {label}
              </MainLink>
            ) : (
              <span key={label} className="wk-navlink cursor-default" aria-disabled="true" title={SOON}>
                <ItemIcon />
                {label}
              </span>
            ),
          )}
          {canAccessAdmin ? (
            <NavLink to="/admin" className="wk-navlink">
              <UiIcon name="shield" />
              Quản trị
            </NavLink>
          ) : null}
        </nav>
        <HeaderSearch />
        <div className="wx-nav__end ml-auto min-[901px]:ml-0">
          <NavLink to="/recipes/new" aria-label="Viết công thức" className="wk-btn wk-btn--secondary wk-btn--sm wx-nav__write max-[900px]:!hidden">
            <PenIcon />
            <span className="wx-nav__write-label">Viết công thức</span>
          </NavLink>
          <button className="wk-icon-btn wk-icon-btn--plain" type="button" aria-label="Thông báo" title={SOON} disabled>
            <BellIcon />
          </button>
          <AccountMenu />
        </div>
      </div>
    </header>
  );
}

/** Header search box: Enter opens the search results for the typed words. */
function HeaderSearch() {
  const navigate = useNavigate();
  const { pathname } = useLocation();
  // the home page and the results page have their own box; the one of the results keeps the keyword and the filters
  if (pathname === '/' || pathname === '/search') return <div className="flex-1 max-[900px]:hidden" />;
  return (
    <form
      role="search"
      className="wk-search wx-nav__search max-[900px]:!hidden"
      onSubmit={(event) => {
        event.preventDefault();
        const q = String(new FormData(event.currentTarget).get('q') ?? '').trim();
        navigate(q ? `/search?q=${encodeURIComponent(q)}` : '/search');
      }}
    >
      <SearchIcon />
      <input className="wk-input" name="q" type="search" placeholder="Tìm món, nguyên liệu…" aria-label="Tìm kiếm" maxLength={100} />
    </form>
  );
}

/** Footer of the desktop screens (W-MP01): the logo and the footer links. */
function Footer() {
  return (
    <footer className="wx-foot max-[900px]:hidden">
      <div className="wx-wrap wx-foot__in">
        <Logo small />
        <nav aria-label="Liên kết chân trang">
          {['Giới thiệu', 'Quy tắc cộng đồng', 'Điều khoản', 'Quyền riêng tư'].map((label) => (
            <span key={label} title={SOON}>
              {label}
            </span>
          ))}
        </nav>
      </div>
    </footer>
  );
}

/** Bottom navigation of the mobile screens (MP01), under 900px where the header links are hidden. */
function BottomNav() {
  const { account } = useAuth();
  // the last tab is the account: "Tôi" when signed in, "Đăng nhập" for a guest
  const MOBILE: typeof MAIN = [
    ...MAIN,
    account
      ? { label: authStrings.nav.me, icon: UserIcon, to: '/profile' }
      : { label: authStrings.nav.signIn, icon: UserIcon, to: '/login' },
  ];
  return (
    <nav className="wk-bottomnav fixed inset-x-0 bottom-0 z-40 min-[901px]:!hidden" aria-label="Điều hướng chính">
      {MOBILE.map(({ label, icon: ItemIcon, to }) =>
        to ? (
          <MainLink key={label} to={to}>
            <ItemIcon size={24} />
            {label}
          </MainLink>
        ) : (
          <span key={label} style={SOON_TAB} aria-disabled="true" title={SOON}>
            <ItemIcon size={24} />
            {label}
          </span>
        ),
      )}
    </nav>
  );
}

export function AppLayout() {
  useDraftPrivacy();
  return (
    <div className="wx-page min-h-screen">
      <a href="#main-content" className="wk-skip-link">
        Bỏ qua đến nội dung chính
      </a>
      <Header />
      {/* under 900px the bottom navigation covers the last 64px */}
      <main id="main-content" tabIndex={-1} className="flex-1 pb-[88px] pt-ds-6 min-[901px]:pb-ds-6 focus:outline-none">
        {/* every page in the 1264px column of the screens (W-MP01 too) */}
        <div className="wx-wrap">
          <EmailVerificationBanner />
          <Outlet />
        </div>
      </main>
      <Footer />
      <BottomNav />
      <SessionExpiredDialog />
    </div>
  );
}
