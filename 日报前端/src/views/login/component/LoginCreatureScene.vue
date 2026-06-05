<template>
	<div class="creature-scene" ref="rootRef" @mousemove="onPointer" @mouseleave="onLeave">
		<canvas ref="canvasRef" class="creature-canvas" aria-hidden="true" />
		<div ref="girlLottieRef" class="creature-girl" aria-hidden="true" />
		<div class="creature-vignette" />
	</div>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue';
import lottie, { type AnimationItem } from 'lottie-web';

const rootRef = ref<HTMLElement | null>(null);
const canvasRef = ref<HTMLCanvasElement | null>(null);
const girlLottieRef = ref<HTMLElement | null>(null);

const pointer = ref({ x: 0.5, y: 0.5, active: false });

let girlAnim: AnimationItem | null = null;
let raf = 0;
let tick = 0;
let dpr = 1;
let w = 0;
let h = 0;
let hoverSmooth = 0;

const spiders = [
	{ edge: 'top' as const, t: 0.18, scale: 1.05 },
	{ edge: 'right' as const, t: 0.42, scale: 0.92 },
	{ edge: 'bottom' as const, t: 0.68, scale: 1.1 },
	{ edge: 'left' as const, t: 0.35, scale: 0.88 },
	{ edge: 'top' as const, t: 0.82, scale: 0.75 },
];

const spiderRot: number[] = spiders.map((sp) => defaultRot(sp.edge));

function defaultRot(edge: string) {
	if (edge === 'top') return Math.PI * 0.5;
	if (edge === 'bottom') return -Math.PI * 0.5;
	if (edge === 'left') return 0;
	return Math.PI;
}

const lerpAngle = (current: number, target: number, t: number) => {
	let diff = target - current;
	while (diff > Math.PI) diff -= Math.PI * 2;
	while (diff < -Math.PI) diff += Math.PI * 2;
	return current + diff * t;
};

const resize = () => {
	const root = rootRef.value;
	const canvas = canvasRef.value;
	if (!root || !canvas) return;
	dpr = Math.min(window.devicePixelRatio || 1, 2);
	w = root.clientWidth;
	h = root.clientHeight;
	canvas.width = Math.floor(w * dpr);
	canvas.height = Math.floor(h * dpr);
	canvas.style.width = `${w}px`;
	canvas.style.height = `${h}px`;
	spiders.forEach((sp, i) => {
		if (!pointer.value.active) spiderRot[i] = defaultRot(sp.edge);
	});
};

const spiderPos = (edge: string, t: number) => {
	const pad = 36;
	if (edge === 'top') return { x: w * t, y: pad, rot: Math.PI * 0.5 };
	if (edge === 'bottom') return { x: w * t, y: h - pad, rot: -Math.PI * 0.5 };
	if (edge === 'left') return { x: pad, y: h * t, rot: 0 };
	return { x: w - pad, y: h * t, rot: Math.PI };
};

const drawWeb = (ctx: CanvasRenderingContext2D) => {
	const cx = w * 0.5;
	const cy = h * 0.48;
	ctx.save();
	ctx.strokeStyle = 'rgba(255,255,255,0.14)';
	ctx.lineWidth = 0.6;
	for (let a = 0; a < 14; a++) {
		const ang = (a / 14) * Math.PI * 2 + tick * 0.00025;
		ctx.beginPath();
		ctx.moveTo(cx, cy);
		ctx.lineTo(cx + Math.cos(ang) * w * 0.55, cy + Math.sin(ang) * h * 0.5);
		ctx.stroke();
	}
	for (let r = 1; r <= 5; r++) {
		ctx.beginPath();
		ctx.ellipse(cx, cy, (w * 0.42 * r) / 5, (h * 0.36 * r) / 5, 0, 0, Math.PI * 2);
		ctx.stroke();
	}
	ctx.restore();
};

const drawLeg = (
	ctx: CanvasRenderingContext2D,
	x: number,
	y: number,
	angle: number,
	len: number,
	hover: number,
	phase: number
) => {
	const bend = Math.sin(tick * 0.04 + phase) * 0.15 * (0.25 + hover);
	const s1 = len * 0.42;
	const s2 = len * 0.38;
	const j1x = x + Math.cos(angle + bend) * s1;
	const j1y = y + Math.sin(angle + bend) * s1;
	const j2x = j1x + Math.cos(angle - bend * 0.6) * s2;
	const j2y = j1y + Math.sin(angle - bend * 0.6) * s2;
	const tx = j2x + Math.cos(angle + bend * 0.3) * (len * 0.2);
	const ty = j2y + Math.sin(angle + bend * 0.3) * (len * 0.2);

	const g = ctx.createLinearGradient(x, y, tx, ty);
	g.addColorStop(0, 'rgba(28,22,18,0.95)');
	g.addColorStop(1, 'rgba(12,10,8,0.75)');
	ctx.strokeStyle = g;
	ctx.lineWidth = 2.2;
	ctx.lineCap = 'round';
	ctx.beginPath();
	ctx.moveTo(x, y);
	ctx.quadraticCurveTo(j1x, j1y, j2x, j2y);
	ctx.lineTo(tx, ty);
	ctx.stroke();
};

