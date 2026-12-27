import { Link } from 'react-router-dom';
import { Icon } from '@/shared/ui/Icon';

/** W-CM01 / CM01: 404 with the way back home. */
export function NotFoundPage() {
  return (
    <section className="wk-state wx-notfound">
      <div className="wk-state__art">
        <Icon name="bowl" size={32} />
      </div>
      <p className="wk-eyebrow">Lỗi 404</p>
      <h1 className="wk-h1">Không tìm thấy trang</h1>
      <p>Đường dẫn có thể sai hoặc trang đã bị xóa.</p>
      <div className="bm-state__actions">
        <Link to="/" className="wk-btn wk-btn--primary">
          Về trang chủ
        </Link>
        <Link to="/search" className="wk-btn wk-btn--secondary">
          Tìm công thức
        </Link>
      </div>
    </section>
  );
}
