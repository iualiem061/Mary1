# Mary VPN — سایت لندینگ

لندینگ تک‌صفحه‌ای فارسی/راست‌به‌چپ با کتابخانهٔ [Glisse](https://glisse.kelvinzhang.ca) (پیاده‌سازی Liquid Glass برای وب).

اجرا:

```sh
cd landing
npm install
npm run dev      # http://localhost:3000
```

- `app/page.tsx` همهٔ بخش‌ها؛ لینک مخزن فقط یک ثابت `REPO` در بالای همین فایل است — برای تغییر مخزن/نسخه‌ها فقط همان را عوض کنید.
- تم: `data-theme="dark"` و اکسنت `--lg-fill: #0A84FF` (آبی iOS) در `app/layout.tsx`.
- پس‌زمینه‌ها (`public/hero.jpg`، `public/aurora.jpg`) با `data-glisse-backdrop` علامت‌خورده‌اند تا شیشه‌ها آن‌ها را خم کنند.
