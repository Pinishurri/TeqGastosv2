# Tablero Trello – TeqGastos

Listas: **Backlog · En progreso · En revisión · Hecho**
Etiquetas: 🟦 Backend · 🟩 App · 🟨 Pruebas · 🟥 Entrega

| # | Tarjeta | Etiqueta | Responsable | Checklist |
|---|---|---|---|---|
| 1 | Crear microservicio ms-catalogo | 🟦 | Pedro | Entidades Categoria, CentroCosto, Usuario · Repositorios JPA · Servicios · Controladores · DataLoader · Probar con Swagger/Postman |
| 2 | Crear microservicio ms-gastos | 🟦 | Pedro | Entidades Gasto y Bitacora · Estados y transiciones · Duplicados, topes y plazos · Exportación CSV · Comunicación con ms-catalogo |
| 3 | Pruebas de los microservicios | 🟨 | Pedro | GastoServiceTest · UsuarioServiceTest · CategoriaServiceTest |
| 4 | Integrar Retrofit con los microservicios | 🟩 | Pedro | Dependencias · DTOs · ApiServices · RetrofitClient · network_security_config |
| 5 | Repositorios y modo offline | 🟩 | Pedro | GastoRepository + Room · Sincronización de pendientes |
| 6 | API externa mindicador.cl | 🟩 | Integrante 2 | MindicadorApiService · IndicadorRepository · Card de indicadores · Conversión UF/USD en el formulario |
| 7 | Login por roles | 🟩 | Integrante 2 | SesionViewModel · LoginScreen · Menú por rol |
| 8 | Formulario de gasto con validaciones | 🟩 | Integrante 2 | RUT módulo 11 · Fecha · Monto · Folio · Foto obligatoria · Tope |
| 9 | Pantallas Aprobación y Finanzas | 🟩 | Integrante 2 | Aprobar/Observar/Rechazar · Bitácora · Registrar pago · Exportar CSV/JSON |
| 10 | CRUD en Dashboard | 🟩 | Pedro | Listar · Editar · Eliminar con confirmación · Recargar |
| 11 | Pruebas unitarias de la app | 🟨 | Integrante 2 | GastoViewModelTest · SesionViewModelTest · Repositorios · Validaciones · Cobertura JaCoCo |
| 12 | Prueba de UI Compose | 🟨 | Integrante 2 | LoginScreenTest |
| 13 | APK firmado | 🟥 | Pedro | Keystore .jks · signingConfigs · assembleRelease · Capturas |
| 15 | Rendiciones (RF1.1) | 🟦🟩 | Pedro | Entidad Rendicion · Endpoints · Pantalla Rendiciones · Selector en el formulario |
| 16 | Foto de la boleta en el servidor | 🟦🟩 | Pedro | Endpoint multipart · Compresión en la app · Ver foto en aprobación y finanzas |
| 17 | Sincronización automática y equipos | 🟩 | Integrante 2 | NetworkCallback · Filtro de equipo para jefatura · Tests |
| 14 | README y entrega | 🟥 | Ambos | 6 puntos de la pauta · Revisar commits de ambos · Subir a AVA |

> Ajustar los responsables a como se repartieron realmente el trabajo: en la defensa cada uno explica sus tarjetas y sus commits.
