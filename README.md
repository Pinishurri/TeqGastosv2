# TeqGastos – Rendición de gastos en terreno (TEQMED SPA)

Proyecto de la asignatura en parejas. Es una app Android hecha en Kotlin con Jetpack Compose (Material 3) que se conecta a dos microservicios en Spring Boot. La idea es que los técnicos de TEQMED SPA puedan rendir los gastos que hacen en terreno (peajes, almuerzos, bencina, hotel, etc.) sacándole foto a la boleta, y que después jefatura los apruebe y finanzas los pague, en vez de hacerlo con boletas en papel y una planilla a fin de mes.

Asignatura: **DSY1105 – Desarrollo de Aplicaciones Móviles** · Duoc UC · Evaluación Parcial N°4

---

## 1. Integrantes

| Integrante | Rol en el proyecto |
|---|---|
| Pedro [Apellido] | Microservicios, conexión con Retrofit, APK firmado |
| [Integrante 2] | Pantallas, validaciones, pruebas unitarias |

> Tablero Trello: [enlace al tablero](https://trello.com/) · Distribución de tareas en [`docs/TRELLO.md`](docs/TRELLO.md)

---

## 2. Funcionalidades

| Requisito | Funcionalidad | Dónde está |
|---|---|---|
| RF3.4 | Login simulado y menú distinto por rol (Técnico, Jefatura, Finanzas). Cada jefatura ve solo a los técnicos de su equipo | `LoginScreen`, `SesionViewModel`, `ms-catalogo /api/usuarios` |
| RF1.1 | Rendiciones (carpetas) con centro de costo y origen de fondos; cada gasto pertenece a una rendición | `RendicionesScreen`, `/api/rendiciones` |
| RF1.2 | Registrar gasto: fecha, monto, proveedor (RUT), folio, categoría, centro de costo, origen de fondos | `RegistroGastoScreen`, `POST /api/gastos` |
| RF1.3 | Foto de la boleta con la cámara (obligatoria). Se sube comprimida al microservicio para que jefatura y finanzas la vean | `RegistroGastoScreen`, `ImagenUtil`, `POST /api/gastos/{id}/boleta` |
| RF1.4 | Modo offline: si el microservicio no responde, el gasto se guarda en Room y se envía solo cuando vuelve la red (NetworkCallback) o con el botón Sincronizar | `GastoRepositoryImpl`, `GastoPendienteDao`, `MainActivity` |
| RF1.5 | Importar traslados de TeqRuta como gastos de combustible y peaje | `ImportarTeqRutaScreen` |
| RF2.1 | Topes por categoría: aviso en la app y validación en el backend (sobre el tope exige justificación) | `Validaciones`, `GastoService` + `ms-catalogo` |
| RF2.2 | Detección de duplicados (folio + monto + fecha + proveedor) → HTTP 409 | `GastoService.crear` |
| RF2.3 | Control de plazo: gastos con más de 30 días quedan marcados "fuera de plazo"; fechas futuras se rechazan | `GastoService` |
| RF2.4 | Jefatura aprueba, observa (con comentario) o rechaza | `AprobacionJefaturaScreen`, `PUT /api/gastos/{id}/estado` |
| RF2.5 | Bitácora de cambios de estado (fecha, hora, revisor, comentario) | `BitacoraDialog`, `GET /api/gastos/{id}/bitacora` |
| RF3.1 | Conversión de UF y USD a CLP con la API pública mindicador.cl | `IndicadorRepository`, `IndicadoresCard` |
| RF3.2 | Finanzas registra el pago (APROBADO → PAGADO) | `FinanzasScreen` |
| RF3.3 | Exportación al ERP en CSV y JSON (compartir archivo) | `ExportadorErp`, `GET /api/gastos/exportar/csv` |
| CRUD | Crear, listar, editar y eliminar gastos (solo PENDIENTE u OBSERVADO) | `DashboardScreen` + `ms-gastos` |

**Estados de un gasto**

```
PENDIENTE ──Jefatura──► APROBADO ──Finanzas──► PAGADO
    │  └──Jefatura──► RECHAZADO
    └────Jefatura──► OBSERVADO ──Técnico corrige──► PENDIENTE
```

---

## 3. Arquitectura

```
App Android (MVVM)
  Pantalla Compose ──► ViewModel ──► Repository ──► Retrofit ApiService ──HTTP/JSON──► Microservicio ──► BD H2
                                         └──► Room (cola offline)
                                         └──► Retrofit MindicadorApiService ──HTTPS──► mindicador.cl (API externa)

ms-gastos (8082) ──RestClient──► ms-catalogo (8081)   (consulta el tope de la categoría)
```

**App** (`app/src/main/java/com/duoc/teqgastos`)

| Paquete | Contenido |
|---|---|
| `data/remote` | Interfaces Retrofit (`GastoApiService`, `CatalogoApiService`, `MindicadorApiService`), `RetrofitClient` y DTOs |
| `data/local` | Room: `GastoPendiente`, `GastoPendienteDao`, `AppDatabase` (gastos sin enviar) |
| `data/repository` | Interfaces + implementaciones de repositorios, `Resultado` (Éxito/Error) y manejo de errores HTTP |
| `ui/viewmodel` | `GastoViewModel`, `SesionViewModel` (StateFlow) |
| `ui/screen` | Login, Dashboard, Registro, Aprobación, Finanzas, TeqRuta |
| `ui/components` | Componentes reutilizables (tarjeta de gasto, bitácora, desplegables, indicadores) |
| `di` | `AppContainer` (crea repositorios) y `ViewModelFactory` |
| `util` | `Validaciones` (RUT, fecha, montos, topes), `Formato`, `ExportadorErp` |

**Microservicios** (`backend/`): cada uno con capas `model` (entidades JPA) → `repository` (Spring Data JPA) → `service` (reglas de negocio) → `controller` (REST), más `dto`, `exception` (errores en JSON `{"mensaje": "..."}`) y `config` (datos iniciales).

---

## 4. Endpoints

### ms-catalogo · `http://localhost:8081`

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/usuarios/login` | Login simulado `{username, password}` → usuario con rol (401 si falla) |
| GET | `/api/usuarios?jefatura=` | Lista usuarios (sin contraseña). Con `jefatura` devuelve solo su equipo |
| GET | `/api/categorias` | Lista categorías con su tope |
| GET | `/api/categorias/{id}` | Categoría por id |
| GET | `/api/categorias/nombre/{nombre}` | Categoría por nombre (lo usa ms-gastos) |
| POST | `/api/categorias` | Crea categoría `{nombre, tope, requiereBoleta}` |
| PUT | `/api/categorias/{id}` | Actualiza categoría |
| DELETE | `/api/categorias/{id}` | Elimina categoría |
| GET | `/api/centros-costo` | Lista centros de costo |
| POST | `/api/centros-costo` | Crea centro de costo `{codigo, nombre}` |
| DELETE | `/api/centros-costo/{id}` | Elimina centro de costo |

### ms-gastos · `http://localhost:8082`

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/gastos?tecnico=&estado=` | Lista gastos (filtros opcionales) |
| GET | `/api/gastos/{id}` | Gasto por id |
| POST | `/api/gastos` | Crea gasto (valida duplicado 409, tope, plazo y fecha futura 400) |
| PUT | `/api/gastos/{id}` | Edita gasto PENDIENTE u OBSERVADO (si estaba OBSERVADO vuelve a PENDIENTE) |
| DELETE | `/api/gastos/{id}` | Elimina gasto PENDIENTE u OBSERVADO (204) |
| PUT | `/api/gastos/{id}/estado` | Cambia estado `{estado, revisor, comentario}` y registra bitácora |
| GET | `/api/gastos/{id}/bitacora` | Historial de cambios de estado |
| POST | `/api/gastos/{id}/boleta` | Sube la foto de la boleta (multipart, campo `archivo`) |
| GET | `/api/gastos/{id}/boleta` | Devuelve la foto (image/jpeg) |
| GET | `/api/rendiciones?tecnico=` | Lista rendiciones (de un técnico o todas) |
| POST | `/api/rendiciones` | Crea rendición `{nombre, centroCosto, origenFondo, tecnico}` |
| DELETE | `/api/rendiciones/{id}` | Elimina una rendición sin gastos |
| GET | `/api/gastos/exportar/csv` | CSV para el ERP (APROBADO y PAGADO) |

Ejemplo de body para `POST /api/gastos`:

```json
{
  "fecha": "2026-12-01",
  "categoria": "Alimentación",
  "centroCosto": "CC-102 - Comisiones de Servicio Macrozona Sur",
  "rutProveedor": "76123456-0",
  "folio": "55821",
  "monto": 18500,
  "monedaOriginal": "CLP",
  "origenFondo": "Reembolso",
  "imagenBoletaUri": "content://...",
  "observacion": null,
  "tecnico": "tecnico",
  "rendicionId": 1
}
```

Ambos microservicios tienen **Swagger UI** en `/swagger-ui.html` y consola de base de datos en `/h2-console` (JDBC URL `jdbc:h2:file:./data/catalogodb` o `jdbc:h2:file:./data/gastosdb`, usuario `sa`, sin clave).

### API externa · mindicador.cl

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `https://mindicador.cl/api` | Se leen `uf.valor` y `dolar.valor` para mostrar los indicadores del día y convertir montos en UF/USD a CLP |

La diferencia es que mindicador.cl no es nuestra, solo la consultamos (si se cae, la app sigue funcionando pero solo en pesos). Los microservicios sí son nuestros: nosotros hicimos las entidades, las reglas y los endpoints, y la app guarda y modifica datos en su base de datos.

---

## 5. Pasos para ejecutar

### Requisitos
- JDK 17 o superior (sirve el que trae Android Studio)
- Maven 3.9+ (o abrir los microservicios con IntelliJ / VS Code, que traen Maven)
- Android Studio con un emulador API 24+

### 5.1 Levantar los microservicios (primero ms-catalogo)

En Windows se puede hacer doble clic en `iniciar-backend.bat` (abre una ventana por microservicio). Si no, a mano:

```bash
cd backend/ms-catalogo
mvn spring-boot:run          # queda en http://localhost:8081

# en otra terminal
cd backend/ms-gastos
mvn spring-boot:run          # queda en http://localhost:8082
```

La primera vez se crean las bases H2 en `backend/*/data/` con datos de ejemplo (categorías, centros de costo, usuarios y 3 gastos).
Opcional MySQL: crear las BD `teqgastos_catalogo` y `teqgastos_gastos` y ejecutar con `-Dspring-boot.run.profiles=mysql`.

### 5.2 Ejecutar la app
1. Abrir la carpeta raíz del proyecto en Android Studio y esperar el *Gradle Sync*.
2. Iniciar un emulador y presionar **Run ▶**.
3. Ingresar con un usuario de prueba (clave `1234`):
   - `tecnico`, `tecnico2` → equipo de `jefatura`
   - `tecnico3` → equipo de `jefatura2`
   - `finanzas`

   Si ya habían levantado una versión anterior del backend, borrar las carpetas `backend/*/data` para que se carguen los datos nuevos.

> En el emulador, `10.0.2.2` apunta al `localhost` del PC. Para un **celular físico**, cambiar `GASTOS_URL` y `CATALOGO_URL` en `app/build.gradle.kts` por la IP del PC (ej. `http://192.168.1.10:8082/`) y agregar esa IP en `app/src/main/res/xml/network_security_config.xml`.

### 5.3 Ejecutar las pruebas

```bash
# App: pruebas unitarias (JUnit4 + MockK + kotlinx-coroutines-test)
./gradlew testDebugUnitTest

# App: reporte de cobertura JaCoCo → app/build/reports/coverage/test/debug/index.html
./gradlew createDebugUnitTestCoverageReport

# App: prueba de UI con Compose (requiere emulador encendido)
./gradlew connectedDebugAndroidTest

# Microservicios (JUnit5 + Mockito)
cd backend/ms-gastos && mvn test
cd backend/ms-catalogo && mvn test
```

| Clase de prueba | Qué prueba | Qué se mockea |
|---|---|---|
| `GastoViewModelTest` | carga por rol y equipo, validación, conversión UF/USD, rendiciones, crear/editar/eliminar, aprobar/observar/rechazar/pagar, bitácora, sincronización manual y automática, exportación | los 3 repositorios (MockK) |
| `SesionViewModelTest` | login correcto, campos vacíos, 401, sin conexión | `CatalogoRepository` |
| `GastoRepositoryImplTest` | respuestas OK y con error (400, 409, 500), modo offline con Room, sincronización, subida de la foto, rendiciones | `GastoApiService` (Retrofit) y `GastoPendienteDao` (Room) |
| `CatalogoEIndicadorRepositoryTest` | login, catálogos, API externa mindicador | `CatalogoApiService`, `MindicadorApiService` |
| `ValidacionesTest`, `ExportadorErpTest` | RUT (módulo 11), fechas, montos, topes, CSV/JSON | nada (funciones puras) |
| `LoginScreenTest` (androidTest) | la pantalla de login envía los eventos y muestra errores | nada (pantalla sin estado) |
| `GastoServiceTest`, `RendicionServiceTest`, `UsuarioServiceTest`, `CategoriaServiceTest` (backend) | duplicados, topes, plazos, transiciones de estado, bitácora, login | repositorios JPA y `CatalogoClient` (Mockito) |

Para la cobertura de la lógica se revisan los paquetes `ui.viewmodel`, `data.repository` y `util` del reporte.

---

## 6. APK firmado

La firma release se configura en `app/build.gradle.kts` (`signingConfigs`) leyendo `keystore.properties`:

| Dato | Valor |
|---|---|
| Keystore | `keystore/teqgastos-release.jks` (tipo JKS, RSA 2048, validez 10.000 días) |
| Alias | `teqgastos` |
| Contraseñas | ver `keystore.properties` |

**Generar el APK firmado**

- Opción A, Android Studio: *Build → Generate Signed App Bundle / APK → APK → Choose existing…* (`keystore/teqgastos-release.jks`) → alias `teqgastos` y contraseñas → variante **release** → *Create*. El APK queda en `app/release/app-release.apk`.
- Opción B, terminal: `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk` (usa `signingConfigs.release`).

Verificar la firma: `apksigner verify --print-certs app-release.apk` (en `Android/Sdk/build-tools/<versión>/`).

El APK final se guarda en [`apk/TeqGastos-release.apk`](apk/).

| APK firmado | Keystore (.jks) |
|---|---|
| ![APK firmado](docs/capturas/apk-firmado.png) | ![Keystore](docs/capturas/jks.png) |

> Nota: sabemos que en un proyecto real el `.jks` y las claves no se suben a GitHub (si se pierde la llave no se puede actualizar la app en Play Store), pero lo dejamos en el repo porque lo pide la pauta.

---

## Estructura del repositorio

```
TeqGastos/
├── app/                      # App Android (Kotlin + Compose)
├── backend/
│   ├── ms-catalogo/          # Spring Boot · categorías, centros de costo, usuarios (8081)
│   └── ms-gastos/            # Spring Boot · gastos, flujo de aprobación, bitácora (8082)
├── keystore/                 # teqgastos-release.jks
├── keystore.properties       # datos de la firma
├── apk/                      # APK release firmado
└── docs/                     # Trello y capturas
```
