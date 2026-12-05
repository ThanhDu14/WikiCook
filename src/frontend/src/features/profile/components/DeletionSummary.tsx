import { strings } from '../strings.vi';

const t = strings.deleteAccount;

/**
 * The two lists of the confirmation screen (spec 011 US4-1, FR-031, W-PF07): what is deleted, and what stays without a name.
 * Published and archived recipes and reviews are kept, with "Người dùng đã xóa" as author (FR-033, FR-035).
 */
export function DeletionSummary() {
  return (
    <div className="grid grid-cols-1 gap-ds-4 sm:grid-cols-2">
      <section className="wx-panel sx-stack" style={{ gap: 8 }} aria-labelledby="deleted-title">
        <h2 id="deleted-title">{t.deletedTitle}</h2>
        <ul style={{ margin: 0, paddingLeft: 20, display: 'grid', gap: 4 }}>
          {t.deletedItems.map((item) => (
            <li key={item}>{item}</li>
          ))}
        </ul>
      </section>
      <section className="wx-panel sx-stack" style={{ gap: 8 }} aria-labelledby="kept-title">
        <h2 id="kept-title">{t.keptTitle}</h2>
        <ul style={{ margin: 0, paddingLeft: 20, display: 'grid', gap: 4 }}>
          {t.keptItems.map((item) => (
            <li key={item}>{item}</li>
          ))}
        </ul>
      </section>
    </div>
  );
}
