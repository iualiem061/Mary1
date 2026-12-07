<p align="center">
  <img src="docs/images/logo.png" width="220" alt="Mary VPN">
</p>

<h1 align="center">Mary VPN</h1>

<p align="center">
  <a href="https://github.com/iualiem061/Mary1/releases/latest"><img src="https://img.shields.io/github/v/release/iualiem061/Mary1?label=release&color=0A84FF" alt="release"></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="android">
  <img src="https://img.shields.io/badge/ABI-arm64--v8a%20%7C%20armeabi--v7a-555" alt="abi">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-AGPL--3.0-blue" alt="license"></a>
  <img src="https://img.shields.io/badge/design-FX%20Vision%20·%20Glass%20Rail-64D2FF" alt="design">
</p>

---

<div dir="rtl" id="فارسی">

## فارسی

**Mary VPN** یک کلاینت VPN اندروید، فارسی و راست‌به‌چپ است که چند موتور اتصال را در یک برنامه جمع کرده و خودش بهترین راه را برای شبکه‌ی شما پیدا می‌کند. رابط کاربری در نسخه‌ی ۲ با زبان طراحی **Mary Vision** از صفر بازطراحی شده: ناوبری با ریل شیشه‌ای عمودی لبه‌ی صفحه (جای نوار پایین)، صفحه‌ی اصلی کنسولی با گویِ اتصال و حلقه‌ی پیشرفت، اسلب‌های شیشه‌ای ضخیم با لبه‌ی نورانی، گرادیان آبی‌فیروزه‌ای برای حالت‌های فعال، پس‌زمینه‌ی مش مداری (شبکه‌ی نقطه‌ای و خط افق) و تیترهای بزرگ جمع‌شونده در همه‌ی صفحات.

### موتورها
- **Auto**: موتورها را به ترتیب امتحان می‌کند و راهی را که روی شبکه‌ی شما جواب داده به خاطر می‌سپارد.
- **Xray**: کانفیگ و اشتراک خودتان (VLESS، VMess، Trojan، Shadowsocks، Reality، WS، gRPC و …).
- **Firefox VPN**: با حساب رایگان فایرفاکس، همراه روش‌های ضدفیلتر (TLS fragment، record fragment، IP تمیز) و حالت‌های HTTP/1.1، HTTP/2 و HTTP/3.
- **Cloudflare WARP**، **Psiphon**، **Psiphon + WARP** و گزینه‌ی **WARP داخل WARP**
- **Geph**: رایگان و بدون ایمیل، رمز یا فایل؛ برنامه بار اول خودش یک حساب ناشناس رایگان می‌سازد. ورود با کد حساب Geph خودتان هم ممکن است.
- **Tor + WebTunnel** با انتخاب کشور خروجی
- **WireGuard**: کانفیگ خودتان، Proton VPN، Windscribe
- **Direct** و **DNS گیم**

### امکانات
- اشتراک خصوصی با نمایش حجم مصرفی، حجم کل و تاریخ انقضا، به‌روزرسانی یکجا و حذف گروهی
- انتخاب مکان با پرچم، پینگ، علاقه‌مندی‌ها و مکان‌های اخیر
- برنامه‌های خارج از تونل (Split tunnel)
- تست سرعت، تست مسیر، سازنده‌ی SNI و لاگ زنده
- به‌روزرسانی داخل برنامه از همین مخزن

