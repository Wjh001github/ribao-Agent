import fs from 'fs';
import path from 'path';

const ROOT = path.resolve('D:/Java/ribao');
const FRONT_SRC = path.join(ROOT, '日报前端', 'src');
const BACK_JAVA = path.join(ROOT, 'bisp-sv', 'src', 'main', 'java');
const BACK_RES = path.join(ROOT, 'bisp-sv', 'src', 'main', 'resources');

const CODE_EXT = new Set(['.vue', '.js', '.ts', '.jsx', '.tsx', '.scss', '.css', '.sass']);
const IMPORT_RE =
  /(?:import\s+(?:[^'"]+\s+from\s+)?|import\s*\(|export\s+.*from\s+|require\s*\()\s*['"]([^'"]+)['"]|import\s+['"]([^'"]+)['"]/g;
const DYNAMIC_IMPORT_RE = /import\s*\(\s*['"]([^'"]+)['"]\s*\)/g;
const SCSS_IMPORT_RE = /@(?:use|import)\s+['"]([^'"]+)['"]/g;
const URL_RE = /url\(\s*['"]?([^'")]+)['"]?\s*\)/g;

function walk(dir, exts, out = []) {
  if (!fs.existsSync(dir)) return out;
  for (const ent of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, ent.name);
    if (ent.isDirectory()) {
      if (ent.name === 'node_modules') continue;
      walk(p, exts, out);
    } else if (!exts || exts.has(path.extname(ent.name).toLowerCase())) {
      out.push(p);
    }
  }
  return out;
}

function resolveFront(spec, fromFile) {
  let s = spec.trim();
  if (s.startsWith('vue-i18n')) return null;
  if (s.startsWith('@/')) s = '/@/' + s.slice(2);
  if (s.startsWith('/src/')) {
    return resolveWithExt(path.join(FRONT_SRC, s.slice(5)));
  }
  if (s.startsWith('/@/')) {
    const base = path.join(FRONT_SRC, s.slice(3));
    return resolveWithExt(base);
  }
  if (s.startsWith('.')) {
    return resolveWithExt(path.resolve(path.dirname(fromFile), s));
  }
  return null;
}

function resolveWithExt(base) {
  const exts = ['', '.ts', '.js', '.vue', '.scss', '.css', '/index.ts', '/index.js', '/index.vue'];
  for (const e of exts) {
    const p = base + e;
    if (fs.existsSync(p) && fs.statSync(p).isFile()) return path.normalize(p);
  }
  return null;
}

