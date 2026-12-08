# Frontend Telco Recharge Simulator

Interfaz Vue 3 + Vuetify para la API del simulador prepago.

## Estructura

```
src/
  api/                 cliente HTTP de la API
  forms/
    frmBusquedaCliente/
      FrmBusquedaCliente.vue   # UI
      FrmBusquedaCliente.js    # logica
    frmRecarga/
      FrmRecarga.vue
      FrmRecarga.js
    frmSimulacionConsumo/
      FrmSimulacionConsumo.vue
      FrmSimulacionConsumo.js
  layouts/             menu lateral y barra
  plugins/             Vuetify
  router/
```

## Requisitos

- Node.js 20+
- API levantada (local en `8080` o VPS)

## Levantar en desarrollo

Desde esta carpeta:

```bash
npm install
npm run dev
```

Abre `http://localhost:5173`.

En desarrollo, Vite reenvia `/api` a `http://127.0.0.1:8080`.

Para apuntar a la VPS, usa el archivo `.env`:

```
VITE_API_BASE_URL=http://213.199.47.230:8080
```

## Build de produccion

```bash
npm run build
npm run preview
```

## Docker / VPS

El `docker-compose` del repo construye API + frontend.

- API: `http://213.199.47.230:8080`
- Frontend: `http://213.199.47.230:3000` (nginx; `/api` se reenvia a la API)

Al hacer push/merge a `develop`, el GitHub Action levanta ambos con:

```bash
SERVER_PORT=8080 FRONTEND_PORT=3000 docker compose up -d --build
```

## Funciones

- Busqueda de cliente por id, documento o msisdn
- Recarga `BALANCE_USD`, `DATA_MB`, `DATA_GB`
- Simulacion `CALL_MIN`, `SMS`, `NAVIGATION_MB`
- Visualizacion del saldo resultante
