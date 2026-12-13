import { detailText } from '../strings.vi';
export { DIFFICULTY } from '../strings.vi';

const NUMBER = new Intl.NumberFormat('vi-VN', { maximumFractionDigits: 1 });

/** "45 phút", "1 giờ 30 phút". */
export function minutesLabel(minutes: number): string {
  if (minutes < 60) return `${minutes} ${detailText.minutes}`;
  const hours = Math.floor(minutes / 60);
  const rest = minutes % 60;
  return rest ? `${hours} ${detailText.hours} ${rest} ${detailText.minutes}` : `${hours} ${detailText.hours}`;
}

/** A step timer chip: "15 phút", "1 phút 30 giây". */
export function timerLabel(seconds: number): string {
  const minutes = Math.floor(seconds / 60);
  const rest = seconds % 60;
  if (minutes === 0) return `${rest} ${detailText.seconds}`;
  return rest ? `${minutesLabel(minutes)} ${rest} ${detailText.seconds}` : minutesLabel(minutes);
}

export function ratingLabel(value: number): string {
  return NUMBER.format(value);
}
