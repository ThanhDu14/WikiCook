import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Icon } from '@/shared/ui/Icon';
import type { RecipeCard } from '../types';

/** Covers tried before the tile keeps its colour and icon. */
const MAX_TRIES = 4;

interface Props {
  slug: string;
  name: string;
  /** Background colour while there is no photo (wk-photo tone). */
  tone: 'warm' | 'olive' | 'saffron' | 'cream';
  /** The search of this category; the page shares it with the category's row, so it runs once. */
  load: () => Promise<{ items: RecipeCard[] }>;
}

/** A category of the home page: the first photo of its recipes that loads, behind the name; links to the search of that category. */
export function CategoryTile({ slug, name, tone, load }: Props) {
  // the covers still worth trying: the first is shown, and leaves the list when it does not load
  const [photos, setPhotos] = useState<string[]>([]);

  useEffect(() => {
    let active = true;
    load()
      .then((res) => {
        if (active) setPhotos(res.items.flatMap((r) => r.coverImageUrl ?? []).slice(0, MAX_TRIES));
      })
      .catch(() => undefined);
    return () => {
      active = false;
    };
  }, [load]);

  return (
    <Link to={`/search?category=${slug}`} className={`wx-home-cat wk-photo--${tone}`}>
      {photos.length > 0 ? (
        <img src={photos[0]} alt="" loading="lazy" onError={() => setPhotos((current) => current.slice(1))} />
      ) : (
        <Icon name="bowl" />
      )}
      <span className="wx-home-cat__name">{name}</span>
    </Link>
  );
}
