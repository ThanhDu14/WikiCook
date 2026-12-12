/** HTTPS YouTube/TikTok video pages accepted by the 060 VideoLinkParser; never a raw iframe URL. */
export function videoEmbedUrl(input: string): string | null {
  try {
    const url = new URL(input);
    if (url.protocol !== 'https:' || url.username || url.password || url.port || /:\d+$/.test(input.trim().split('/')[2] ?? '') || input.length > 500) return null;
    const host = url.hostname;
    const path = decodeURIComponent(url.pathname);
    const short = host === 'youtu.be' ? /^\/([\w-]{11})\/?$/.exec(path)?.[1] : null;
    const youtube = ['youtube.com', 'www.youtube.com', 'm.youtube.com'].includes(host);
    const id = short ?? (youtube && (['/watch', '/watch/'].includes(path)
      ? url.search.slice(1).split('&').find(pair => pair.startsWith('v='))?.slice(2) : /^\/shorts\/([\w-]{11})\/?$/.exec(path)?.[1]));
    if (id && /^[\w-]{11}$/.test(id)) return `https://www.youtube-nocookie.com/embed/${id}`;
    const tiktok = ['tiktok.com', 'www.tiktok.com', 'm.tiktok.com'].includes(host)
      && /^\/@[A-Za-z0-9._]{1,64}\/video\/(\d{1,25})\/?$/.exec(path)?.[1];
    return tiktok ? `https://www.tiktok.com/embed/v2/${tiktok}` : null;
  } catch {
    return null;
  }
}

