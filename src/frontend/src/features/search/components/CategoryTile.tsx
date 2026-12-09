import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import type { RecipeCard } from '../types';

interface Props {
  slug: string;
  name: string;
  /** Background colour while there is no photo (wk-photo tone). */
  tone: 'warm' | 'olive' | 'saffron' | 'cream';
  /** The search of this category; the page shares it with the category's row, so it runs once. */
  load: () => Promise<{ items: RecipeCard[] }>;
}

/** A category of the home page: the photo of its first recipe behind the name; links to the search of that category. */
export function CategoryTile({ slug, name, tone, load }: Props) {
  const [photo, setPhoto] = useState<string | null>(null);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    let active = true;
    load()
      .then((res) => {
        if (active) setPhoto(res.items.find((r) => r.coverImageUrl)?.coverImageUrl ?? null);
      })
      .catch(() => undefined);
    return () => {
      active = false;
    };
  }, [load]);

  return (
    <Link to={`/search?category=${slug}`} className={`wx-home-cat wk-photo--${tone}`}>
      {photo && !failed && <img src={photo} alt="" loading="lazy" onError={() => setFailed(true)} />}
      <span className="wx-home-cat__name">{name}</span>
    </Link>
  );
}