### دانلود و نصب
آخرین نسخه را از بخش [Releases](https://github.com/iualiem061/Mary1/releases/latest) بگیرید؛ برای هر پردازنده یک فایل جداگانه منتشر می‌شود (اندروید ۷ به بالا):

- `MaryVPN-<نسخه>-arm64-v8a.apk` — گوشی‌های ۶۴ بیتی (اکثر گوشی‌های امروزی)
- `MaryVPN-<نسخه>-armeabi-v7a.apk` — گوشی‌های ۳۲ بیتی قدیمی‌تر
- `MaryVPN-<نسخه>-x86_64.apk` — شبیه‌سازها و کروم‌بوک‌های ۶۴ بیتی
- `MaryVPN-<نسخه>-x86.apk` — شبیه‌سازهای ۳۲ بیتی (موتورهای اتصال محدودتر)
- `MaryVPN-<نسخه>-universal.apk` — همهٔ پردازنده‌ها در یک فایل (حجم بیشتر)

اگر مطمئن نیستید، اول arm64-v8a را امتحان کنید. به‌روزرسانی داخل برنامه هم خودش فایل مناسب پردازندهٔ شما را برمی‌دارد.

### سایت لندینگ
لندینگ فارسی با کتابخانهٔ Glisse (Liquid Glass برای وب) در پوشهٔ [`landing/`](landing/README.md) آماده است: `cd landing && npm install && npm run dev`

### ساخت از سورس
ساخت فقط با GitHub Actions انجام می‌شود (`.github/workflows/build.yml`). برای جزئیات فنی `docs/HANDOFF.md` را ببینید. مخزن باید امضای release خودش (secrets `SIGNING_*`) را داشته باشد.

### مجوز و سپاس
این برنامه تحت مجوز GNU AGPL-3.0 منتشر می‌شود (اطلاعیه‌ها در `LICENSE`، `NOTICE.md` و `THIRD_PARTY_NOTICES.md`).
Mary VPN یک فورک مستقل با نام، نشان و رابط کاربری جدید از [زنجیره‌ی Simorgh / Blackdey](https://github.com/luciferee6ih/blackdey) و بالادست آن است؛ سپاس از پروژه‌های Aether و Blackdey و همه‌ی کتابخانه‌های متن‌باز استفاده‌شده. نام و نشان Mary VPN جزو مجوز کد نیست.

</div>

---

<div id="english">

## English

**Mary VPN** is a Persian-first (RTL) Android VPN client that bundles several connection engines in one app and picks the route that works on your network. Version 2 rebuilds the whole UI in the **Mary Vision** design language: navigation moves into a detached vertical glass rail on the leading edge (no bottom bar), the home screen becomes a connection console with an orb and a progress ring, thick edge-lit glass slabs, a blue-to-cyan brand gradient for active states, an orbital-mesh backdrop (dot grid + horizon) and large collapsing titles on every page.

### Engines
- **Auto**: tries engines in order and remembers what worked on your network.
- **Xray**: your own configs and subscriptions (VLESS, VMess, Trojan, Shadowsocks, Reality, WS, gRPC, …).
- **Firefox VPN**: free Firefox account, with anti-censorship methods (TLS fragment, record fragment, clean IP) and HTTP/1.1, HTTP/2 and HTTP/3 modes.
- **Cloudflare WARP**, **Psiphon**, **Psiphon + WARP**, and a **WARP-in-WARP** option
- **Geph**: free, no e-mail, password or file; on first use the app makes an anonymous free account itself.
- **Tor + WebTunnel** with exit-country selection
- **WireGuard**: your own config, Proton VPN, Windscribe
- **Direct** and **Game DNS**

### Features
- Private subscriptions with used/total data and expiry, refresh-all and bulk delete
- Location picker with flags, ping, favourites and recents
- Split tunnelling (apps outside the tunnel)
- Speed test, route test, SNI builder and live log
- In-app updates from this repository

### Download
Get the APK for your CPU from [Releases](https://github.com/iualiem061/Mary1/releases/latest) (Android 7.0+):

- `MaryVPN-<version>-arm64-v8a.apk` — 64-bit phones (most devices)
- `MaryVPN-<version>-armeabi-v7a.apk` — older 32-bit phones
- `MaryVPN-<version>-x86_64.apk` — 64-bit emulators and Chromebooks
- `MaryVPN-<version>-x86.apk` — 32-bit emulators (reduced engine set)
- `MaryVPN-<version>-universal.apk` — every CPU in one file (larger)

Not sure? Try arm64-v8a first. The in-app updater picks the right one for your device.

### Landing site
A Persian RTL landing built with the Glisse library (Liquid Glass for the web) lives in [`landing/`](landing/README.md): `cd landing && npm install && npm run dev`

### Building
Builds run in GitHub Actions (`.github/workflows/build.yml`). Supply your own release signing via repository secrets (`SIGNING_KEYSTORE_B64`, `SIGNING_PASSWORD`). See `docs/HANDOFF.md` for technical notes.

### Licence and credits
Released under GNU AGPL-3.0 (see `LICENSE`, `NOTICE.md` and `THIRD_PARTY_NOTICES.md`).
Mary VPN is an independent fork with its own name, artwork and UI, based on the [Simorgh / Blackdey lineage](https://github.com/luciferee6ih/blackdey) and its upstream — thanks to the Aether and Blackdey projects and all bundled open-source libraries. The Mary VPN name and artwork are not covered by the code licence.

</div>
