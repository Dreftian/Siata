# Siata Operaciones Móvil

Aplicación Android nativa construida con **Kotlin**, **Jetpack Compose** y **Material 3** para consulta operativa en tiempo real: **Pizarra de Vuelos**, **Consulta de Personal**, **Proveo GSE (Mapa en Vivo)** y **Horarios Talmita**.

**Creado por: Dreftian**

---

## Características principales

- **Pizarra de Vuelos (`Vuelos`)**
  - **3 vistas sincronizadas**:
    - `Horizontal SIATA`: tabla horizontal estilo web con desplazamiento sincronizado y colores de fila del servidor (`STYLEROW`).
    - `Responsiva (sin scroll)`: tabla de dos subfilas ajustada al ancho del dispositivo (sin desplazamiento horizontal en teléfonos y una fila completa en pantallas amplias).
    - `Tarjetas`: cuadrícula responsiva (`1 / 2 / 3` columnas según tamaño de pantalla).
  - **16 columnas configurables** (`VL`, `VS`, `TI`, `MODELO`, `ORIGEN`, `DESTINO`, `ETA`, `ETD`, `MATRÍCULA`, `PL`, `PS`, `LÍDER`, `GPU`, `ACU`, `APU`, `OBS`) con presets rápidos (`Todas`, `Esenciales`, `Equipos`) sincronizados entre la pizarra y **Ajustes**.
  - **Filtros de arribo** (`Ocultar ▾`: vuelos que ya cayeron con ATA, vuelos próximos en ruta, vuelos pendientes programados), filtros de servidor (Grupo, Aerolínea, Zona, Intervalo, Fuselaje, Tipo) y hoja de **Remolques / Servicios**.
- **Consulta Persona (`Personas`)**
  - **Buscador instantáneo** por DNI o nombres/apellidos con copia de DNI en un toque y acceso directo **Ver Horario**.
  - **Nómina por Área / Turno** compatible con **Roles ATA** y **Control Personal V2**, con indicadores de asistencia y tardanzas.
- **Proveo GSE (`Proveo`)**
  - **Live Map** con flujo WebSocket en tiempo real, geocercas del aeropuerto, búsqueda instantánea de equipos y tarjetas de telemetría/estado.
  - **Standard Map** con sondeo HTTP cada 60s y detalle de unidad.
  - Soporte para capas **Calle (OSM)** y **Satélite**, más hoja desplegable (`Más ▾`) para tipos/grupos, estados, áreas, notificaciones y credenciales SSO.
  - Sin credenciales incluidas en el código fuente: el usuario inicia sesión con su cuenta desde la app o **Ajustes**.
- **Horarios Talmita (`Horarios`)**
  - Acceso por DNI o búsqueda de integrante, resumen **HOY**, **Calendario Mensual** (7 columnas), **Lista Detallada**, **Rol Preliminar**, **Resumen del Día** (marcaciones y horas extras) y **Cursos**.
- **Sistema de Temas y Diseño Adaptable (`Ajustes`)**
  - **3 temas** con transición animada y persistencia en DataStore: **Oscuro Metal**, **Oscuro Total** (`#000000` AMOLED) y **Blanco**.
  - Toggle de **Colores SIATA Web**, **Filtros en cuadro compacto**, **Barra KPI**, **Modo compacto**, **Animaciones** y **Auto-actualización**.
  - Navegación adaptable: barra inferior en teléfonos y `NavigationRail` lateral en tablets/horizontal.

---

## Stack técnico

- **Lenguaje / Build**: Kotlin `2.3.20`, Android Gradle Plugin `9.0.1`, Gradle `9.1.0`, `minSdk 26`, `targetSdk 35`, `compileSdk 35`
- **UI**: Jetpack Compose (BOM `2025.12.01`), Material 3, Material Icons Extended, diseño responsivo (`SiataWindowSize`)
- **Estado y Persistencia**: Coroutines & `StateFlow`, ViewModel, Jetpack DataStore Preferences
- **Red y Serialización**: OkHttp `4.12.0` (REST + WebSockets), Kotlinx Serialization JSON `1.10.0`
- **Pruebas**: JUnit 4 (pruebas unitarias JVM para deserialización, formateadores, columnas y paletas)

---

## Estructura del proyecto

```text
app/src/main/java/com/siata/app/
├── core/
│   ├── data/          # Repositorios (SiataRepository, ProveoRepository)
│   ├── datastore/     # SettingsRepository, UserPreferences, FlightColumn, FlightViewMode
│   ├── designsystem/  # Paletas (3 themes + SIATA Web), SiataResponsive, componentes
│   ├── model/         # DTOs ASMX / Talmita / Proveo y helpers de formato/coordenadas
│   └── network/       # Clientes OkHttp + WebSocket (SiataApiClient, ProveoApiClient)
├── feature/
│   ├── auth/          # LoginScreen (Usuario/Clave y Acceso DNI Talmita)
│   ├── flights/       # Pizarra de Vuelos (3 vistas, 16 columnas, filtros, remolques)
│   ├── person/        # Buscador DNI/Nombre y Nómina por Área/Turno
│   ├── proveo/        # Proveo GSE (Live Map, Standard Map, canvas de mapa y extras)
│   ├── schedules/     # Horarios Talmita, marcaciones, HE y cursos
│   └── settings/      # Configuración sincronizada y créditos
└── ui/                # Navegación adaptativa (BottomBar / NavigationRail)
```

---

## Compilación y pruebas

### Requisitos
- JDK 17+ (en Windows con Android Studio, usar el JBR incluido si `java` en PATH es anterior)
- Android SDK Platform `35` y Build-Tools `35.0.0`+

### Comandos locales

```bash
# Ejecutar pruebas unitarias JVM y generar APK Debug
./gradlew testDebugUnitTest assembleDebug

# Generar APK Release (minificado con R8 y shrinkResources)
./gradlew assembleRelease
```

### Firma de Release (opcional local)
El archivo `keystore.properties` y la carpeta `keystore/` están excluidos del repositorio (`.gitignore`). Para firmar `assembleRelease` localmente, crea `keystore.properties` en la raíz:

```properties
storeFile=keystore/siata-release.jks
storePassword=TU_STORE_PASSWORD
keyAlias=siata
keyPassword=TU_KEY_PASSWORD
```

Si `keystore.properties` no existe (por ejemplo en CI), `assembleDebug` y `testDebugUnitTest` compilan sin requerir firma de release.
