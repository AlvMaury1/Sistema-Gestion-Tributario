# SGTREF Frontend

Portal responsive del Sistema de Gestión Tributaria y Recaudación Fiscal.

## Desarrollo

```bash
npm install
npm run dev
```

El portal queda disponible en `http://localhost:3000` y espera la API en
`http://localhost:8080`. Para usar otra URL, copie `.env.example` como `.env`
y modifique `NEXT_PUBLIC_API_URL`.

## Perfiles

- Administrador: padrón, usuarios, parámetros, reportes y auditoría.
- Fiscalizador: alertas, órdenes, reportes y auditoría.
- Contribuyente: facturación, productos, declaraciones, pagos y perfil tributario.

La pantalla de acceso incluye un modo demostración que no modifica datos reales.

## Validación

```bash
npm run lint
npx tsc --noEmit
npm test
```
