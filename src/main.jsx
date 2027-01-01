import { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './styles.css';

/* =========================================================
   ودجتس كوكب — موقع تحميل تطبيق صناعة الودجت (APK مجاني)
   ========================================================= */

const APK_PATH = '/downloads/KawkapWidgets-v1.0.0.apk';
const APK_VERSION = 'v1.0.0';
const APK_SIZE_KB = 133;
const APK_SHA256 = '633984cd35d32b3144006bb35f32597d45c950295afeef9aa2c48d0439627f8f';

const TYPES = [
  { key: 'clock', emoji: '⏰', title: 'ساعة رقمية', desc: 'ساعة حيّة بخطوط وأنماط لا تنتهي، مع تاريخ أسفلها وثوانٍ اختيارية.' },
  { key: 'date', emoji: '📅', title: 'التاريخ', desc: 'تاريخ اليوم بثلاث صيغ: كامل، مختصر، أو اسم اليوم فقط.' },
  { key: 'battery', emoji: '🔋', title: 'البطارية', desc: 'نسبة البطارية لحظة بلحظة مع شريط تقدم وأيقونة قابلة للإخفاء.' },
  { key: 'note', emoji: '📝', title: 'ملاحظة', desc: 'اكتب أي شيء وثبّته أمام عينك دائمًا: هدفك، ذكرياتك، قائمة مشترياتك.' },
  { key: 'counter', emoji: '🔢', title: 'عدّاد', desc: 'أزرار زيادة وإنقاص وتصفير داخل الودجت نفسه، مع هدف وشريط إنجاز.' },
  { key: 'countdown', emoji: '⏳', title: 'عد تنازلي', desc: 'كم يوم باقي لمناسبتك؟ يُحدَّث تلقائيًا كل دقيقة حتى لحظة الوصول.' },
  { key: 'tasks', emoji: '✅', title: 'المهام', desc: 'مهامك اليومية مع شريط إنجاز والمهمة التالية — تُدار من التطبيق.' },
  { key: 'quote', emoji: '💡', title: 'اقتباس اليوم', desc: 'حِكم أو أذكار أو عبارات تحفيزية، اقتباس جديد كل يوم دون إنترنت.' },
];

const FEATURES = [
  { emoji: '🪟', title: 'زجاج احترافي وتخصيص بلا حدود', desc: 'ودجت زجاجية مصنّفة بحافة مضيئة ولمعة ضوئية وظل ناعم يطفو فوق خلفيتك — مع تدرّجات لونية، شفافية ٢٠–١٠٠٪، زوايا حتى ٤٠dp، وأي لون بكود hex.' },
  { emoji: '🔤', title: '٧ خطوط وأحجام حرة', desc: 'خطوط أندرويد النظام بأوزانها: عادي، خفيف، متوسط، مكثّف، رفيع، سيريف، أحادي المسافة — مع تكبير حتى ٢٠٠٪ وتصغير حتى ٦٠٪.' },
  { emoji: '👁️', title: 'معاينة حية فورية', desc: 'كل تغيير تراه في الاستوديو لحظيًا قبل التثبيت — تمامًا كما سيظهر على الشاشة الرئيسية.' },
  { emoji: '👆', title: 'أزرار داخل الودجت', desc: 'عدّادك يعمل من الشاشة الرئيسية بلا فتح التطبيق: زيادة، إنقاص، تصفير — بلمسة مباشرة.' },
  { emoji: '🌙', title: 'وضع داكن وتلقائي', desc: 'التطبيق يتبع ثيم جهازك تلقائيًا، أو ثبّت الوضع الذي تحب بضغطة واحدة.' },
  { emoji: '💾', title: 'نسخ احتياطي وتصدير', desc: 'صدّر كل تصاميمك ومهامك في ملف واحد واستعدها على أي جهاز — بياناتك ملكك.' },
  { emoji: '📴', title: 'يعمل دون إنترنت', desc: 'كل شيء يحدث على جهازك: لا حسابات، لا خوادم، لا اتصال لازم. الودجت تعمل حتى في وضع الطيران.' },
  { emoji: '🚀', title: 'خفيف كالريشة', desc: 'أقل من ربع ميغا! لا إطار عمل ثقيل ولا مكتبات — Java أصلية نقية تجعل البطارية ترتاح.' },
  { emoji: '🎁', title: 'مجاني للأبد', desc: 'كل المميزات مفتوحة من اللحظة الأولى: لا اشتراكات، لا مشتريات داخلية، لا إعلانات، ولا «نسخة Pro».' },
];

const PRESETS = [
  { key: 'crystal', name: 'كريستال', mode: 1, a: '#F2F7FA', b: '#C8DCE6', text: '#16303C', opacity: 56 },
  { key: 'emerald', name: 'زمردي', mode: 1, a: '#087F5B', b: '#12B886', text: '#FFFFFF', opacity: 58 },
  { key: 'night', name: 'ليلي', mode: 1, a: '#0B2447', b: '#19376D', text: '#FFFFFF', opacity: 64 },
  { key: 'paper', name: 'ورقي', mode: 0, bg: '#FFF3CF', text: '#4A3600', opacity: 68 },
  { key: 'sunset', name: 'غروب', mode: 1, a: '#C4452A', b: '#F0A75E', text: '#FFFFFF', opacity: 60 },
  { key: 'purple', name: 'بنفسجي', mode: 1, a: '#64208C', b: '#B843D6', text: '#FFFFFF', opacity: 60 },
  { key: 'sea', name: 'بحري', mode: 1, a: '#155E9E', b: '#19A7CE', text: '#FFFFFF', opacity: 60 },
  { key: 'gold', name: 'ذهبي', mode: 1, a: '#3F2E3E', b: '#D4A373', text: '#FFF1DB', opacity: 64 },
  { key: 'charcoal', name: 'فحمي', mode: 0, bg: '#1B2630', text: '#E6F4EF', opacity: 66 },
];

const SWATCHES = [
  '#FFFFFF', '#E6F4EF', '#FFD166', '#FF8787', '#F7B267', '#F4845F', '#E4572E',
  '#B843D6', '#7A1FA2', '#4267B2', '#1B74C4', '#19A7CE', '#12B886', '#087F5B',
  '#0A6E5C', '#3F2E3E', '#6B4F6B', '#8E2D2D', '#D64B3F', '#1F2937', '#0B2447', '#000000',
];

const DEMO_FONTS = [
  { name: 'افتراضي', css: "'Tajawal', system-ui", weight: 700 },
  { name: 'خفيف', css: "'Tajawal', system-ui", weight: 300 },
  { name: 'متوسط', css: "'Tajawal', system-ui", weight: 500 },
  { name: 'مكثّف', css: "'Tajawal', system-ui", weight: 800 },
  { name: 'رفيع', css: "'Tajawal', system-ui", weight: 200 },
  { name: 'سيريف', css: "Georgia, 'Times New Roman', serif", weight: 700 },
  { name: 'أحادي', css: "'Courier New', monospace", weight: 700 },
];

const QUOTES = [
  { text: 'من جدّ وجد، ومن زرع حصد.', set: 'حِكَم' },
  { text: 'الوقت كالسيف إن لم تقطعه قطعك.', set: 'حِكَم' },
  { text: 'الصبر مفتاح الفرج.', set: 'حِكَم' },
  { text: 'سبحان الله وبحمده، سبحان الله العظيم.', set: 'أذكار' },
  { text: 'الحمد لله على كل حال.', set: 'أذكار' },
  { text: 'خطوة صغيرة كل يوم أفضل من خطة كبيرة بلا تنفيذ.', set: 'تحفيز' },
  { text: 'نجاحك غدًا نتيجة انضباطك اليوم.', set: 'تحفيز' },
];

const DEMO_TASKS = [
  { text: 'مراجعة الدرس الأول', done: true },
  { text: 'التمرين الرياضي ٣٠ دقيقة', done: true },
  { text: 'قراءة ٢٠ صفحة', done: false },
  { text: 'شرب ٨ أكواب ماء', done: false },
];

const AR_NUM = (n) => new Intl.NumberFormat('ar-EG').format(n);

/* ---------------- أدوات صغيرة ---------------- */

function hexToRgba(hex, opacityPct) {
  let h = hex.replace('#', '');
  if (h.length === 3) h = h.split('').map((c) => c + c).join('');
  const num = parseInt(h, 16);
  const r = (num >> 16) & 255;
  const g = (num >> 8) & 255;
  const b = num & 255;
  return `rgba(${r}, ${g}, ${b}, ${Math.min(1, Math.max(0, opacityPct / 100))})`;
}

function softenHex(hex, amount) {
  let h = hex.replace('#', '');
  if (h.length === 3) h = h.split('').map((c) => c + c).join('');
  const num = parseInt(h, 16);
  const mix = (c) => Math.round(c + (255 - c) * amount).toString(16).padStart(2, '0');
  return `#${mix((num >> 16) & 255)}${mix((num >> 8) & 255)}${mix(num & 255)}`;
}

function useNow(intervalMs = 1000) {
  const [now, setNow] = useState(() => new Date());
  useEffect(() => {
    const t = setInterval(() => setNow(new Date()), intervalMs);
    return () => clearInterval(t);
  }, [intervalMs]);
  return now;
}

function useBattery() {
  const [level, setLevel] = useState(null);
  useEffect(() => {
    let battery = null;
    let cancelled = false;
    const onChange = () => {
      if (!cancelled && battery) setLevel(Math.round(battery.level * 100));
    };
    if (navigator.getBattery) {
      navigator.getBattery().then((b) => {
        if (cancelled) return;
        battery = b;
        onChange();
        b.addEventListener('levelchange', onChange);
      }).catch(() => {});
    }
    return () => {
      cancelled = true;
      if (battery && battery.removeEventListener) battery.removeEventListener('levelchange', onChange);
    };
  }, []);
  return level;
}

/* ---------------- الاستوديو التجريبي ---------------- */

/** شريط تقدم زجاجي رفيع بتعبئة مضيئة */
function GlassBar({ pct }) {
  return (
    <div className="glass-bar">
      <div className="glass-bar-fill" style={{ width: `${Math.max(0, Math.min(100, pct))}%` }} />
    </div>
  );
}

function DemoWidget({ cfg, now, batteryLevel }) {
  const font = DEMO_FONTS[Math.min(cfg.fontIndex, DEMO_FONTS.length - 1)];
  const glass = cfg.glass !== false;
  const alpha = Math.min(100, Math.max(20, cfg.bgOpacity));
  const colorA = glass ? softenHex(cfg.bgGradA, 0.12) : cfg.bgGradA;
  const colorB = glass ? softenHex(cfg.bgGradB, 0.12) : cfg.bgGradB;
  const solid = glass ? softenHex(cfg.bgColor, 0.10) : cfg.bgColor;
  const fill = cfg.bgMode === 1
    ? `linear-gradient(140deg, ${hexToRgba(colorA, alpha)}, ${hexToRgba(colorB, alpha)})`
    : hexToRgba(solid, alpha);
  const bg = glass
    ? `radial-gradient(110% 85% at 18% -8%, rgba(255,255,255,.26), transparent 58%), ${fill}`
    : fill;
  const align = cfg.align === 1 ? 'flex-start' : 'center';

  const base = {
    background: bg,
    borderRadius: `${cfg.bgRadius}px`,
    color: cfg.textColor,
    fontFamily: font.css,
    fontWeight: font.weight,
    padding: `${cfg.contentPad + (glass ? 3 : 0)}px`,
    textAlign: cfg.align === 1 ? 'right' : 'center',
    width: '100%',
    height: '100%',
    display: 'flex',
    flexDirection: 'column',
    justifyContent: 'center',
    alignItems: align,
    gap: 5,
    boxSizing: 'border-box',
    position: 'relative',
    overflow: 'hidden',
    border: glass ? '1px solid rgba(255,255,255,.46)' : 'none',
    boxShadow: glass
      ? 'inset 0 1px 0 rgba(255,255,255,.55), inset 0 -1px 0 rgba(0,0,0,.12), 0 16px 36px rgba(0,0,0,.30), 0 3px 10px rgba(0,0,0,.16)'
      : 'none',
    backdropFilter: glass ? 'blur(22px) saturate(160%)' : 'none',
    WebkitBackdropFilter: glass ? 'blur(22px) saturate(160%)' : 'none',
    textShadow: cfg.textColor.toLowerCase() === '#ffffff'
      ? '0 1px 10px rgba(0,0,0,.22)'
      : '0 1px 0 rgba(255,255,255,.35)',
    fontVariantNumeric: 'tabular-nums',
    letterSpacing: '-0.01em',
  };
  const scale = cfg.textSizePct / 100;

  const dateLine = new Intl.DateTimeFormat('ar-EG', { weekday: 'long', day: 'numeric', month: 'long' }).format(now);
  const timeStr = now.toLocaleTimeString('ar-EG', {
    hour: '2-digit', minute: '2-digit',
    ...(cfg.showSeconds ? { second: '2-digit' } : {}),
    hour12: !cfg.use24h,
  });

  let body;
  switch (cfg.type) {
    case 'clock':
      body = (
        <>
          {cfg.labelText ? <span style={{ fontSize: 13 * scale }}>{cfg.labelText}</span> : null}
          <span style={{ fontSize: 46 * scale, lineHeight: 1 }}>{timeStr}</span>
          {cfg.showDateLine ? <span style={{ fontSize: 13 * scale, opacity: 0.85 }}>{dateLine}</span> : null}
        </>
      );
      break;
    case 'date': {
      const styles = [
        new Intl.DateTimeFormat('ar-EG', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' }).format(now),
        `${now.getDate()}/${now.getMonth() + 1}/${now.getFullYear()}`,
        new Intl.DateTimeFormat('ar-EG', { weekday: 'long' }).format(now),
      ];
      body = (
        <>
          <span style={{ fontSize: 30 * scale }}>{styles[cfg.dateStyle] || styles[0]}</span>
          {cfg.labelText ? <span style={{ fontSize: 12 * scale, opacity: 0.8 }}>{cfg.labelText}</span> : null}
        </>
      );
      break;
    }
    case 'battery': {
      const pct = batteryLevel == null ? 85 : batteryLevel;
      body = (
        <>
          {cfg.showBatteryIcon ? <span style={{ fontSize: 30 * scale }}>🔋</span> : null}
          <span style={{ fontSize: 32 * scale }}>{AR_NUM(pct)}٪</span>
          <span style={{ fontSize: 12 * scale, opacity: 0.85 }}>{cfg.batteryLabel}</span>
          {cfg.showBar ? (
            <GlassBar pct={pct} />
          ) : null}
        </>
      );
      break;
    }
    case 'note':
      body = (
        <>
          {cfg.noteTitle ? <span style={{ fontSize: 14 * scale, fontWeight: 800 }}>{cfg.noteTitle}</span> : null}
          <span style={{ fontSize: 16 * scale, lineHeight: 1.6, whiteSpace: 'pre-wrap' }}>{cfg.noteText || '…'}</span>
        </>
      );
      break;
    case 'counter': {
      const goal = cfg.counterGoal;
      body = (
        <>
          <span style={{ fontSize: 13 * scale, opacity: 0.85 }}>{cfg.counterLabel}</span>
          <span style={{ fontSize: 40 * scale }}>{AR_NUM(cfg.counterValue)}</span>
          {cfg.showGoal && goal > 0 ? (
            <>
              <span style={{ fontSize: 12 * scale, opacity: 0.85 }}>الهدف: {AR_NUM(goal)}</span>
              <GlassBar pct={(cfg.counterValue / goal) * 100} />
            </>
          ) : null}
          <div style={{ display: 'flex', gap: 10, marginTop: 4 }}>
            <button type="button" className="demo-counter-btn" onClick={() => cfg.setCounter(cfg.counterValue - Math.max(1, cfg.counterStep))}>−</button>
            <button type="button" className="demo-counter-btn" onClick={() => cfg.setCounter(cfg.counterValue + Math.max(1, cfg.counterStep))}>+</button>
            <button type="button" className="demo-counter-btn" onClick={() => cfg.setCounter(0)}>تصفير</button>
          </div>
        </>
      );
      break;
    }
    case 'countdown': {
      const diff = cfg.targetMillis - now.getTime();
      let main;
      if (diff > 0) {
        const mins = Math.floor(diff / 60000);
        const days = Math.floor(mins / 1440);
        const hours = Math.floor((mins % 1440) / 60);
        const m = mins % 60;
        main = days > 0 ? `${AR_NUM(days)} يوم و${AR_NUM(hours)} س` : hours > 0 ? `${AR_NUM(hours)} س ${AR_NUM(m)} د` : `${AR_NUM(m)} دقيقة`;
      } else {
        main = cfg.endText;
      }
      body = (
        <>
          <span style={{ fontSize: 13 * scale, fontWeight: 800 }}>{cfg.countdownTitle}</span>
          <span style={{ fontSize: 30 * scale }}>{main}</span>
          {diff > 0 ? (
            <span style={{ fontSize: 11 * scale, opacity: 0.8 }}>
              الهدف: {new Intl.DateTimeFormat('ar-EG', { day: 'numeric', month: 'long', year: 'numeric' }).format(new Date(cfg.targetMillis))}
            </span>
          ) : null}
        </>
      );
      break;
    }
    case 'tasks': {
      const done = DEMO_TASKS.filter((t) => t.done).length;
      const next = cfg.showNextTask ? DEMO_TASKS.find((t) => !t.done) : null;
      body = (
        <>
          <span style={{ fontSize: 14 * scale, fontWeight: 800 }}>مهام اليوم</span>
          <span style={{ fontSize: 15 * scale }}>{next ? next.text : 'أنجزت كل مهامك! 🎉'}</span>
          <span style={{ fontSize: 11 * scale, opacity: 0.85 }}>{AR_NUM(done)} من {AR_NUM(DEMO_TASKS.length)} منجزة</span>
          <GlassBar pct={(done / DEMO_TASKS.length) * 100} />
        </>
      );
      break;
    }
    case 'quote': {
      const dayIndex = Math.floor(now.getTime() / 86400000) % QUOTES.length;
      const q = QUOTES[dayIndex];
      body = (
        <>
          <span style={{ fontSize: 15 * scale, fontStyle: 'italic', lineHeight: 1.7 }}>«{q.text}»</span>
          {cfg.showQuoteAuthor ? <span style={{ fontSize: 11 * scale, opacity: 0.85 }}>— {q.set}</span> : null}
        </>
      );
      break;
    }
    default:
      body = null;
  }

  return (
    <div className={`demo-widget${glass ? ' demo-widget-glass' : ''}`} style={base}>
      <div className="demo-widget-content">{body}</div>
    </div>
  );
}

const DEFAULT_DEMO = {
  type: 'clock',
  bgMode: 1,
  bgColor: '#087F5B',
  bgGradA: '#087F5B',
  bgGradB: '#12B886',
  bgOpacity: 62,
  bgRadius: 26,
  contentPad: 14,
  glass: true,
  textColor: '#FFFFFF',
  textSizePct: 100,
  fontIndex: 0,
  bold: true,
  align: 0,
  showSeconds: false,
  use24h: true,
  showDateLine: true,
  labelText: '',
  dateStyle: 0,
  showBar: true,
  showBatteryIcon: true,
  batteryLabel: 'البطارية',
  noteTitle: 'ملاحظة',
  noteText: 'راجع خطة اليوم قبل النوم 🌙',
  counterLabel: 'كوب الماء',
  counterValue: 3,
  counterGoal: 8,
  counterStep: 1,
  showGoal: true,
  countdownTitle: 'عيد ميلادي',
  endText: 'انتهى الوقت!',
  showNextTask: true,
  showQuoteAuthor: true,
  targetMillis: Date.now() + 7 * 86400000,
};

function Studio() {
  const [cfg, setCfg] = useState(DEFAULT_DEMO);
  const [counter, setCounter] = useState(DEFAULT_DEMO.counterValue);
  const now = useNow(1000);
  const batteryLevel = useBattery();

  const set = (patch) => setCfg((c) => ({ ...c, ...patch }));
  const demoCfg = { ...cfg, counterValue: counter, setCounter };

  return (
    <div className="studio">
      <div className="studio-phone">
        <div className="phone-frame">
          <div className="phone-status">
            <span>٩:٤١</span>
            <span className="phone-status-icons">▮▮▮ 🔋</span>
          </div>
          <div className="phone-wall">
            <DemoWidget cfg={demoCfg} now={now} batteryLevel={batteryLevel} />
          </div>
          <div className="phone-dock">
            <span className="phone-app-dot" /><span className="phone-app-dot" /><span className="phone-app-dot" /><span className="phone-app-dot" />
          </div>
        </div>
        <p className="studio-hint">معاينة حيّة — هذه أمثلة على ما ستراه فعليًا على شاشتك</p>
      </div>

      <div className="studio-panel">
        <div className="studio-row">
          <label className="studio-label">نوع الودجت</label>
          <div className="chip-row">
            {TYPES.map((t) => (
              <button
                key={t.key}
                type="button"
                className={`chip${cfg.type === t.key ? ' chip-on' : ''}`}
                onClick={() => set({ type: t.key })}
              >
                {t.emoji} {t.title}
              </button>
            ))}
          </div>
        </div>

        <div className="studio-row">
          <label className="studio-label">أنماط جاهزة</label>
          <div className="chip-row">
            {PRESETS.map((p) => (
              <button
                key={p.key}
                type="button"
                className="chip"
                onClick={() => set(p.mode === 1
                  ? { bgMode: 1, bgGradA: p.a, bgGradB: p.b, textColor: p.text, bgOpacity: p.opacity, glass: true, bgRadius: 26, contentPad: 14 }
                  : { bgMode: 0, bgColor: p.bg, textColor: p.text, bgOpacity: p.opacity, glass: true, bgRadius: 26, contentPad: 14 })}
              >
                {p.name}
              </button>
            ))}
          </div>
        </div>

        <div className="studio-row">
          <label className="studio-label">الخلفية</label>
          <div className="chip-row">
            <button type="button" className={`chip${cfg.bgMode === 0 ? ' chip-on' : ''}`} onClick={() => set({ bgMode: 0 })}>لون واحد</button>
            <button type="button" className={`chip${cfg.bgMode === 1 ? ' chip-on' : ''}`} onClick={() => set({ bgMode: 1 })}>تدرّج لوني</button>
          </div>
          {cfg.bgMode === 0 ? (
            <Swatches value={cfg.bgColor} onPick={(bgColor) => set({ bgColor })} label="لون الخلفية" />
          ) : (
            <>
              <Swatches value={cfg.bgGradA} onPick={(bgGradA) => set({ bgGradA })} label="لون البداية" />
              <Swatches value={cfg.bgGradB} onPick={(bgGradB) => set({ bgGradB })} label="لون النهاية" />
            </>
          )}
        </div>

        <div className="studio-row">
          <label className="studio-label">النص</label>
          <Swatches value={cfg.textColor} onPick={(textColor) => set({ textColor })} label="لون النص" />
          <div className="chip-row">
            {DEMO_FONTS.map((f, i) => (
              <button key={f.name} type="button" className={`chip${cfg.fontIndex === i ? ' chip-on' : ''}`} onClick={() => set({ fontIndex: i })}>
                {f.name}
              </button>
            ))}
          </div>
          <div className="chip-row">
            <button type="button" className={`chip${cfg.align === 0 ? ' chip-on' : ''}`} onClick={() => set({ align: 0 })}>وسط</button>
            <button type="button" className={`chip${cfg.align === 1 ? ' chip-on' : ''}`} onClick={() => set({ align: 1 })}>بداية السطر</button>
          </div>
        </div>

        <div className="studio-row">
          <label className="studio-label">المظهر الزجاجي</label>
          <Toggle label="تأثير الزجاج (Glass) — حافة مضيئة وضباب ناعم" value={cfg.glass} onChange={(glass) => set({ glass })} />
        </div>

        <Slider label="الشفافية ٪" min={20} max={100} value={cfg.bgOpacity} onChange={(bgOpacity) => set({ bgOpacity })} />
        <Slider label="انحناء الزوايا" min={0} max={40} value={cfg.bgRadius} onChange={(bgRadius) => set({ bgRadius })} suffix="px" />
        <Slider label="حجم النص ٪" min={60} max={200} value={cfg.textSizePct} onChange={(textSizePct) => set({ textSizePct })} />

        <div className="studio-row">
          <label className="studio-label">خيارات النوع</label>
          {cfg.type === 'clock' ? (
            <>
              <Toggle label="إظهار الثواني" value={cfg.showSeconds} onChange={(showSeconds) => set({ showSeconds })} />
              <Toggle label="نظام ٢٤ ساعة" value={cfg.use24h} onChange={(use24h) => set({ use24h })} />
              <Toggle label="إظهار التاريخ" value={cfg.showDateLine} onChange={(showDateLine) => set({ showDateLine })} />
            </>
          ) : null}
          {cfg.type === 'battery' ? (
            <>
              <Toggle label="أيقونة البطارية" value={cfg.showBatteryIcon} onChange={(showBatteryIcon) => set({ showBatteryIcon })} />
              <Toggle label="شريط النسبة" value={cfg.showBar} onChange={(showBar) => set({ showBar })} />
            </>
          ) : null}
          {cfg.type === 'counter' ? (
            <>
              <Toggle label="إظهار الهدف وشريط التقدم" value={cfg.showGoal} onChange={(showGoal) => set({ showGoal })} />
              <Slider label="الهدف" min={1} max={50} value={cfg.counterGoal} onChange={(counterGoal) => set({ counterGoal })} />
            </>
          ) : null}
          {cfg.type === 'quote' ? (
            <Toggle label="إظهار اسم المجموعة" value={cfg.showQuoteAuthor} onChange={(showQuoteAuthor) => set({ showQuoteAuthor })} />
          ) : null}
          {cfg.type === 'tasks' ? (
            <Toggle label="إظهار المهمة التالية" value={cfg.showNextTask} onChange={(showNextTask) => set({ showNextTask })} />
          ) : null}
          {!['clock', 'battery', 'counter', 'quote', 'tasks'].includes(cfg.type) ? (
            <p className="studio-note">خصائص هذا النوع تُضبط من داخل التطبيق بعد التثبيت.</p>
          ) : null}
        </div>

        <a className="btn btn-primary studio-cta" href={APK_PATH} download>
          حمّل التطبيق واحصل على ودجتك الحقيقية ⬇
        </a>
      </div>
    </div>
  );
}

function Swatches({ value, onPick, label }) {
  return (
    <div className="swatch-group">
      <span className="swatch-label">{label}</span>
      <div className="swatches">
        {SWATCHES.map((c) => (
          <button
            key={c}
            type="button"
            aria-label={`لون ${c}`}
            className={`swatch${value.toLowerCase() === c.toLowerCase() ? ' swatch-on' : ''}`}
            style={{ background: c }}
            onClick={() => onPick(c)}
          />
        ))}
      </div>
    </div>
  );
}

function Slider({ label, min, max, value, onChange, suffix = '' }) {
  return (
    <div className="slider-row">
      <label htmlFor={`sl-${label}`}>{label}: <b>{AR_NUM(value)}{suffix}</b></label>
      <input
        id={`sl-${label}`}
        type="range"
        min={min}
        max={max}
        value={value}
        onChange={(e) => onChange(Number(e.target.value))}
      />
    </div>
  );
}

function Toggle({ label, value, onChange }) {
  return (
    <label className="toggle-row">
      <input type="checkbox" checked={value} onChange={(e) => onChange(e.target.checked)} />
      <span>{label}</span>
    </label>
  );
}

/* ---------------- الشاشات المصوّرة ---------------- */

function ScreensMock() {
  return (
    <div className="screens">
      <div className="mock-screen">
        <div className="mock-title">شاشة الاستوديو</div>
        <div className="mock-body mock-studio">
          <div className="mock-preview">
            <div className="mock-widget mock-widget-clock">٣:١٤</div>
          </div>
          <div className="mock-line" style={{ width: '55%' }} />
          <div className="mock-line" style={{ width: '85%' }} />
          <div className="mock-line" style={{ width: '70%' }} />
          <div className="mock-chips">
            <span className="mock-chip mock-chip-on" />
            <span className="mock-chip" />
            <span className="mock-chip" />
          </div>
          <div className="mock-btn" />
        </div>
      </div>
      <div className="mock-screen">
        <div className="mock-title">الشاشة الرئيسية بعد التثبيت</div>
        <div className="mock-body mock-home">
          <div className="mock-widget mock-widget-note">«خطوة صغيرة كل يوم…»</div>
          <div className="mock-widget mock-widget-counter">٥ / ٨ أكواب</div>
          <div className="mock-widget mock-widget-batt">🔋 ٨٥٪</div>
        </div>
      </div>
    </div>
  );
}

/* ---------------- الصفحة ---------------- */

function Header({ dark, onToggleTheme }) {
  const [open, setOpen] = useState(false);
  const links = [
    ['#features', 'المميزات'],
    ['#types', 'الأنواع'],
    ['#demo', 'جرّب الآن'],
    ['#install', 'التثبيت'],
    ['#faq', 'الأسئلة'],
  ];
  return (
    <header className="site-header">
      <div className="container header-inner">
        <a className="brand" href="#top">
          <img src="/logo.svg" alt="" width="34" height="34" />
          <span>ودجتس كوكب</span>
        </a>
        <nav className={`site-nav${open ? ' nav-open' : ''}`} aria-label="التنقل الرئيسي">
          {links.map(([href, label]) => (
            <a key={href} href={href} onClick={() => setOpen(false)}>{label}</a>
          ))}
        </nav>
        <div className="header-actions">
          <button type="button" className="icon-btn" onClick={onToggleTheme} aria-label="تبديل الوضع الداكن">
            {dark ? '☀' : '☾'}
          </button>
          <a className="btn btn-primary btn-sm" href={APK_PATH} download>تحميل APK</a>
          <button
            type="button"
            className="icon-btn nav-burger"
            aria-label="فتح القائمة"
            aria-expanded={open}
            onClick={() => setOpen((v) => !v)}
          >
            ☰
          </button>
        </div>
      </div>
    </header>
  );
}

function App() {
  const [dark, setDark] = useState(() => {
    try {
      return localStorage.getItem('kawkap_dark') !== '0';
    } catch {
      return true;
    }
  });

  useEffect(() => {
    document.documentElement.classList.toggle('dark', dark);
    try {
      localStorage.setItem('kawkap_dark', dark ? '1' : '0');
    } catch { /* التخزين محجوب */ }
  }, [dark]);

  useEffect(() => {
    const els = document.querySelectorAll('.reveal');
    if (!('IntersectionObserver' in window)) {
      els.forEach((el) => el.classList.add('reveal-in'));
      return undefined;
    }
    const io = new IntersectionObserver((entries) => {
      entries.forEach((en) => {
        if (en.isIntersecting) {
          en.target.classList.add('reveal-in');
          io.unobserve(en.target);
        }
      });
    }, { threshold: 0.12 });
    els.forEach((el) => io.observe(el));
    return () => io.disconnect();
  }, []);

  return (
    <div id="top">
      <Header dark={dark} onToggleTheme={() => setDark((v) => !v)} />

      {/* البطل */}
      <section className="hero">
        <div className="container hero-inner">
          <div className="hero-copy">
            <span className="hero-badge">✦ ودجت زجاجية احترافية — مجاني بالكامل بلا إعلانات</span>
            <h1 className="reveal">
              اصنع <span className="grad-text">ودجت شاشتك الرئيسية</span> على ذوقك — وأخيرًا مجانًا
            </h1>
            <p className="hero-sub reveal">
              تطبيق أندرويد عربي يمنحك ما تدفعه عنه التطبيقات المدفوعة: تدرّجات لونية، ٧ خطوط،
              شفافية وزوايا وحجم نص حر، معاينة حية، أزرار تعمل داخل الودجت، نسخ احتياطي —
              وكل ذلك في ملف APK أصلي بحجم <b>{AR_NUM(APK_SIZE_KB)} كيلوبايت فقط</b>.
            </p>
            <div className="hero-cta reveal">
              <a className="btn btn-primary btn-lg" href={APK_PATH} download>⬇ حمّل النسخة {APK_VERSION}</a>
              <a className="btn btn-ghost btn-lg" href="#demo">جرّب الاستوديو من هنا</a>
            </div>
            <ul className="hero-badges reveal">
              <li>✓ لا يحتاج إنترنت</li>
              <li>✓ بلا صلاحيات</li>
              <li>✓ Android 6 فأحدث</li>
              <li>✓ عربي ١٠٠٪</li>
            </ul>
          </div>
          <div className="hero-visual reveal" aria-hidden="true">
            <div className="phone-frame phone-hero">
              <div className="phone-status"><span>١٠:٢٤</span><span className="phone-status-icons">▮▮▮ 🔋</span></div>
              <div className="phone-wall">
                <div className="mini-widget mini-clock"><b>١٠:٢٤</b><span>الأربعاء ٣١ ديسمبر</span></div>
                <div className="mini-row">
                  <div className="mini-widget mini-batt">🔋 <b>٨٥٪</b></div>
                  <div className="mini-widget mini-quote">«من جدّ وجد…»</div>
                </div>
                <div className="mini-widget mini-counter"><span>كوب الماء</span><b>٥ / ٨</b>
                  <div className="mini-bar"><i style={{ width: '62%' }} /></div>
                </div>
              </div>
              <div className="phone-dock">
                <span className="phone-app-dot" /><span className="phone-app-dot" /><span className="phone-app-dot" /><span className="phone-app-dot" />
              </div>
            </div>
            <div className="float-chip fc1">🎨 ٢٢ لونًا جاهزًا + أي hex</div>
            <div className="float-chip fc2">⏱️ يُحدَّث تلقائيًا</div>
            <div className="float-chip fc3">👆 أزرار حيّة داخل الودجت</div>
          </div>
        </div>
      </section>

      {/* أرقام */}
      <section className="stats">
        <div className="container stats-grid">
          <div className="stat reveal"><b>٨</b><span>أنواع ودجت</span></div>
          <div className="stat reveal"><b>٧</b><span>خطوط × أحجام حرة</span></div>
          <div className="stat reveal"><b>{AR_NUM(APK_SIZE_KB)}KB</b><span>حجم التطبيق كاملًا</span></div>
          <div className="stat reveal"><b>٠ج</b><span>سعر — للأبد</span></div>
        </div>
      </section>

      {/* المميزات */}
      <section id="features" className="section">
        <div className="container">
          <h2 className="section-title reveal">مميزات التطبيقات المدفوعة… <span className="grad-text">مجانية عندنا</span></h2>
          <p className="section-sub reveal">كل ما تجده في محرّرات الودجت المدفوعة، ونضيف عليه ما لا تجده:</p>
          <div className="feature-grid">
            {FEATURES.map((f) => (
              <article key={f.title} className="feature-card reveal">
                <span className="feature-emoji">{f.emoji}</span>
                <h3>{f.title}</h3>
                <p>{f.desc}</p>
              </article>
            ))}
          </div>
        </div>
      </section>

      {/* الأنواع */}
      <section id="types" className="section section-alt">
        <div className="container">
          <h2 className="section-title reveal">٨ أنواع ودجت جاهزة للتخصيص</h2>
          <p className="section-sub reveal">ثبّت أي عدد تريده منها وبأي أحجام — كل ودجت بتصميم مختلف تمامًا.</p>
          <div className="type-grid">
            {TYPES.map((t) => (
              <article key={t.key} className="type-card reveal">
                <span className="type-emoji">{t.emoji}</span>
                <h3>{t.title}</h3>
                <p>{t.desc}</p>
              </article>
            ))}
          </div>
        </div>
      </section>

      {/* الاستوديو التجريبي */}
      <section id="demo" className="section">
        <div className="container">
          <h2 className="section-title reveal">جرّب الاستوديو الآن — من المتصفح</h2>
          <p className="section-sub reveal">
            هذه نسخة ويب مصغّرة من استوديو التخصيص داخل التطبيق. العب بالألوان والخطوط ثم حمّل APK لتحصل على ودجت حقيقي بنفس تصميمك.
          </p>
          <Studio />
        </div>
      </section>

      {/* الشاشات */}
      <section className="section section-alt">
        <div className="container">
          <h2 className="section-title reveal">واجهة التطبيق: بسيطة… وقوية</h2>
          <ScreensMock />
        </div>
      </section>

      {/* التثبيت */}
      <section id="install" className="section">
        <div className="container">
          <h2 className="section-title reveal">التثبيت في ٣ خطوات</h2>
          <ol className="install-steps">
            <li className="reveal">
              <span className="step-num">١</span>
              <div>
                <h3>حمّل ملف APK</h3>
                <p>اضغط زر التحميل بالأعلى. الملف اسمه <code>KawkapWidgets-{APK_VERSION}.apk</code> وحجمه {AR_NUM(APK_SIZE_KB)} كيلوبايت.</p>
              </div>
            </li>
            <li className="reveal">
              <span className="step-num">٢</span>
              <div>
                <h3>اسمح بالتثبيت</h3>
                <p>عند فتح الملف سيسألك أندرويد عن السماح «التثبيت من مصادر غير معروفة» — وافق لهذا التطبيق فقط. إذا ظهر تحذير Play Protect اضغط «تفاصيل» ثم «تثبيت على أي حال»؛ التحدير يظهر لأي تطبيق خارج المتجر ويحمل توقيعنا المستقل.</p>
              </div>
            </li>
            <li className="reveal">
              <span className="step-num">٣</span>
              <div>
                <h3>افتح التطبيق واصنع ودجتك</h3>
                <p>اختر نوعًا، خصّصه كما تحب من الاستوديو، ثم اضغط «إضافة إلى الشاشة الرئيسية» واكتملت المهمة 🎉</p>
              </div>
            </li>
          </ol>

          <details className="sha-box reveal">
            <summary>🔍 تحقّق من سلامة الملف (للمهتمين بالأمان)</summary>
            <p>بصمة SHA-256 لملف النسخة {APK_VERSION}:</p>
            <code className="sha-code">{APK_SHA256}</code>
            <p className="studio-note">قارنها بعد التحميل بأي أداة تحقق، أو بالأمر: <code>sha256sum KawkapWidgets-{APK_VERSION}.apk</code></p>
          </details>
        </div>
      </section>

      {/* الأسئلة */}
      <section id="faq" className="section section-alt">
        <div className="container container-narrow">
          <h2 className="section-title reveal">أسئلة متكررة</h2>
          <div className="faq">
            <details className="faq-item reveal">
              <summary>هل التطبيق مجاني فعلًا؟ أين الخدعة؟</summary>
              <p>مجاني ١٠٠٪: لا إعلانات، لا اشتراك، لا مشتريات داخلية، ولا نسخة Pro مقفولة. كل المميزات مفتوحة من أول تشغيل. المشروع تجربة في بناء أدوات عربية كاملة بلا شروط.</p>
            </details>
            <details className="faq-item reveal">
              <summary>هل يجمع بياناتي أو يحتاج إنترنت؟</summary>
              <p>لا. التطبيق بلا أي صلاحيات، لا يطلب إنترنت، ولا يرسل شيئًا لأي خادم. كل تصاميمك ومهامك تُخزَّن على جهازك فقط، ويمكنك تصديرها لملف والاحتفاظ به بنفسك.</p>
            </details>
            <details className="faq-item reveal">
              <summary>لماذا يظهر تحذير «تطبيق غير معروف» عند التثبيت؟</summary>
              <p>لأننا ننشر APK مستقلًا بعيدًا عن متجر Play ونمضيه بتوقيعنا الخاص. أندرويد يحذّر افتراضيًا من أي تطبيق خارج المتجر — حتى الملفات السليمة. راجع بصمة SHA-256 بالأعلى للتأكد أن ملفك هو الأصلي دون تعديل.</p>
            </details>
            <details className="faq-item reveal">
              <summary>هل يعمل على هاتفي؟</summary>
              <p>يعمل على أندرويد ٦.٠ (Marshmallow) فأحدث — أي هاتف من ٢٠١٦ تقريبًا حتى اليوم، من كل الشركات. الودجت تظهر في قائمة الودجت باسم «ودجتس كوكب».</p>
            </details>
            <details className="faq-item reveal">
              <summary>كيف أعدّل ودجتًا مثبتًا لاحقًا؟</summary>
              <p>اضغط مطولًا على الودجت نفسها واختر «تعديل» — يفتح الاستوديو على تصميمها الحالي. عدّل ما تشاء واحفظ، فيتحدّث الودجت على الشاشة فورًا.</p>
            </details>
            <details className="faq-item reveal">
              <summary>هل الودجت تستهلك البطارية؟</summary>
              <p>التصميم مبني بذكاء: الساعة والتاريخ يحدَّثان من نظام أندرويد نفسه بلا أي مؤقتات، والعد التنازلي ينبض مرة كل دقيقة فقط، والباقي يتحدّث عند الحاجة. عمليًا أثرها على البطارية لا يُذكر.</p>
            </details>
            <details className="faq-item reveal">
              <summary>هل يوجد إصدار آيفون؟</summary>
              <p>حاليًا أندرويد فقط — iOS لا يسمح بتثبيت ملفات خارج متجره إلا عبر متجر أوروبي خاص، وهذا يعني نشرًا مدفوعًا ومراجعات طويلة. إن وُجد إصدار iOS لاحقًا سيُعلن هنا.</p>
            </details>
          </div>
        </div>
      </section>

      {/* نداء أخير */}
      <section className="final-cta">
        <div className="container">
          <h2 className="reveal">جاهز تزين شاشتك الرئيسية؟</h2>
          <p className="reveal">تحميل واحد… {AR_NUM(APK_SIZE_KB)} كيلوبايت… ودجت على ذوقك خلال دقيقتين.</p>
          <a className="btn btn-light btn-lg reveal" href={APK_PATH} download>⬇ حمّل ودجتس كوكب {APK_VERSION}</a>
        </div>
      </section>

      <footer className="site-footer">
        <div className="container footer-inner">
          <div className="footer-brand">
            <img src="/logo.svg" alt="" width="30" height="30" />
            <span>ودجتس كوكب</span>
          </div>
          <p>تطبيق عربي مجاني لصناعة ودجت أندرويد — صُنع بشغف للمجتمع العربي 🤍</p>
          <nav className="footer-links" aria-label="روابط التذييل">
            <a href="#features">المميزات</a>
            <a href="#demo">الاستوديو التجريبي</a>
            <a href={APK_PATH} download>تحميل APK</a>
          </nav>
          <small>© {new Date().getFullYear()} ودجتس كوكب — APK موقّع بمفتاح مستقل • نسخة {APK_VERSION}</small>
        </div>
      </footer>
    </div>
  );
}

const rootEl = document.getElementById('root');
if (rootEl) {
  createRoot(rootEl).render(<App />);
}

export default App;
