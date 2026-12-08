# Prueba técnica — Analista de Desarrollo de Sistemas (Telco)

Bienvenido. Este repositorio contiene la prueba técnica del área de Desarrollo de Sistemas
para el sector telecomunicaciones.

## Contenido del repositorio

| Rama | Contenido |
|------|-----------|
| `main` | Este documento. Nada más: la descripción del desafío. |
| `develop` | El microservicio `telco-recharge-simulator`: backend REST en Spring Boot 4 + SQLite, con defectos plantados que hay que encontrar y corregir. |

**Empezá por `develop`.** Hacé fork del repositorio y trabajá sobre esa rama.

```bash
git clone git@github.com:mgaldamez/telco-recharge-simulator.git
cd telco-recharge-simulator
git checkout develop
```

Si preferís HTTPS: `git clone https://github.com/mgaldamez/telco-recharge-simulator.git`

## El desafío

El servicio simula líneas prepago: consulta de clientes y sus saldos, recargas en saldo USD y
en paquetes de datos (MB / GB), y simulación de consumo (minutos de llamada, SMS y navegación),
cobrando cada operación contra un tarifario configurable.

El servicio **no está correcto**. Tiene al menos cuatro defectos realistas y sutiles,
distribuidos entre lógica de negocio, esquema/consultas SQLite, concurrencia/transacciones y
validaciones. No están marcados en el código.

Tu trabajo:

1. **Encontrar y corregir los defectos.** Reproducirlos, corregirlos y demostrar cada
   corrección con pruebas.
2. **Dejar el servicio funcionando.** `docker compose up --build` debe levantar el servicio y
   `./mvnw test` debe pasar.
3. **Construir el frontend.** Una interfaz sobre esta API: búsqueda de cliente (por id,
   documento o número), formulario de recarga (USD / MB / GB) y simulación de consumo
   (minutos, SMS, MB), mostrando el saldo resultante.

Se evalúa la calidad del diagnóstico y de la corrección por encima del volumen de código: el
dinero tiene que estar bien calculado, dos peticiones simultáneas no pueden perder
actualizaciones y una operación rechazada debe quedar registrada de forma consistente.

## Entregables

- Correcciones aplicadas en tu fork, con los tests que las demuestran.
- El frontend, con instrucciones para levantarlo junto al servicio.
- Una nota corta: qué encontraste, cómo reprodujiste cada defecto y qué cambiaste.

Detalle completo de la API, del modelo de datos, de los datos semilla y de los ejemplos `curl`
en el `README.md` de la rama `develop`.

## Requisitos

- Java 21 o superior (el proyecto compila apuntando a Java 21)
- Docker y Docker Compose
- El repositorio incluye el Maven Wrapper (`./mvnw`), no hace falta instalar Maven
