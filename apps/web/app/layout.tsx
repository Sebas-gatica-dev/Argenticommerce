import type { Metadata } from "next";
import { Space_Grotesk, Bricolage_Grotesque } from "next/font/google";
import Link from "next/link";
import { BrandLogo } from "@/components/BrandLogo";
import "./globals.css";

const heading = Space_Grotesk({ subsets: ["latin"], variable: "--font-heading" });
const body = Bricolage_Grotesque({ subsets: ["latin"], variable: "--font-body" });

export const metadata: Metadata = {
  title: "ArgentiCommerce",
  description: "Plataforma SaaS multi-tenant para ecommerce",
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="es">
      <body className={`${heading.variable} ${body.variable}`}>
        <header className="topbar">
          <div className="container topbar-content">
            <BrandLogo withLink />
            <nav>
              <Link href="/pricing">Pricing</Link>
              <Link href="/register">Registro</Link>
              <Link href="/login">Login</Link>
              <Link href="/seller">Panel</Link>
            </nav>
          </div>
        </header>
        {children}
      </body>
    </html>
  );
}
