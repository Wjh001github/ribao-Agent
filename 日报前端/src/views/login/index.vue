<template>
	<div class="login-page">
		<div class="login-bg" aria-hidden="true">
			<div class="login-bg-blob login-bg-blob--1" />
			<div class="login-bg-blob login-bg-blob--2" />
			<div class="login-bg-blob login-bg-blob--3" />
			<div class="login-bg-noise" />
		</div>

		<div class="login-shell">
			<section class="login-stage">
				<LoginCreatureScene />
				<div class="login-stage-copy">
					<p class="login-stage-tag">{{ getThemeConfig.globalViceTitle }}</p>
					<h1 class="login-stage-title">企业日报OA系统</h1>
					<p class="login-stage-desc">移入画面，蛛网上的蜘蛛会缓缓转向你的指针</p>
				</div>
			</section>

			<section class="login-panel">
				<div class="login-right-warp flex-margin">
					<span class="login-right-warp-one" />
					<span class="login-right-warp-two" />
					<div class="login-right-warp-mian">
						<div class="login-right-warp-main-title">企业日报OA系统</div>
						<p class="login-panel-sub">欢迎您登录</p>
						<div class="login-right-warp-main-form">
							<Account />
						</div>
					</div>
				</div>
			</section>
		</div>
	</div>
</template>

<script setup lang="ts" name="loginIndex">
import { defineAsyncComponent, onMounted, computed } from 'vue';
import { storeToRefs } from 'pinia';
import { useThemeConfig } from '/@/stores/themeConfig';
import { NextLoading } from '/@/utils/loading';
import LoginCreatureScene from '/@/views/login/component/LoginCreatureScene.vue';

const Account = defineAsyncComponent(() => import('/@/views/login/component/account.vue'));

const storesThemeConfig = useThemeConfig();
const { themeConfig } = storeToRefs(storesThemeConfig);
const getThemeConfig = computed(() => themeConfig.value);

onMounted(() => {
	NextLoading.done();
});
</script>

<style scoped lang="scss">
.login-page {
	min-height: 100vh;
	display: flex;
	align-items: center;
	justify-content: center;
	padding: clamp(16px, 3vw, 32px);
	position: relative;
	overflow: hidden;
	background: #12101c;
}

.login-bg {
	position: fixed;
	inset: 0;
	z-index: 0;
	background: linear-gradient(135deg, #1a1630 0%, #2a1f4e 38%, #1e2a4a 68%, #15121f 100%);
}

.login-bg-blob {
	position: absolute;
	border-radius: 50%;
	filter: blur(80px);
	opacity: 0.55;
	animation: blobFloat 18s ease-in-out infinite;
}

.login-bg-blob--1 {
	width: 55vw;
	height: 55vw;
	left: -10%;
	top: -15%;
	background: #5e5ce6;
	animation-delay: 0s;
}

.login-bg-blob--2 {
	width: 45vw;
	height: 45vw;
	right: -5%;
	bottom: -10%;
	background: #bf5af2;
	animation-delay: -6s;
}

.login-bg-blob--3 {
	width: 35vw;
	height: 35vw;
	left: 35%;
	top: 40%;
	background: #ff6b8a;
	opacity: 0.35;
	animation-delay: -12s;
}

.login-bg-noise {
	position: absolute;
	inset: 0;
	opacity: 0.04;
	background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 256 256' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.9' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)'/%3E%3C/svg%3E");
}

.login-shell {
	position: relative;
	z-index: 1;
	display: grid;
	grid-template-columns: 1.15fr 0.85fr;
	width: min(1120px, 100%);
	min-height: min(560px, calc(100vh - 48px));
	border-radius: 28px;
	overflow: hidden;
	box-shadow:
		0 0 0 1px rgba(255, 255, 255, 0.08),
		0 32px 80px rgba(0, 0, 0, 0.45);
	backdrop-filter: blur(24px);
}

.login-stage {
	position: relative;
	min-height: 480px;
	background: linear-gradient(
		145deg,
		rgba(94, 92, 230, 0.22) 0%,
		rgba(191, 90, 242, 0.12) 45%,
		rgba(30, 42, 74, 0.35) 100%
	);
}

.login-stage-copy {
	position: absolute;
	left: 0;
	right: 0;
	top: clamp(28px, 5vh, 48px);
	z-index: 3;
	text-align: center;
	padding: 0 24px;
	pointer-events: none;
}

