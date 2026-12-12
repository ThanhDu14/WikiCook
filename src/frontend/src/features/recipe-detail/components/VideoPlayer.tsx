import { useState } from 'react';

interface Props {
  /** An embed URL produced by videoEmbedUrl, never the user-supplied URL. */
  src: string;
  title: string;
  activateLabel?: string;
}

function Player({ src, title, activateLabel }: Props) {
  const [open, setOpen] = useState(!activateLabel);
  return open
    ? <iframe title={title} className="wx-video-player" src={src} loading="lazy"
        sandbox="allow-scripts allow-same-origin allow-presentation"
        allow="encrypted-media; fullscreen; picture-in-picture" allowFullScreen
        referrerPolicy="strict-origin-when-cross-origin" />
    : <button type="button" className="wk-btn wk-btn--secondary" onClick={() => setOpen(true)}>{activateLabel}</button>;
}

/** Replacing a preview URL asks for activation again before contacting another player. */
export function VideoPlayer(props: Props) {
  return <Player key={props.src} {...props} />;
}
