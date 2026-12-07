"use client";

import { useState } from "react";
import {
  Button,
  Dialog,
  Glass,
  Menu,
  Progress,
  SegmentedControl,
  Slider,
  Switch,
  TabBar,
  Toolbar,
  ToolbarTitle,
} from "glisse";

/* ------------------------------------------------------------------ brand */
// لینک مخزن: فعلاً فقط همین یک ثابت را عوض کنید تا همه‌جای صفحه به‌روز شود.
const REPO = "https://github.com/iualiem061/Mary1";

/* ------------------------------------------------------------------ icons */
// آیکون‌های SVG با currentColor و بدون width/height — glisse خودش اندازه می‌دهد.
const IconHome = () => (
  <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth={1.8} strokeLinecap="round" strokeLinejoin="round" aria-hidden>
    <path d="M2.5 7.5 8 2.5l5.5 5" />
    <path d="M4 7.5v5.5h8V7.5" />
  </svg>
);
const IconBolt = () => (
  <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth={1.6} strokeLinecap="round" strokeLinejoin="round" aria-hidden>
    <path d="M9 2 3.5 9h4L7 14l5.5-7h-4L9 2Z" />
  </svg>
);
const IconKey = () => (
  <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth={1.6} strokeLinecap="round" aria-hidden>
    <circle cx="5" cy="8" r="2.6" />
    <path d="M7.6 8h6M11.6 8v2.4M13.6 8v1.8" />
  </svg>
);
const IconCloud = () => (
  <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth={1.6} strokeLinecap="round" strokeLinejoin="round" aria-hidden>
    <path d="M4.5 12h7a2.5 2.5 0 1 0-1.2-4.7A3.5 3.5 0 0 0 4 8.5 2 2 0 0 0 4.5 12Z" />
  </svg>
);
const IconLayers = () => (
  <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth={1.6} strokeLinecap="round" strokeLinejoin="round" aria-hidden>
    <path d="m8 2.5 5.5 3L8 8.5 2.5 5.5 8 2.5Z" />
    <path d="m2.5 8.5 5.5 3 5.5-3" />
  </svg>
);
const IconHub = () => (
  <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth={1.6} strokeLinecap="round" aria-hidden>
    <circle cx="8" cy="8" r="1.8" />
    <circle cx="3" cy="4" r="1.4" />
    <circle cx="13" cy="4" r="1.4" />
    <circle cx="3" cy="12" r="1.4" />
    <circle cx="13" cy="12" r="1.4" />
    <path d="M4.2 4.9 6.6 6.9M11.8 4.9 9.4 6.9M4.2 11.1 6.6 9.1M11.8 11.1 9.4 9.1" />
  </svg>
);
const IconCompass = () => (
  <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth={1.6} strokeLinecap="round" strokeLinejoin="round" aria-hidden>
    <circle cx="8" cy="8" r="5.5" />
    <path d="m10.5 5.5-1.7 4.3-4.3 1.7 1.7-4.3 4.3-1.7Z" />
  </svg>
);
const IconGame = () => (
  <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth={1.6} strokeLinecap="round" strokeLinejoin="round" aria-hidden>
    <rect x="2" y="5" width="12" height="7" rx="3" />
    <path d="M5.5 7.5v2M4.5 8.5h2M10.5 8h.01M12 9.5h.01" />
  </svg>
);
const IconShield = () => (
  <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth={1.6} strokeLinecap="round" strokeLinejoin="round" aria-hidden>
    <path d="M8 2 3.5 3.5v4c0 3 1.9 5.2 4.5 6.5 2.6-1.3 4.5-3.5 4.5-6.5v-4L8 2Z" />
    <path d="m6.2 7.8 1.3 1.3 2.4-2.6" />
  </svg>
);
const IconGlobe = () => (
  <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth={1.5} strokeLinecap="round" aria-hidden>
    <circle cx="8" cy="8" r="5.8" />
    <path d="M2.2 8h11.6M8 2.2c1.8 1.6 2.7 3.6 2.7 5.8S9.8 12.2 8 13.8c-1.8-1.6-2.7-3.6-2.7-5.8S6.2 3.8 8 2.2Z" />
  </svg>
);
const IconGauge = () => (
  <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth={1.6} strokeLinecap="round" aria-hidden>
    <path d="M3 11a5.6 5.6 0 1 1 10 0" />
    <path d="m8 8.5 2.5-2.8" />
    <circle cx="8" cy="11" r="0.9" fill="currentColor" stroke="none" />
  </svg>
);
const IconFire = () => (
  <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth={1.6} strokeLinecap="round" strokeLinejoin="round" aria-hidden>
    <path d="M8 2c2 2.4 4 3.7 4 6.4A4 4 0 1 1 4 8.4C4 7 4.8 6 5.6 5c.2 1 .8 1.7 1.6 2C7 5 7.6 3.5 8 2Z" />
  </svg>
);

