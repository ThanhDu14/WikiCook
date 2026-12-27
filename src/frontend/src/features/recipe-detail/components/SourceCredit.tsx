import { detailText } from '../strings.vi';
/** The url as a link target only when it is http(s): `javascript:`, `data:` and the like must never reach an href. */
function safeHttpUrl(url: string): string | null {
  try {
    const parsed = new URL(url.trim());
    return parsed.protocol === 'http:' || parsed.protocol === 'https:' ? parsed.href : null;
  } catch {
    return null;
  }
}

/**
 * Attribution an imported recipe must show (scraper README): "Nguồn: angingon.com", opening the original page. A
 * source url that is not http(s) still credits the source, as plain text (constitution IV, 060 T037).
 */
export function SourceCredit({ source }: { source: { name: string; url: string } }) {
  const href = safeHttpUrl(source.url);
  return (
    <p className="wk-small wk-muted" style={{ overflowWrap: 'anywhere' }}>
      {detailText.source}{' '}
      {href ? (
        <a className="wk-link" href={href} target="_blank" rel="noopener noreferrer">
          {source.name}
        </a>
      ) : (
        <span>{source.name}</span>
      )}
    </p>
  );
}
