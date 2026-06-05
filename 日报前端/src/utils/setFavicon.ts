const FAVICON_VERSION = '20260605';

/** 强制刷新浏览器标签图标（避免旧 favicon.ico 缓存） */
export function applyAppFavicon() {
	const href = `/favicon.svg?v=${FAVICON_VERSION}`;
	document.querySelectorAll("link[rel*='icon']").forEach((el) => el.remove());
	const svg = document.createElement('link');
	svg.rel = 'icon';
	svg.type = 'image/svg+xml';
	svg.href = href;
	document.head.appendChild(svg);
	const png = document.createElement('link');
	png.rel = 'icon';
	png.type = 'image/png';
	png.sizes = '32x32';
	png.href = `/favicon-32.png?v=${FAVICON_VERSION}`;
	document.head.appendChild(png);
	const apple = document.createElement('link');
	apple.rel = 'apple-touch-icon';
	apple.href = `/favicon-32.png?v=${FAVICON_VERSION}`;
	document.head.appendChild(apple);
}
