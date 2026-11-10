import { mkdirSync, writeFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const root = resolve(dirname(fileURLToPath(import.meta.url)), '..')
const outDir = resolve(root, 'public/covers')
mkdirSync(outDir, { recursive: true })

const covers = [
  {
    file: 'java.svg',
    num: '01',
    label: 'JAVA · BACKEND',
    title: 'JAVA',
    from: '#4338ca',
    to: '#0ea5e9',
    icon: `<path d="M-70 -20h110v50a45 45 0 0 1-45 45h-20a45 45 0 0 1-45-45z"/>
      <path d="M40 -5h22a28 28 0 0 1 0 56H40"/>
      <path d="M-40 -55c-12 12 12 20 0 32M-10 -55c-12 12 12 20 0 32"/>`
  },
  {
    file: 'python.svg',
    num: '02',
    label: 'PYTHON · DATA',
    title: 'PYTHON',
    from: '#0f766e',
    to: '#22d3ee',
    icon: `<rect x="-82" y="10" width="42" height="72" rx="9"/>
      <rect x="-21" y="-22" width="42" height="104" rx="9"/>
      <rect x="40" y="-52" width="42" height="134" rx="9"/>
      <path d="M-75 -60l42 -22 40 16 46 -30"/>`
  },
  {
    file: 'vue3.svg',
    num: '03',
    label: 'VUE 3 · FRONTEND',
    title: 'VUE 3',
    from: '#065f46',
    to: '#10b981',
    icon: `<path d="M-92 -62L0 72l92-134H47L0 22l-47-84z"/>
      <path d="M-47 -62L0 22l47-84"/>`
  },
  {
    file: 'ui-design.svg',
    num: '04',
    label: 'UI · VISUAL DESIGN',
    title: 'UI DESIGN',
    from: '#be185d',
    to: '#f97316',
    icon: `<rect x="-92" y="-62" width="184" height="124" rx="20"/>
      <circle cx="-46" cy="-22" r="15" fill="#fff" stroke="none"/>
      <circle cx="0" cy="-22" r="15" fill="#fff" stroke="none"/>
      <circle cx="46" cy="-22" r="15" fill="#fff" stroke="none"/>
      <path d="M-92 28h184"/>`
  },
  {
    file: 'ai-llm.svg',
    num: '05',
    label: 'AI · LARGE MODEL',
    title: 'AI / LLM',
    from: '#4c1d95',
    to: '#ec4899',
    icon: `<circle cx="-82" cy="-58" r="15"/><circle cx="-82" cy="58" r="15"/>
      <circle cx="0" cy="0" r="22"/><circle cx="82" cy="-58" r="15"/><circle cx="82" cy="58" r="15"/>
      <path d="M-67 -50L-18 -10M-67 50L-18 10M18 -10L67 -50M18 10L67 50"/>`
  },
  {
    file: 'machine-learning.svg',
    num: '06',
    label: 'MACHINE LEARNING',
    title: 'ML',
    from: '#1e3a8a',
    to: '#6366f1',
    icon: `<path d="M-92 72h184M-92 72V-62"/>
      <path d="M-72 42l46 -32 36 11 52 -54"/>
      <circle cx="-26" cy="10" r="8" fill="#fff" stroke="none"/>
      <circle cx="62" cy="-33" r="8" fill="#fff" stroke="none"/>`
  },
  {
    file: 'sql.svg',
    num: '07',
    label: 'SQL · ANALYTICS',
    title: 'SQL',
    from: '#0c4a6e',
    to: '#0891b2',
    icon: `<ellipse cx="0" cy="-56" rx="84" ry="27"/>
      <path d="M-84 -56v112c0 15 38 27 84 27s84-12 84-27V-56"/>
      <path d="M-84 -16c0 15 38 27 84 27s84-12 84-27M-84 24c0 15 38 27 84 27s84-12 84-27"/>`
  },
  {
    file: 'power-bi.svg',
    num: '08',
    label: 'POWER BI · DASHBOARD',
    title: 'POWER BI',
    from: '#7c2d12',
    to: '#f59e0b',
    icon: `<rect x="-92" y="-62" width="184" height="124" rx="16"/>
      <path d="M-62 30v-38M-22 30v-72M18 30v-24M58 30v-54"/>
      <circle cx="48" cy="-28" r="20"/>`
  },
  {
    file: 'product.svg',
    num: '09',
    label: 'PRODUCT · MANAGEMENT',
    title: 'PRODUCT',
    from: '#4338ca',
    to: '#8b5cf6',
    icon: `<rect x="-92" y="-62" width="72" height="48" rx="11"/>
      <rect x="-10" y="-26" width="102" height="46" rx="11"/>
      <rect x="-92" y="30" width="124" height="42" rx="11"/>
      <path d="M-56 -38h22M-56 -22h12M-34 -3h50"/>`
  },
  {
    file: 'growth.svg',
    num: '10',
    label: 'GROWTH · MARKETING',
    title: 'GROWTH',
    from: '#166534',
    to: '#84cc16',
    icon: `<path d="M-92 72h184M-92 72V-62"/>
      <path d="M-72 42l50 -35 36 15 54 -56"/>
      <path d="M22 -72h46v46"/>`
  },
  {
    file: 'communication.svg',
    num: '11',
    label: 'COMMUNICATION',
    title: 'COMMUNICATION',
    from: '#9a3412',
    to: '#fb7185',
    icon: `<path d="M-92 -56h120a20 20 0 0 1 20 20v40a20 20 0 0 1-20 20H-30l-30 26v-26h-32a20 20 0 0 1-20-20v-40a20 20 0 0 1 20-20z"/>
      <path d="M-28 26h102a18 18 0 0 0 18-18v-30a18 18 0 0 0-18-18H52"/>`
  },
  {
    file: 'interview.svg',
    num: '12',
    label: 'CAREER · INTERVIEW',
    title: 'CAREER',
    from: '#1e293b',
    to: '#64748b',
    icon: `<rect x="-72" y="-72" width="144" height="164" rx="14"/>
      <path d="M-46 -36h92M-46 -10h92M-46 16h54"/>
      <path d="M18 44l18 18 36 -42"/>`
  },
  {
    file: 'figma.svg',
    num: '13',
    label: 'FIGMA · UI DESIGN',
    title: 'FIGMA',
    from: '#7e22ce',
    to: '#f472b6',
    icon: `<rect x="-92" y="-62" width="80" height="80" rx="12"/>
      <rect x="-8" y="-62" width="80" height="80" rx="12"/>
      <rect x="-92" y="22" width="80" height="48" rx="12"/>
      <path d="M22 26l66 -16-20 66-22-28z" fill="#fff" stroke="none"/>`
  },
  {
    file: 'business-english.svg',
    num: '14',
    label: 'BUSINESS · ENGLISH',
    title: 'ENGLISH',
    from: '#1e40af',
    to: '#06b6d4',
    icon: `<circle cx="0" cy="0" r="80"/>
      <path d="M-80 0h160M0 -80c-36 36-36 124 0 160M0 -80c36 36 36 124 0 160"/>
      <path d="M-62 -40h124M-62 40h124"/>`
  }
]

for (const cover of covers) {
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 800 450" width="800" height="450" role="img" aria-label="${cover.title}">
  <defs>
    <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="${cover.from}"/>
      <stop offset="1" stop-color="${cover.to}"/>
    </linearGradient>
    <radialGradient id="glow" cx="76%" cy="12%" r="72%">
      <stop offset="0" stop-color="#fff" stop-opacity=".38"/>
      <stop offset="1" stop-color="#fff" stop-opacity="0"/>
    </radialGradient>
    <pattern id="grid" width="40" height="40" patternUnits="userSpaceOnUse">
      <path d="M40 0H0V40" fill="none" stroke="#fff" stroke-opacity=".08"/>
    </pattern>
  </defs>
  <rect width="800" height="450" fill="url(#bg)"/>
  <rect width="800" height="450" fill="url(#grid)"/>
  <rect width="800" height="450" fill="url(#glow)"/>
  <circle cx="698" cy="86" r="148" fill="#fff" opacity=".07"/>
  <circle cx="86" cy="424" r="176" fill="#000" opacity=".14"/>
  <text x="56" y="66" fill="#fff" font-family="Inter, Arial, sans-serif" font-size="13" letter-spacing="4" opacity=".78">${cover.label}</text>
  <text x="56" y="116" fill="#fff" font-family="Inter, Arial, sans-serif" font-size="28" font-weight="700" letter-spacing="1" opacity=".96">${cover.title}</text>
  <g transform="translate(548 252)" fill="none" stroke="#fff" stroke-width="6" stroke-linecap="round" stroke-linejoin="round" opacity=".9">
    ${cover.icon}
  </g>
  <text x="744" y="410" text-anchor="end" fill="#fff" font-family="Inter, Arial, sans-serif" font-size="108" font-weight="800" opacity=".12">${cover.num}</text>
</svg>
`
  writeFileSync(resolve(outDir, cover.file), svg, 'utf8')
}

console.log(`generated ${covers.length} covers in ${outDir}`)