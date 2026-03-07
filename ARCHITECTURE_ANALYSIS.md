# Análisis de Arquitectura - Plugin Nodes (Minecraft)

## 1. Descripción General

**Nodes** es un plugin de Minecraft basado en Bukkit/Paper que implementa un sistema completo de gestión territorial, diplomacia, guerra y economía para servidores multijugador. Está escrito en **Kotlin** y compilado para la plataforma Paper (fork optimizado de Spigot/Bukkit).

## 2. Información de Versiones

### Versión Actual del Proyecto
- **Plugin Version**: 0.0.13
- **Kotlin Version**: 2.0.20
- **JVM Target**: 17 (Java Development Kit 17)
- **Gradle**: 8.3.2 (Shadow JAR para empaquetar)

### Versión de Minecraft
- **Target Configurado**: 1.21
- **Paper API Actual**: 1.20.2-R0.1-SNAPSHOT ⚠️ **INCONSISTENCIA DETECTADA**
- **API Version (plugin.yml)**: 1.16 (compatibilidad mínima)

**PROBLEMA**: La versión de Paper API (1.20.2) no coincide con el target configurado (1.21). Para compilar correctamente con Minecraft 1.21.4, es necesario actualizar a Paper API 1.21.4.

## 3. Estructura del Proyecto

```
nodes/
├── build.gradle.kts              # Configuración de Gradle
├── settings.gradle.kts           # Configuración de módulos
├── src/
│   ├── main/
│   │   ├── kotlin/phonon/nodes/
│   │   │   ├── NodesPlugin.kt     # Entry point - Implementa JavaPlugin
│   │   │   ├── Nodes.kt           # Core API/Engine - Singleton con todas las operaciones
│   │   │   ├── Config.kt          # Configuración global
│   │   │   ├── Message.kt         # Sistema de mensajes
│   │   │   ├── WorldMap.kt        # Gestión del mapa
│   │   │   ├── PlayerScoreboardManager.kt
│   │   │   ├── commands/          # Comandos del plugin
│   │   │   ├── listeners/         # Event listeners de Bukkit
│   │   │   ├── objects/           # Entidades del dominio
│   │   │   ├── gui/              # Sistema de interfaz gráfica
│   │   │   ├── tasks/            # Tareas asincrónicas
│   │   │   ├── constants/        # Constantes globales
│   │   │   ├── events/           # Eventos personalizados del plugin
│   │   │   ├── war/              # Sistema de guerra (FlagWar)
│   │   │   ├── serdes/           # Serialización/Deserialización JSON
│   │   │   ├── utils/            # Utilidades varias
│   │   │   └── chat/             # Sistema de chat
│   │   └── resources/
│   │       ├── plugin.yml        # Descriptor del plugin
│   │       └── config.yml        # Configuración por defecto
│   └── test/
│       └── kotlin/phonon/nodes/
└── lib/                          # Librerías externas
```

## 4. Arquitectura de Componentes Principales

### 4.1 Core Engine (Nodes.kt)

**Patrón**: Singleton object (contenedor central de todas las operaciones)

**Responsabilidades**:
- Gestión del mundo (territorios, chunks, recursos)
- Gestión de entidades (ciudades, naciones, residentes)
- Persistencia (carga/guardado de JSON)
- Integración con otros plugins (Dynmap, ProtocolLib)
- Gestión de guerras (FlagWar)

**Estructuras de Datos Principales**:
```kotlin
resourceNodes: HashMap<String, ResourceNode>      // Definiciones de nodos
territoryChunks: HashMap<Coord, TerritoryChunk>   // Grid territorial
territories: HashMap<TerritoryId, Territory>      // Territorios del mundo
towns: LinkedHashMap<String, Town>                // Ciudades
nations: LinkedHashMap<String, Nation>            // Naciones
residents: LinkedHashMap<UUID, Resident>          // Jugadores residentes
```

### 4.2 Plugin Entry Point (NodesPlugin.kt)

**Patrón**: Implementa `JavaPlugin` de Bukkit

**Ciclo de vida**:
1. `onEnable()`: Inicializa configuración, carga mundo, registra listeners y comandos
2. `onDisable()`: Limpia recursos, guarda datos, desregistra listeners

**Responsabilidades**:
- Inicializar el engine Nodes
- Registrar event listeners
- Registrar comandos
- Detectar plugins hook (Dynmap, ProtocolLib)
- Gestionar managers de background tasks

### 4.3 Sistema de Comandos

**Estructura de Comandos Disponibles**:
- `/town` - Gestión de ciudades
- `/nation` - Gestión de naciones
- `/ally` - Alianzas entre ciudades/naciones
- `/war` - Declarar guerra
- `/peace` - Solicitar paz
- `/truce` - Ver treguas
- `/nodes` - Información general
- `/nodesadmin` - Comandos administrativos
- `/player` - Info del jugador
- `/chatchannel` - Canales de chat

**Patrón**: Cada comando hereda de estructura base que implementa:
- Validación de argumentos
- Autocompletado (TabCompleter)
- Manejo de permisos
- Mensajes de ayuda

### 4.4 Sistema de Event Listeners (15 listeners)

