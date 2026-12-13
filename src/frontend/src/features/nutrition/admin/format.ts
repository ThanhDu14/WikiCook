const FORMAT = new Intl.DateTimeFormat('vi-VN', {
  day: '2-digit',
  month: '2-digit',
  year: 'numeric',
  hour: '2-digit',
  minute: '2-digit',
  timeZone: 'Asia/Ho_Chi_Minh',
});

/** "05/12/2026, 10:00" in Vietnam time. */
export function formatDateTime(iso: string): string {
  return FORMAT.format(new Date(iso));
}