const drawSpider = (
	ctx: CanvasRenderingContext2D,
	x: number,
	y: number,
	rot: number,
	scale: number,
	hover: number
) => {
	ctx.save();
	ctx.translate(x, y);
	ctx.rotate(rot);
	ctx.scale(scale * (1 + hover * 0.03), scale * (1 + hover * 0.03));

	const wobble = Math.sin(tick * 0.04) * 1.5 * hover;

	const abd = ctx.createRadialGradient(-4, 6 + wobble, 2, 0, 8, 22);
	abd.addColorStop(0, '#3d342c');
	abd.addColorStop(0.45, '#1a1512');
	abd.addColorStop(1, 'rgba(10,8,6,0)');
	ctx.fillStyle = abd;
	ctx.beginPath();
	ctx.ellipse(0, 10 + wobble, 15, 20, 0.15, 0, Math.PI * 2);
	ctx.fill();

	const thorax = ctx.createRadialGradient(-3, -2, 1, 0, 0, 14);
	thorax.addColorStop(0, '#5a4f45');
	thorax.addColorStop(0.5, '#2a2420');
	thorax.addColorStop(1, '#12100e');
	ctx.fillStyle = thorax;
	ctx.beginPath();
	ctx.ellipse(0, 0, 13, 11, 0, 0, Math.PI * 2);
	ctx.fill();

	ctx.fillStyle = 'rgba(255,255,220,0.12)';
	ctx.beginPath();
	ctx.ellipse(-4, -4, 5, 3, -0.4, 0, Math.PI * 2);
	ctx.fill();

	ctx.strokeStyle = '#1c1814';
	ctx.lineWidth = 2;
	ctx.beginPath();
	ctx.moveTo(-7, 2);
	ctx.lineTo(-12, 6);
	ctx.moveTo(7, 2);
	ctx.lineTo(12, 6);
	ctx.stroke();

	const eyeGlow = 0.35 + hover * 0.45;
	for (const [ex, ey] of [
		[-5, -3],
		[-2, -4],
		[2, -4],
		[5, -3],
		[-4, 0],
		[0, -1],
		[4, 0],
	]) {
		ctx.fillStyle = `rgba(180,20,20,${0.55 + eyeGlow * 0.35})`;
		ctx.beginPath();
		ctx.arc(ex, ey, 1.6 + hover * 0.2, 0, Math.PI * 2);
		ctx.fill();
		ctx.fillStyle = 'rgba(255,255,255,0.85)';
		ctx.beginPath();
		ctx.arc(ex + 0.4, ey - 0.4, 0.45, 0, Math.PI * 2);
		ctx.fill();
	}

	const baseAngles = [-0.95, -0.5, -0.15, 0.25, 0.65, Math.PI - 0.95, Math.PI - 0.5, Math.PI + 0.25];
	for (let i = 0; i < 8; i++) {
		drawLeg(ctx, 0, 2, baseAngles[i], 32 + (i % 4) * 3, hover, i * 0.65);
	}

	ctx.restore();
};

const frame = () => {
	tick++;
	const canvas = canvasRef.value;
	if (!canvas) return;
	const ctx = canvas.getContext('2d');
	if (!ctx) return;

	hoverSmooth += ((pointer.value.active ? 1 : 0) - hoverSmooth) * 0.035;

	ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
	ctx.clearRect(0, 0, w, h);

	drawWeb(ctx);

	const rotLerp = pointer.value.active ? 0.028 : 0.018;

	spiders.forEach((sp, i) => {
		const p = spiderPos(sp.edge, sp.t);
		let target = p.rot;
		if (pointer.value.active) {
			const dx = pointer.value.x * w - p.x;
			const dy = pointer.value.y * h - p.y;
			target = Math.atan2(dy, dx) + Math.PI / 2;
		}
		spiderRot[i] = lerpAngle(spiderRot[i], target, rotLerp);
		drawSpider(ctx, p.x, p.y, spiderRot[i], sp.scale, hoverSmooth);
	});

	raf = requestAnimationFrame(frame);
};

const onPointer = (e: MouseEvent) => {
	const el = rootRef.value;
	if (!el) return;
	const r = el.getBoundingClientRect();
	pointer.value = {
		x: (e.clientX - r.left) / r.width,
		y: (e.clientY - r.top) / r.height,
		active: true,
	};
	if (girlAnim) girlAnim.setSpeed(1.05);
};

const onLeave = () => {
	pointer.value.active = false;
	if (girlAnim) girlAnim.setSpeed(0.85);
};

onMounted(() => {
	resize();
	window.addEventListener('resize', resize);

	if (girlLottieRef.value) {
		girlAnim = lottie.loadAnimation({
			container: girlLottieRef.value,
			renderer: 'svg',
			loop: true,
			autoplay: true,
			path: `${import.meta.env.BASE_URL}lottie/cat.json`,
		});
		girlAnim.setSpeed(0.85);
	}

	raf = requestAnimationFrame(frame);
});

onUnmounted(() => {
	window.removeEventListener('resize', resize);
	cancelAnimationFrame(raf);
	girlAnim?.destroy();
});
</script>

<style scoped lang="scss">
.creature-scene {
	position: absolute;
	inset: 0;
	overflow: hidden;
	pointer-events: auto;
}

.creature-canvas {
	position: absolute;
	inset: 0;
	width: 100%;
	height: 100%;
	z-index: 1;
}

.creature-girl {
	position: absolute;
	left: 50%;
	top: 54%;
	width: min(360px, 78%);
	height: min(360px, 62%);
	transform: translate(-50%, -50%);
	z-index: 2;
	pointer-events: none;
}

.creature-vignette {
	position: absolute;
	inset: 0;
	background: radial-gradient(ellipse 75% 65% at 50% 48%, transparent 30%, rgba(15, 12, 28, 0.3) 100%);
	pointer-events: none;
	z-index: 3;
}
</style>
