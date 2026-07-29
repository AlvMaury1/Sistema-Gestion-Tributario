import type { Metadata } from "next";
import { headers } from "next/headers";
import "./globals.css";

export async function generateMetadata(): Promise<Metadata> {
  const requestHeaders = await headers();
  const host =
    requestHeaders.get("x-forwarded-host") ??
    requestHeaders.get("host") ??
    "localhost:3000";
  const protocol =
    requestHeaders.get("x-forwarded-proto") ??
    (/^(localhost|127\.0\.0\.1|\[::1\])(?::|$)/.test(host)
      ? "http"
      : "https");
  const origin = `${protocol}://${host}`;
  const description =
    "Portal integral para padrón, facturación, declaraciones, pagos y fiscalización tributaria.";

  return {
    metadataBase: new URL(origin),
    title: "SGTREF · Gestión tributaria",
    description,
    openGraph: {
      type: "website",
      locale: "es_BO",
      title: "SGTREF · Tributar con claridad",
      description,
      url: origin,
      images: [
        {
          url: `${origin}/og.png`,
          width: 1734,
          height: 905,
          alt: "SGTREF — Tributar con claridad",
        },
      ],
    },
    twitter: {
      card: "summary_large_image",
      title: "SGTREF · Tributar con claridad",
      description,
      images: [`${origin}/og.png`],
    },
  };
}

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="es">
      <body>{children}</body>
    </html>
  );
}