/* --------------------------------------------------------------- contents */
type Engine = { name: string; icon: React.ReactNode; desc: string; tags: ("free" | "own")[] };

const ENGINES: Engine[] = [
  { name: "Auto (خودکار)", icon: <IconBolt />, desc: "موتورها را به ترتیب امتحان می‌کند و راهی را که روی شبکه‌ی شما جواب داده به خاطر می‌سپارد.", tags: ["free"] },
  { name: "Xray", icon: <IconKey />, desc: "کانفیگ و اشتراک خودتان: VLESS، VMess، Trojan، Shadowsocks، Reality، WS و gRPC.", tags: ["own"] },
  { name: "Firefox VPN", icon: <IconFire />, desc: "با حساب رایگان فایرفاکس؛ همراه روش‌های ضدفیلتر (TLS fragment، IP تمیز) و HTTP/1 تا HTTP/3.", tags: ["free"] },
  { name: "Cloudflare WARP", icon: <IconCloud />, desc: "تونل WARP کلودفلر، حتی WARP داخل WARP برای پایداری بیشتر.", tags: ["free"] },
  { name: "Psiphon", icon: <IconGlobe />, desc: "شبکه‌ی گسترده و مقاوم Psiphon؛ تنها یا همراه WARP.", tags: ["free"] },
  { name: "Geph", icon: <IconHub />, desc: "رایگان و بدون ایمیل و رمز؛ بار اول خودش یک حساب ناشناس می‌سازد.", tags: ["free"] },
  { name: "Tor + WebTunnel", icon: <IconLayers />, desc: "شبکه‌ی Tor از روی پل‌های WebTunnel، با انتخاب کشور خروجی.", tags: ["free"] },
  { name: "WireGuard", icon: <IconKey />, desc: "کانفیگ خودتان، Proton VPN یا Windscribe با حساب خودتان.", tags: ["own"] },
  { name: "Direct", icon: <IconCompass />, desc: "مستقیم و بدون سرور؛ عبور از سانسور با روش‌های ضدفیلتر.", tags: ["free"] },
  { name: "DNS گیم", icon: <IconGame />, desc: "سریع‌ترین DNS برای بازی؛ فقط DNS از تونل می‌گذرد و پینگ پایین می‌ماند.", tags: ["free"] },
];

const FILTERS = [
  { value: "all", label: "همه" },
  { value: "free", label: "رایگان" },
  { value: "own", label: "کانفیگ خودتان" },
];

function scrollTo(id: string) {
  document.getElementById(id)?.scrollIntoView({ behavior: "smooth", block: "start" });
}

