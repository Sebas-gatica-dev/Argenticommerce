import Image from "next/image";
import Link from "next/link";

type BrandLogoProps = {
  size?: "sm" | "lg";
  withLink?: boolean;
};

function BrandContent({ size = "sm" }: { size?: "sm" | "lg" }) {
  const iconSize = size === "lg" ? 110 : 44;

  return (
    <span className={`brand-mark brand-${size}`}>
      <Image src="/brand-cart-icon.svg" alt="ArgentiCommerce carrito" width={iconSize} height={iconSize} className="brand-icon" priority />
      <span className="brand-text">
        <span className="brand-accent">Argenti</span>
        <span className="brand-rest">Commerce</span>
      </span>
    </span>
  );
}

export function BrandLogo({ size = "sm", withLink = false }: BrandLogoProps) {
  if (withLink) {
    return (
      <Link href="/" className="brand-link" aria-label="ArgentiCommerce inicio">
        <BrandContent size={size} />
      </Link>
    );
  }

  return <BrandContent size={size} />;
}