function stripComments(content) {
  return content
    .replace(/\/\*[\s\S]*?\*\//g, '')
    .replace(/\/\/.*$/gm, '');
}

function extractGlobTargets(content, fromFile) {
  const targets = [];
  const re = /import\.meta\.glob\s*\(\s*['"]([^'"]+)['"]/g;
  let m;
  const stripped = stripComments(content);
  while ((m = re.exec(stripped)) !== null) {
    const pattern = m[1];
    const baseDir = path.dirname(fromFile);
    const globBase = path.resolve(baseDir, pattern.replace(/\/\*\*.*$/, '').replace(/\*.*$/, ''));
    const rootDir = fs.existsSync(globBase) ? globBase : path.dirname(globBase);
    if (!fs.existsSync(rootDir)) continue;
    const extMatch = pattern.match(/\{([^}]+)\}/);
    const exts = extMatch
      ? extMatch[1].split(',').map((e) => e.trim().replace(/^\./, '.'))
      : ['.ts', '.vue', '.tsx'];
    (function walk(dir) {
      if (!fs.existsSync(dir)) return;
      for (const ent of fs.readdirSync(dir, { withFileTypes: true })) {
        const p = path.join(dir, ent.name);
        if (ent.isDirectory()) walk(p);
        else if (exts.some((ext) => ent.name.endsWith(ext.replace(/^\./, '.')))) targets.push(path.normalize(p));
      }
    })(rootDir);
  }
  return targets;
}

function extractImports(content, file) {
  content = stripComments(content);
  const specs = new Set();
  let m;
  const patterns = [IMPORT_RE, DYNAMIC_IMPORT_RE, SCSS_IMPORT_RE];
  for (const re of patterns) {
    re.lastIndex = 0;
    while ((m = re.exec(content)) !== null) {
      const spec = m[1] || m[2];
      if (spec && !spec.startsWith('http')) specs.add(spec);
    }
  }
  while ((m = URL_RE.exec(content)) !== null) {
    const u = m[1];
    if (u.startsWith('data:') || u.startsWith('http')) continue;
    const resolved = resolveFront(u, file) || resolveWithExt(path.resolve(path.dirname(file), u));
    if (resolved) specs.add(resolved);
  }
  return [...specs].map((s) => resolveFront(s, file) || (s.includes(path.sep) ? resolveWithExt(path.isAbsolute(s) ? s : path.resolve(path.dirname(file), s)) : null)).filter(Boolean);
}

function analyzeFrontend() {
  const all = walk(FRONT_SRC, CODE_EXT);
  const allSet = new Set(all.map((p) => path.normalize(p)));
  const graph = new Map();
  for (const f of all) {
    const content = fs.readFileSync(f, 'utf8');
    const deps = extractImports(content, f);
    if (f.endsWith(path.join('i18n', 'index.ts')) || f.includes(`${path.sep}router${path.sep}backEnd.ts`)) {
      deps.push(...extractGlobTargets(content, f));
    }
    graph.set(f, deps);
  }

  const entries = [
    path.join(FRONT_SRC, 'main.ts'),
    path.join(ROOT, '日报前端', 'index.html'),
    path.join(ROOT, '日报前端', 'vite.config.ts'),
  ].filter((p) => fs.existsSync(p));

  const reached = new Set();
  const queue = [...entries];
  while (queue.length) {
    const f = path.normalize(queue.shift());
    if (reached.has(f) || !fs.existsSync(f)) continue;
    reached.add(f);
    let content;
    try {
      content = fs.readFileSync(f, 'utf8');
    } catch {
      continue;
    }
    if (f.endsWith('.html')) {
      const mm = content.match(/src=["']([^"']+)["']/g) || [];
      for (const line of mm) {
        const spec = line.match(/src=["']([^"']+)["']/)[1];
        let resolved = null;
        if (spec.startsWith('/src/')) resolved = resolveFront(spec);
        else if (spec.startsWith('/@/')) resolved = resolveFront(spec);
        else if (spec.startsWith('.')) resolved = resolveWithExt(path.resolve(path.dirname(f), spec));
        if (resolved) queue.push(resolved);
      }
      continue;
    }
    if (f.includes('vite.config')) {
      const deps = extractImports(content, f);
      queue.push(...deps);
      continue;
    }
    const deps = graph.get(f) || extractImports(content, f);
    for (const d of deps) {
      if (allSet.has(d) || (fs.existsSync(d) && CODE_EXT.has(path.extname(d)))) queue.push(d);
    }
    if (graph.has(f)) {
      for (const d of graph.get(f)) queue.push(d);
    }
  }

  // TypeScript 声明文件由编译器引用，始终保留
  for (const f of all) {
    if (f.endsWith('.d.ts')) reached.add(f);
  }

  const unused = all.filter((f) => !reached.has(f));
  return { all, reached, unused };
}

function javaFiles() {
  return walk(BACK_JAVA, new Set(['.java']));
}

function packageToPath(pkg) {
  return path.join(BACK_JAVA, pkg.replace(/\./g, '/'));
}

function classNameFromFile(f) {
  const base = path.basename(f, '.java');
  const pkg = path.dirname(f).slice(BACK_JAVA.length + 1).replace(/\\/g, '.');
  return `${pkg}.${base}`;
}

function extractJavaImports(content) {
  const imports = [];
  const re = /^import\s+(?:static\s+)?([\w.]+)(?:\.\*)?;/gm;
  let m;
  while ((m = re.exec(content)) !== null) {
    imports.push(m[1]);
  }
  return imports;
}

function resolveJavaType(imp, classMap) {
  if (!imp.startsWith('com.bisp')) return [];
  const found = [];
  const parts = imp.split('.');
  for (let i = parts.length; i >= 3; i--) {
    const candidate = parts.slice(0, i).join('.');
    if (classMap.has(candidate)) {
      found.push(classMap.get(candidate));
      break;
    }
  }
  return found;
}

function analyzeBackend() {
  const files = javaFiles();
  const classMap = new Map();
  const contentMap = new Map();
  for (const f of files) {
    const cn = classNameFromFile(f);
    classMap.set(cn, f);
    contentMap.set(f, fs.readFileSync(f, 'utf8'));
  }

  const queue = [];
  const reached = new Set();
  const entry = path.join(BACK_JAVA, 'com', 'bisp', 'SpringBispApplication.java');
  queue.push(entry);

  for (const [f, content] of contentMap) {
    if (/@(SpringBootApplication|Configuration|Controller|RestController|Service|Component|Mapper|Repository|RestControllerAdvice|ControllerAdvice)\b/.test(content)) {
      queue.push(f);
    }
  }

  const xmlFiles = walk(BACK_RES, null).filter((f) => f.endsWith('.xml'));
  for (const xml of xmlFiles) {
    const c = fs.readFileSync(xml, 'utf8');
    const ns = c.match(/namespace=["']([^"']+)["']/);
    if (ns && classMap.has(ns[1])) queue.push(classMap.get(ns[1]));
    const types = c.matchAll(/(?:resultType|parameterType|type)=["']([^"']+)["']/g);
    for (const t of types) {
      if (classMap.has(t[1])) queue.push(classMap.get(t[1]));
    }
    const refs = c.matchAll(/\bcom\.bisp\.[\w.]+/g);
    for (const r of refs) {
      const name = r[0];
      if (classMap.has(name)) queue.push(classMap.get(name));
    }
  }

  while (queue.length) {
    const f = path.normalize(queue.shift());
    if (!fs.existsSync(f) || reached.has(f)) continue;
    reached.add(f);
    const content = contentMap.get(f);
    const pkg = path.dirname(f).slice(BACK_JAVA.length + 1).replace(/\\/g, '.');
    for (const imp of extractJavaImports(content)) {
      queue.push(...resolveJavaType(imp, classMap));
    }
    for (const m of content.matchAll(/\b(?:extends|implements)\s+([\w.]+)/g)) {
      queue.push(...resolveJavaType(m[1].includes('.') ? m[1] : `${pkg}.${m[1]}`, classMap));
    }
    const refs = content.matchAll(/\bcom\.bisp\.[\w.]+/g);
    for (const r of refs) {
      if (classMap.has(r[0])) queue.push(classMap.get(r[0]));
    }
    const simpleRefs = content.matchAll(/\b([A-Z][a-zA-Z0-9_]+)\b/g);
    for (const r of simpleRefs) {
      const cn = `${pkg}.${r[1]}`;
      if (classMap.has(cn)) queue.push(classMap.get(cn));
    }
  }

  const unusedJava = files.filter((f) => !reached.has(f));

  const allRes = walk(BACK_RES, null);
  const unusedRes = allRes.filter((f) => {
    if (/\.(properties|yml|yaml|sql)$/.test(f)) return false;
    if (!f.endsWith('.xml')) return false;
    const base = path.basename(f, '.xml');
    const used = [...reached].some((jf) => {
      const c = contentMap.get(jf) || fs.readFileSync(jf, 'utf8');
      return c.includes(base) || c.includes(path.relative(BACK_RES, f).replace(/\\/g, '/'));
    });
    return !used;
  });

  return { files, reached, unusedJava, unusedRes };
}

const fe = analyzeFrontend();
const be = analyzeBackend();

console.log('=== FRONTEND UNUSED ===');
console.log(fe.unused.length);
fe.unused.forEach((f) => console.log(path.relative(ROOT, f)));

console.log('\n=== BACKEND JAVA UNUSED ===');
console.log(be.unusedJava.length);
be.unusedJava.forEach((f) => console.log(path.relative(ROOT, f)));

console.log('\n=== BACKEND RES UNUSED XML ===');
console.log(be.unusedRes.length);
be.unusedRes.forEach((f) => console.log(path.relative(ROOT, f)));

fs.writeFileSync(
  path.join(ROOT, 'scripts', 'unused-files-report.json'),
  JSON.stringify(
    {
      frontend: fe.unused.map((f) => path.relative(ROOT, f)),
      backendJava: be.unusedJava.map((f) => path.relative(ROOT, f)),
      backendRes: be.unusedRes.map((f) => path.relative(ROOT, f)),
    },
    null,
    2
  )
);
