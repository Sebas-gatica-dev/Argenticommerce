import Link from "next/link";

export default function NotFound() {
  return (
    <main className="form-page">
      <section className="container card">
        <h1>Tienda no encontrada</h1>
        <p className="lead">El tenant solicitado no existe o no esta activo.</p>
        <Link href="/" className="btn primary">
          Volver al inicio
        </Link>
      </section>
    </main>
  );
}