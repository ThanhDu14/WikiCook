/** Leaves the app for a plain page load (`location.replace`, no history entry). A module of its own so tests can replace it. */
export function leaveTo(path: string): void {
  window.location.replace(path);
}
