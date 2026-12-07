import type { Metadata, Viewport } from "next";
import { Vazirmatn } from "next/font/google";
import "glisse/styles.css";
import "./globals.css";

const vazir = Vazirmatn({
  subsets: ["arabic"],
  display: "swap",
  variable: "--font-vazir",
});

export const metadata: Metadata = {
  title: "Mary VPN — کلاینت VPN اندروید با طراحی Liquid Glass",
  description:
    "Mary VPN یک کلاینت VPN اندروید، فارسی و راست‌به‌چپ است: چند موتور اتصال در یک برنامه، رابط Liquid Glass و اکسنت آبی. AGPL-3.0.",
  icons: { icon: "/logo.png" },
};

export const viewport: Viewport = {
  themeColor: "#060b14",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="fa" dir="rtl" data-theme="dark" style={{ ["--lg-fill" as string]: "#0A84FF" }}>
      <body className={vazir.variable}>{children}</body>
    </html>
  );
}
