# Vehiculos RD — Frontend

Interfaz web de la plataforma de compra y venta de vehículos (República Dominicana).

## Stack

- Angular 18
- Consume la API en `vehiculos-rd-backend`

## Cómo levantar el proyecto localmente

1. Instalar Node.js (LTS) y Angular CLI: `npm install -g @angular/cli`.
2. Instalar dependencias:
   ```bash
   npm install
   ```
3. Levantar el servidor de desarrollo:
   ```bash
   npm start
   ```
4. La app queda disponible en `http://localhost:4200`.

Nota: este es un scaffold inicial (estructura de carpetas + servicios base). Falta ejecutar `ng new` completo o generar los componentes con `ng generate component` a medida que se desarrolla cada feature.

## Estructura

```
src/app/
├── core/            # servicios, guards, interceptors (singletons de toda la app)
├── features/
│   ├── vehiculos/   # listar, buscar, publicar, detalle
│   ├── auth/        # login, registro
│   ├── perfil/      # perfil público de vendedor
│   └── admin/       # panel de moderación
└── shared/          # componentes reutilizables (botones, cards, etc.)
```

## Estado del proyecto

Scaffold inicial. Ver el documento de proyecto (`Proyecto_Plataforma_Vehiculos_RD.docx`) para el alcance completo del MVP y el roadmap.