/* ------------------------------------------------------------------ page */
export default function Home() {
  const [engineFilter, setEngineFilter] = useState("all");
  const [killSwitch, setKillSwitch] = useState(true);
  const [splitTunnel, setSplitTunnel] = useState(true);
  const [autoUpdate, setAutoUpdate] = useState(true);

  // زمین بازی ظاهر
  const [blur, setBlur] = useState(24);
  const [squircle, setSquircle] = useState("round");
  const [refraction, setRefraction] = useState(true);
  const [demoTab, setDemoTab] = useState("home");

  // شبیه‌سازی به‌روزرسانی
  const [updating, setUpdating] = useState(false);
  const [progress, setProgress] = useState<number | null>(null);
  const [upToDate, setUpToDate] = useState(false);

  // دیالوگ دانلود
  const [downloadOpen, setDownloadOpen] = useState(false);

  const runUpdate = () => {
    if (updating) return;
    setUpdating(true);
    setUpToDate(false);
    setProgress(0);
    const timer = setInterval(() => {
      setProgress((p) => {
        const next = (p ?? 0) + 0.07 + Math.random() * 0.06;
        if (next >= 1) {
          clearInterval(timer);
          setUpdating(false);
          setUpToDate(true);
          return 1;
        }
        return next;
      });
    }, 140);
  };

  const openStore = () => {
    window.open(`${REPO}/releases/latest`, "_blank", "noopener");
    setDownloadOpen(false);
  };

  const engines = ENGINES.filter((e) =>
    engineFilter === "all" ? true : engineFilter === "free" ? e.tags.includes("free") : e.tags.includes("own"),
  );

  return (
    <div className="page">
      {/* ---------------------------------------------------------------- hero */}
      <header className="hero">
        <img className="hero-backdrop" data-glisse-backdrop="" src="/hero.jpg" alt="" />
        <div className="hero-toolbar">
          <Toolbar
            aria-label="نوار بالا"
            items={[
              [{ label: "خانه", icon: <IconHome />, onSelect: () => scrollTo("engines") }],
              <ToolbarTitle title="Mary VPN" subtitle="FX Studio · اندروید" />,
              "spacer",
              [{ label: "موتورها", onSelect: () => scrollTo("engines") }, { label: "امکانات", onSelect: () => scrollTo("features") }],
              <Menu
                aria-label="بیشتر"
                items={[
                  { label: "زمین بازی شیشه", onSelect: () => scrollTo("playground") },
                  { label: "دانلود", onSelect: () => scrollTo("download") },
                ]}
              />,
            ]}
          />
        </div>

        <div className="hero-inner">
          <img src="/logo.png" alt="نشان Mary VPN" width={132} height={132} style={{ borderRadius: "32px", filter: "drop-shadow(0 18px 40px rgba(10,132,255,0.35))" }} />
          <h1 className="hero-title">Mary VPN</h1>
          <p className="hero-sub">
            کلاینت VPN اندروید، فارسی و راست‌به‌چپ — چند موتور اتصال در یک برنامه، با رابط کاربری
            <span className="hero-badge"> FX Studio</span>: چیدمان تمیز با نوار پایین، سطوح روشن و دقیق، دکمه اتصال بزرگ و حرکت فنری.
          </p>
          <div className="hero-ctas">
            <Button variant="filled" icon={<IconShield />} onClick={() => setDownloadOpen(true)}>
              دانلود برای اندروید
            </Button>
            <Button icon={<IconGauge />} onClick={() => scrollTo("engines")}>
              دیدن موتورها
            </Button>
          </div>
        </div>

        <div className="stats">
          {[
            ["۱۱+ موتور اتصال", <IconBolt key="b" />],
            ["اندروید ۷ به بالا", <IconShield key="s" />],
            ["فارسی و راست‌به‌چپ", <IconGlobe key="g" />],
            ["AGPL-3.0 متن‌باز", <IconLayers key="l" />],
          ].map(([label, icon]) => (
            <Glass key={String(label)} style={{ borderRadius: 999, padding: "10px 18px", display: "flex", alignItems: "center", gap: 9 }}>
              <span style={{ display: "inline-flex", color: "#6FB1FF", width: 18 }}>{icon}</span>
              <strong style={{ fontSize: 13.5, fontWeight: 700 }}>{label}</strong>
            </Glass>
          ))}
        </div>
      </header>

      {/* ------------------------------------------------------------- engines */}
      <div className="band">
        <img className="band-backdrop" data-glisse-backdrop="" src="/aurora.jpg" alt="" />
        <section className="section" id="engines">
          <div className="section-head">
            <span className="section-eyebrow">موتورها</span>
            <h2 className="section-title">هر راه اتصال که لازم شود، در یک برنامه</h2>
            <p className="section-sub">
              از رایگان‌ها (WARP، Psiphon، Geph، Tor) تا کانفیگ و اشتراک خودتان (Xray، WireGuard) — و حالت Auto
              که خودش بهترین راه را برای شبکه‌ی شما پیدا می‌کند.
            </p>
            <SegmentedControl
              aria-label="دسته‌بندی موتورها"
              items={FILTERS}
              value={engineFilter}
              onValueChange={setEngineFilter}
            />
          </div>
          <div className="grid">
            {engines.map((e) => (
              <Glass key={e.name} style={{ borderRadius: 20 }} className="card">
                <div className="card-title">
                  <span className="card-icon">{e.icon}</span>
                  {e.name}
                </div>
                <p className="card-desc">{e.desc}</p>
              </Glass>
            ))}
          </div>
        </section>
      </div>

      {/* ----------------------------------------------------------- features */}
      <div className="band">
        <img className="band-backdrop" data-glisse-backdrop="" src="/hero.jpg" alt="" />
        <section className="section" id="features">
          <div className="section-head">
            <span className="section-eyebrow">امکانات</span>
            <h2 className="section-title">کنترل کامل، مثل تنظیمات اندروید</h2>
            <p className="section-sub">همه‌چیز سر جای خودش است: از کیل‌سوییچ و Split Tunnel تا اشتراک‌ها با حجم و تاریخ انقضا.</p>
          </div>
          <div className="grid">
            {[
              { icon: <IconShield />, title: "کیل‌سوییچ", desc: "با قطع‌شدن ناگهانی تونل، اینترنت مسدود می‌شود تا هیچ بسته‌ای بیرون از تونل نرود.", on: killSwitch, set: setKillSwitch },
              { icon: <IconLayers />, title: "Split Tunnel", desc: "برنامه‌هایی که انتخاب کنید بیرون از تونل می‌مانند؛ بانک و بازی، مستقیم.", on: splitTunnel, set: setSplitTunnel },
              { icon: <IconCloud />, title: "به‌روزرسانی داخل برنامه", desc: "برنامه خودش نسخه‌ی جدید را از مخزن رسمی پیدا و نصب می‌کند.", on: autoUpdate, set: setAutoUpdate },
            ].map((f) => (
              <Glass key={f.title} style={{ borderRadius: 22 }} className="feature-row">
                <div className="feature-text">
                  <div className="card-title">
                    <span className="card-icon">{f.icon}</span>
                    {f.title}
                  </div>
                  <p className="card-desc">{f.desc}</p>
                </div>
                <Switch aria-label={f.title} checked={f.on} onCheckedChange={f.set} />
              </Glass>
            ))}
            <Glass style={{ borderRadius: 22 }} className="feature-row">
              <div className="feature-text">
                <div className="card-title">
                  <span className="card-icon"><IconGauge /></span>
                  تست سرعت و مسیر
                </div>
                <p className="card-desc">
                  تست سرعت، تست مسیر کانفیگ، سازنده‌ی SNI و لاگ زنده برای عیب‌یابی.
                  <br />
                  <span className="muted">این‌جا یک شبیه‌سازی به‌روزرسانی:</span>
                </p>
                {progress !== null && <Progress aria-label="پیشرفت به‌روزرسانی" value={progress} />}
                {upToDate && <span style={{ color: "#30D158", fontSize: 13, fontWeight: 700 }}>برنامه به‌روز است ✓</span>}
              </div>
              <Button loading={updating} onClick={runUpdate} icon={<IconCloud />}>
                {updating ? "بررسی…" : "شبیه‌سازی به‌روزرسانی"}
              </Button>
            </Glass>
          </div>
        </section>
      </div>

      {/* --------------------------------------------------------- playground */}
      <div className="band">
        <img className="band-backdrop" data-glisse-backdrop="" src="/aurora.jpg" alt="" />
        <section className="section" id="playground">
          <div className="section-head">
            <span className="section-eyebrow">زمین بازی طراحی</span>
            <h2 className="section-title">ظاهر برنامه را خودتان تنظیم کنید</h2>
            <p className="section-sub">
              پوسته، رنگ، شکل گوشه‌ها و حالت نمایش همان چیزهایی هستند که در اپ قابل تنظیم‌اند — این‌جا زنده امتحان‌شان کنید.
            </p>
          </div>
          <div
            className="playground"
            style={{
              ["--lg-blur" as string]: `${blur}px`,
              ["--lg-corner-shape" as string]: squircle,
            }}
            data-glisse-refraction={refraction ? "on" : "off"}
          >
            <Glass style={{ borderRadius: 24 }} className="playground-controls">
              <div>
                <div className="control-label">ماتی شیشه — {blur} پیکسل</div>
                <Slider aria-label="ماتی شیشه" min={0} max={40} value={blur} onValueChange={setBlur} />
              </div>
              <div>
                <div className="control-label">شکل گوشه‌ها</div>
                <SegmentedControl
                  aria-label="شکل گوشه‌ها"
                  items={[{ value: "round", label: "گرد" }, { value: "squircle", label: "اسکویرکل" }]}
                  value={squircle}
                  onValueChange={setSquircle}
                />
              </div>
              <label style={{ display: "flex", justifyContent: "space-between", alignItems: "center", gap: 12 }}>
                <span className="control-label" style={{ margin: 0 }}>انکسار نور در لبهٔ شیشه</span>
                <Switch aria-label="انکسار نور" checked={refraction} onCheckedChange={setRefraction} />
              </label>
            </Glass>
            <Glass style={{ borderRadius: 28 }} className="playground-panel">
              <p className="playground-text">
                این پنل شیشهٔ زنده است — با ماتی، گوشه‌ها و انکسار بالا، همین لحظه عوض می‌شود.
              </p>
              <TabBar
                aria-label="پیش‌نمایش زبانه‌ها"
                items={[
                  { value: "home", label: "خانه", icon: <IconHome /> },
                  { value: "engines", label: "موتورها", icon: <IconBolt /> },
                  { value: "settings", label: "تنظیمات", icon: <IconCompass /> },
                ]}
                value={demoTab}
                onValueChange={setDemoTab}
              />
            </Glass>
          </div>
        </section>
      </div>

      {/* ------------------------------------------------------------ download */}
      <section className="section download" id="download">
        <h2 className="download-title">Mary VPN را امتحان کنید</h2>
        <p className="download-sub">
          برای گوشی‌های ۶۴ بیتی فایل arm64-v8a و برای گوشی‌های ۳۲ بیتی قدیمی‌تر فایل armeabi-v7a را نصب کنید (اندروید ۷ به بالا).
          اگر مطمئن نیستید، اول arm64-v8a را امتحان کنید.
        </p>
        <div className="hero-ctas">
          <Button variant="filled" icon={<IconShield />} onClick={() => setDownloadOpen(true)}>
            دانلود APK
          </Button>
          <Button icon={<IconGauge />} onClick={scrollToEnginesFixed}>
            مرور موتورها
          </Button>
        </div>
      </section>

      {/* -------------------------------------------------------------- footer */}
      <footer className="footer">
        <Glass style={{ borderRadius: 28, padding: "28px 34px", display: "flex", flexDirection: "column", gap: 14, alignItems: "center", maxWidth: 760 }}>
          <div className="wordmark">
            <img src="/logo.png" alt="" width={44} height={44} style={{ borderRadius: 12 }} />
            Mary VPN
          </div>
          <p className="footer-note">
            Mary VPN نرم‌افزار آزاد با مجوز AGPL-3.0 است و به‌عنوان یک فورک مستقل با نام، نشان و رابط کاربری جدید، بر پایه‌ی زنجیره‌ی
            پروژه‌های متن‌باز Aether و Blackdey ساخته شده است؛ سپاس از همه‌ی کتابخانه‌های متن‌باز استفاده‌شده.
          </p>
          <p className="footer-note muted">© {new Date().getFullYear()} Mary VPN · فارسی و راست‌به‌چپ</p>
        </Glass>
      </footer>

      {/* ------------------------------------------------------------ dialogs */}
      <Dialog
        open={downloadOpen}
        onOpenChange={setDownloadOpen}
        title="کدام نسخه را می‌خواهید؟"
        description="برای گوشی‌های ۶۴ بیتی arm64-v8a و برای گوشی‌های ۳۲ بیتی قدیمی‌تر armeabi-v7a."
        actions={
          <>
            <Button onClick={() => setDownloadOpen(false)}>بستن</Button>
            <Button variant="filled" onClick={openStore}>
              صفحهٔ نسخه‌ها
            </Button>
          </>
        }
      />
    </div>
  );
}

function scrollToEnginesFixed() {
  document.getElementById("engines")?.scrollIntoView({ behavior: "smooth", block: "start" });
}