**Categorías**:
1. **Protección**: ChestProtect, WorldListener
2. **Chat**: ChatListener, NametagListener
3. **Diplomacia**: AllianceListener, TruceExpiredListener
4. **Economía**: IncomeInventoryListener, EntityBreedListener
5. **Gameplay**: BlockGrowListener, AFKKickListener, PlayerMovieListener, SheepListener
6. **Interfaz**: GuiListener
7. **Fallback**: DisabledWorldListener (desactiva cuando hay errores)

### 4.5 Sistema de Objetos de Dominio

**Entidades Principales** (en `objects/`):
- **Territory**: Territorio reclamado por una ciudad
- **Town**: Agrupación de jugadores + territorios
- **Nation**: Alianza de ciudades
- **Resident**: Wrapper de jugador específico del plugin
- **ResourceNode**: Nodos de recursos (minerales, etc.)
- **OreDeposit**: Depósitos de mineral
- **Nametag**: Tags visuales de territorios/ciudades
- **TownOutpost**: Puestos avanzados de ciudades
- **Minimap**: Minimapa del jugador

### 4.6 Sistema de Guerra (war/)

**Componente**: `FlagWar` object

**Características**:
- Guerra por captura de banderas
- Treguas entre bandos
- Eventos de ataque: WarAttackStartEvent, WarAttackFinishEvent, WarAttackCancelEvent

### 4.7 Sistema de Interfaz Gráfica (gui/)

**Componentes**:
- GuiWindow, GuiButton, GuiLabel
- GuiElement (base)
- GuiSlot (inventario)
- GuiObjectList (listas interactivas)
- ItemIcon (iconos de objetos)

### 4.8 Persistencia (serdes/)

**Formato**: JSON (usando GSON)

**Archivos de Guardado**:
- `world.json`: Territorio y recursos
- `towns.json`: Datos de ciudades y naciones
- `war.json`: Estado de guerras
- `truce.json`: Treguas activas

### 4.9 Managers de Tareas (tasks/)

**Gestión de Procesos Asincrónico**:
- SaveManager: Guarda datos periodicamente (cada 10 minutos)
- PeriodicTickManager: Tick principal (cada 60 segundos)
- OverMaxClaimsReminder: Recordatorios de límite de terreno
- Nametag: Actualiza tags visuales (cada 4 segundos)

## 5. Dependencias Externas

### Dependencias Compilación (compileOnly)
- **Paper API**: Versión actual 1.20.2 (⚠️ actualizar a 1.21.4)
- **ProtocolLib**: 4.5.0 (para manipular packets de nametags)

### Dependencias Runtime (implementation)
- **Kotlin StdLib JDK8**: 2.0.20 (incluida en JAR)
- **GSON**: 2.8.9 (serialización JSON)

### Build Tool
- **Shadow Gradle Plugin**: 8.3.2 (empaquetado JAR)

## 6. Flujo de Initialización Principal

```
Plugin Load (Bukkit)
    ↓
NodesPlugin.onEnable()
    ↓
Nodes.initialize(plugin)
    ↓
Detect Dynmap Hook
    ↓
Nodes.reloadConfig() → Load config.yml
    ↓
Nodes.war.initialize()
    ↓
Nodes.loadWorld() → Load world.json, towns.json
    ↓
Register Event Listeners (15 listeners)
    ↓
Register Commands (12 comandos)
    ↓
Start Background Managers:
  - SaveManager (guardar cada configurableTime)
  - PeriodicTickManager
  - OverMaxClaimsReminder
  - Nametag Manager
    ↓
Ready to Accept Player Connections
```

## 7. Patrones de Arquitectura Identificados

| Patrón | Ubicación | Propósito |
|--------|-----------|----------|
| **Singleton** | `Nodes`, `Config`, `FlagWar` | Acceso global a instancia única |
| **Repository** | `HashMap<K, V>` en Nodes | Almacenamiento de entidades |
| **Event-Driven** | Listeners + Bukkit Events | Reactividad a eventos del servidor |
| **Manager** | SaveManager, PeriodicTickManager | Gestión de tareas asincrónicas |
| **Plugin** | NodesPlugin extends JavaPlugin | Integración con ecosistema Bukkit |
| **DTO/Serializable** | Objects en `serdes/` | Persistencia JSON |

## 8. Configuración por Defecto

**Archivos de Configuración**:
- `config.yml`: Parámetros del plugin (recursos, intervalos, permisos)
- `plugin.yml`: Descriptor Bukkit (comandos, permisos, dependencias)

**Rutas de Datos**:
- `plugins/nodes/world.json`: Mundo persistente
- `plugins/nodes/towns.json`: Ciudades y naciones
- `plugins/nodes/backup/`: Copias de seguridad

## 9. Versión Recomendada de Minecraft

**Objetivo**: Minecraft 1.21.4 (LTS - Long Term Support)

**Razones**:
- Última versión estable recomendada
- Paper tiene soporte full para 1.21.4
- Mejor rendimiento y características

---

## RESUMEN - ACCIONES RECOMENDADAS

✅ **Completado**: Análisis de arquitectura  
⚠️ **PENDIENTE**: Actualizar Paper API a 1.21.4-R0.1-SNAPSHOT  
⚠️ **PENDIENTE**: Validar compatibilidad con la nueva versión  
⚠️ **PENDIENTE**: Compilar y testear build