.login-stage-tag {
	margin: 0 0 8px;
	font-size: 13px;
	letter-spacing: 0.2em;
	text-transform: uppercase;
	color: rgba(255, 255, 255, 0.55);
}

.login-stage-title {
	margin: 0;
	font-size: clamp(26px, 3.2vw, 38px);
	font-weight: 800;
	letter-spacing: 0.08em;
	background: linear-gradient(120deg, #fff 0%, #e8e0ff 40%, #ffc9dd 100%);
	-webkit-background-clip: text;
	background-clip: text;
	color: transparent;
}

.login-stage-desc {
	margin: 12px 0 0;
	font-size: 13px;
	color: rgba(255, 255, 255, 0.5);
}

.login-panel {
	display: flex;
	align-items: center;
	justify-content: center;
	padding: clamp(28px, 4vw, 48px);
	background: rgba(255, 255, 255, 0.94);
	position: relative;

	&::before {
		content: '';
		position: absolute;
		left: 0;
		top: 0;
		bottom: 0;
		width: 1px;
		background: linear-gradient(
			180deg,
			transparent,
			rgba(94, 92, 230, 0.35) 30%,
			rgba(191, 90, 242, 0.35) 70%,
			transparent
		);
	}
}

.login-right-warp {
	border: 1px solid var(--el-color-primary-light-3);
	border-radius: 8px;
	width: min(500px, 100%);
	height: 420px;
	position: relative;
	overflow: hidden;
	background-color: var(--el-color-white);
}

.login-right-warp-one,
.login-right-warp-two {
	position: absolute;
	display: block;
	width: inherit;
	height: inherit;
	pointer-events: none;

	&::before,
	&::after {
		content: '';
		position: absolute;
		z-index: 1;
	}
}

.login-right-warp-one {
	&::before {
		filter: hue-rotate(0deg);
		top: 0;
		left: 0;
		width: 100%;
		height: 3px;
		background: linear-gradient(90deg, transparent, var(--el-color-primary));
		animation: loginLeft 3s linear infinite;
	}
	&::after {
		filter: hue-rotate(60deg);
		top: -100%;
		right: 2px;
		width: 3px;
		height: 100%;
		background: linear-gradient(180deg, transparent, var(--el-color-primary));
		animation: loginTop 3s linear infinite;
		animation-delay: 0.7s;
	}
}

.login-right-warp-two {
	&::before {
		filter: hue-rotate(120deg);
		bottom: 2px;
		right: -100%;
		width: 100%;
		height: 3px;
		background: linear-gradient(270deg, transparent, var(--el-color-primary));
		animation: loginRight 3s linear infinite;
		animation-delay: 1.4s;
	}
	&::after {
		filter: hue-rotate(300deg);
		bottom: -100%;
		left: 0;
		width: 3px;
		height: 100%;
		background: linear-gradient(360deg, transparent, var(--el-color-primary));
		animation: loginBottom 3s linear infinite;
		animation-delay: 2.1s;
	}
}

.login-right-warp-mian {
	display: flex;
	flex-direction: column;
	height: 100%;
	position: relative;
	z-index: 2;
}

.login-right-warp-main-title {
	height: auto;
	padding-top: 32px;
	line-height: 1.35;
	font-size: 24px;
	font-weight: 700;
	text-align: center;
	letter-spacing: 2px;
	color: var(--el-text-color-primary);
}

.login-panel-sub {
	margin: 6px 0 24px;
	text-align: center;
	font-size: 14px;
	color: #8e8e93;
}

.login-right-warp-main-form {
	flex: 1;
	padding: 0 50px 40px;

	:deep(.login-content-form) {
		width: 100%;
	}
}

@keyframes blobFloat {
	0%,
	100% {
		transform: translate(0, 0) scale(1);
	}
	50% {
		transform: translate(3%, 4%) scale(1.05);
	}
}

@media (max-width: 900px) {
	.login-shell {
		grid-template-columns: 1fr;
		max-width: 440px;
	}

	.login-stage {
		min-height: 280px;
	}

	.login-stage-desc {
		display: none;
	}

	.login-panel::before {
		display: none;
	}

	.login-right-warp {
		height: auto;
		min-height: 400px;
	}
}

@media (prefers-reduced-motion: reduce) {
	.login-bg-blob {
		animation: none;
	}
}
</style>
