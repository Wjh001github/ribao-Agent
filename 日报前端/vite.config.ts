import vue from '@vitejs/plugin-vue';
import { resolve } from 'path';
import { defineConfig, loadEnv, ConfigEnv } from 'vite';
import vueSetupExtend from 'vite-plugin-vue-setup-extend-plus';
import viteCompression from 'vite-plugin-compression';
import { buildConfig } from './src/utils/build';

const pathResolve = (dir: string) => {
	return resolve(__dirname, '.', dir);
};

const alias: Record<string, string> = {
	'/@': pathResolve('./src/'),
	'vue-i18n': 'vue-i18n/dist/vue-i18n.cjs.js',
};

/** 浏览器默认请求 /favicon.ico，去掉查询串后回退到新图标 */
const faviconFallbackPlugin = () => ({
	name: 'favicon-fallback',
	configureServer(server: { middlewares: { use: (fn: (req: { url?: string }, res: unknown, next: () => void) => void) => void } }) {
		server.middlewares.use((req, _res, next) => {
			if (req.url?.split('?')[0] === '/favicon.ico') {
				req.url = '/favicon-32.png';
			}
			next();
		});
	},
});

const viteConfig = defineConfig((mode: ConfigEnv) => {
	const env = loadEnv(mode.mode, process.cwd());
	return {
		plugins: [
			vue(),
			vueSetupExtend(),
			viteCompression(),
			faviconFallbackPlugin(),
			JSON.parse(env.VITE_OPEN_CDN) ? buildConfig.cdn() : null,
		],
		root: process.cwd(),
		resolve: { alias },
		base: mode.command === 'serve' ? './' : env.VITE_PUBLIC_PATH,
		optimizeDeps: { exclude: ['vue-demi'] },
		server: {
			host: '0.0.0.0',
			port: env.VITE_PORT as unknown as number,
			open: JSON.parse(env.VITE_OPEN),
			hmr: true,
			proxy: {
				'/gitee': {
					target: 'https://gitee.com',
					ws: true,
					changeOrigin: true,
					rewrite: (path) => path.replace(/^\/gitee/, ''),
				},

				'/api': {
					target: 'http://localhost:11434',
					changeOrigin: true,
					rewrite: (path) => path.replace(/^\/api/, ''),
				},
				'/openclaw': {
					target: env.VITE_OPENCLAW_PROXY || 'http://127.0.0.1:18789',
					changeOrigin: true,
					rewrite: (path) => path.replace(/^\/openclaw/, ''),
					configure: (proxy) => {
						proxy.on('proxyReq', (proxyReq) => {
							const token = env.VITE_OPENCLAW_TOKEN || 'openclaw123';
							proxyReq.setHeader('Authorization', `Bearer ${token}`);
						});
					},
				},
			},
		},
		build: {
			outDir: 'dist',
			chunkSizeWarningLimit: 1500,
			rollupOptions: {
				output: {
					chunkFileNames: 'assets/js/[name]-[hash].js',
					entryFileNames: 'assets/js/[name]-[hash].js',
					assetFileNames: 'assets/[ext]/[name]-[hash].[ext]',
					manualChunks(id) {
						if (id.includes('node_modules')) {
							return id.toString().match(/\/node_modules\/(?!.pnpm)(?<moduleName>[^\/]*)\//)?.groups!.moduleName ?? 'vender';
						}
					},
				},
				...(JSON.parse(env.VITE_OPEN_CDN) ? { external: buildConfig.external } : {}),
			},
			chainWebpack(config) {
				// 去除打包环境的console
				config.optimization.minimizer('terser').tap(args => {
					args[0].terserOptions.compress.drop_console = true
					return args
				})
			}
		},
		css: {
			preprocessorOptions: {
				css: { charset: false }, scss: {
					api: 'modern-compiler',
				}
			}
		},
		define: {
			__VUE_I18N_LEGACY_API__: JSON.stringify(false),
			__VUE_I18N_FULL_INSTALL__: JSON.stringify(false),
			__INTLIFY_PROD_DEVTOOLS__: JSON.stringify(false),
			__NEXT_VERSION__: JSON.stringify(process.env.npm_package_version),
			__NEXT_NAME__: JSON.stringify(process.env.npm_package_name),
		},
	};
});

export default viteConfig;
