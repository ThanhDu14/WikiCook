// nginx njs, used only by the home page. The public featured feed is the same
// for every viewer (020). Personalized queries must still wait for SessionGate.
function hint(card) {
  if (!card || !Number.isInteger(card.id) || card.id < 1 || typeof card.title !== 'string' ||
      !Number.isFinite(card.totalTimeMinutes) || typeof card.difficulty !== 'string') return '';

  const url = typeof card.coverImageUrl === 'string' ? card.coverImageUrl : null;
  const recipe = {
    id: card.id, title: card.title, coverImageUrl: url,
    totalTimeMinutes: card.totalTimeMinutes, difficulty: card.difficulty,
  };
  // Only local media keys go directly into HTML. Encode all recipe data, including titles.
  const preload = url && /^\/api\/v1\/media\/[a-zA-Z0-9_-]+\.(jpg|jpeg|png|webp)$/i.test(url)
    ? '<link rel="preload" as="image" fetchpriority="high" href="' + url + '">'
    : '';
  return preload + '<meta name="featured-recipe" content="' + encodeURIComponent(JSON.stringify(recipe)) + '">';
}

async function featured(r) {
  let markup = '';
  try {
    const response = await r.subrequest('/_featured_card');
    if (response.status === 200) markup = hint(JSON.parse(response.responseText).items[0]);
  } catch (_) {
    // Omit the hint on failure. HomePage can still fetch and offer a retry.
  }
  r.return(200, markup);
}

export default { featured };
