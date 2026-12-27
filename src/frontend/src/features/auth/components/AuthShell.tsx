import { useState, type ReactNode } from 'react';
import { Link } from 'react-router-dom';
import { Icon, type IconName } from '@/shared/ui/Icon';
import { strings } from '../strings.vi';

/** Drawn tiles, shown in place of a photo that does not load. */
const TILES: ReadonlyArray<{ tone: string; icon: IconName }> = [
  { tone: 'wk-photo--warm', icon: 'bowl' },
  { tone: 'wk-photo--saffron', icon: 'egg' },
  { tone: 'wk-photo--cream', icon: 'fish' },
];

type Cover = { title: string; url: string };

const CDN = 'https://cdn.angingon.com/recipes';

/**
 * Three hand-picked dish photos of the imported catalogue (angingon.com, used with permission): a fixed choice, as
 * the featured list may lead with drinks or with pictures that carry text.
 */
const COVERS: readonly Cover[] = [
  {
    title: 'Phở bò Hà Nội',
    url: `${CDN}/cach-nau-pho-bo-ha-noi-chuan-vi-nuoc-dung-ngot-thanh-don-gian-voi-noi-luoc/images/cach-nau-pho-bo-ha-noi.jpg`,
  },
  {
    title: 'Bún chả Hà Nội',
    url: `${CDN}/cach-lam-bun-cha-ha-noi-dam-da-chuan-vi-cuc-don-gian-ngon-nhu-ngoai-hang/images/bun-cha-ha-noi.jpg`,
  },
  {
    title: 'Cá kho',
    url: `${CDN}/cach-kho-ca-don-gian-tai-nha-dam-bao-mem-ngon-khong-tanh-dam-da-tron-vi/images/cach-kho-ca-don-gian-tai-nha.jpg`,
  },
];

/** One cover; falls back to its drawn tile if the picture does not load. */
function CoverTile({ cover, index }: { cover: Cover; index: number }) {
  const [failed, setFailed] = useState(false);
  const tile = TILES[index % TILES.length];
  if (failed) {
    return (
      <div className={`wk-photo ${tile.tone}`} role="img" aria-label={strings.brand.photoAlt}>
        <Icon name={tile.icon} />
      </div>
    );
  }
  return (
    <div className="wk-photo">
      <img src={cover.url} alt={cover.title} onError={() => setFailed(true)} className="h-full w-full object-cover" />
    </div>
  );
}

/** The two-column layout of the sign-in screens (W-AU01 … W-AU07): artwork on the left, the form card on the right. */
export function AuthShell({ children }: { children: ReactNode }) {
  return (
    <div className="wx-page wk-desktop" style={{ minHeight: '100vh' }}>
      <div className="wx-auth">
        <div className="wx-auth__art">
          <Link className="wk-logo" to="/" aria-label="WikiCook">
            Wiki<span>Cook</span>
          </Link>
          <div className="sx-stack" style={{ gap: 16 }}>
            <p className="wk-display">{strings.brand.tagline}</p>
            <p style={{ maxWidth: '40ch' }}>{strings.brand.blurb}</p>
          </div>
          <div className="wx-auth__tiles">
            {COVERS.map((cover, index) => (
              <CoverTile key={cover.title} cover={cover} index={index} />
            ))}
          </div>
        </div>
        <div className="wx-auth__form">
          <Link className="wk-logo wx-auth__logo" to="/" aria-label="WikiCook">
            Wiki<span>Cook</span>
          </Link>
          <main className="wx-auth__card">{children}</main>
        </div>
      </div>
    </div>
  );
}
