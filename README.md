# Minecraft nodes plugin
![Nodes map screenshot](docs/src/images/nodes_map_example.jpg)

**Nodes** es un plugin de Spigot/Paper que permite pintar mapas dentro del juego de Minecraft.
Es un sistema de diplomacia, territorios y guerra totalmente integrado con una interfaz web visual
usando dynmap. Incluye editor en línea, visualizador de mapas, gestión de puertos (warps) y 
mecánicas avanzadas de conflicto territorial.

**Documentation:** <https://nodes.soy>  
**Editor:** <https://editor.nodes.soy/earth.html>  
**Nodes in action (by Jonathan):** <https://www.youtube.com/watch?v=RVtcc010FpM>



# Repo structure
```
minecraft-nodes/
 ├─ docs/                 - Documentación fuente (mdBook)
 ├─ dynmap/               - Editor/visor web (React + Rust/WASM)
 ├─ nodes/                - Plugin principal Spigot/Paper (Kotlin)
 |   └─ lib/              - Dependencias compartidas
 ├─ ports/                - Plugin de warps/puertos (Kotlin)
 ├─ refinery/             - Herramienta auxiliar de procesamiento (Kotlin)
 └─ scripts/              - Scripts de utilidad (Python)
```



# Build

Este repositorio contiene los siguientes proyectos separados:

1.  **Nodes** - Plugin principal del servidor (lógica de territorios, diplomatía, guerra)
2.  **Dynmap** - Visor/editor web visual (React + Rust/WASM)
3.  **Ports** - Plugin de warps/teletransportación integrado con Nodes
4.  **Refinery** - Herramienta auxiliar de procesamiento (legacy/opcional)
5.  **Documentación** - Guía completa y manual de usuario



## 1. Building main server plugin (Nodes)

El plugin principal implementa toda la lógica de territorios, sistemas de guerra, diplomacia 
y control de recursos en el servidor. Es un plugin Spigot/Paper escrito en Kotlin.

**Versión por defecto:** 1.21  
**Versiones soportadas:** 1.21, 1.18.2 (con parámetro `-P 1.18`)  
**Requirements:** Java JDK 17+

### Building para 1.21 (default)
Go inside `nodes/` y run:
```
./gradlew build
```
El JAR compilado `nodes-*.jar` aparecerá en `build/libs/*.jar`.

### Building para 1.18.2 (versión anterior)
Go inside `nodes/` y run:
```
./gradlew build -P 1.18
```
El JAR compilado `nodes-1.18.2-SNAPSHOT-*.jar` aparecerá en `build/libs/*.jar`.

### Building sin Kotlin embebido
Por defecto, el build incluye la librería de Kotlin en el JAR (shadow build).
Si prefieres usar un plugin Kotlin separado, puedes compilar sin embeber Kotlin:
```
./gradlew build -P no-kotlin
```
En este caso Nodes dependerá de plugins Kotlin externos como <https://github.com/phonon/minecraft-kotlin>


---

## 2. Building dynmap viewer/editor

El visor/editor web es la interfaz visual del plugin. Permite ver territorios en tiempo real
y editarlos gráficamente sobre un mapa dynmap. Está construido con React para la UI
y Rust compilado a WebAssembly para cálculos de geometría y territorios.

**Tech stack:**
- Frontend: React + JavaScript
- Backend: Rust (compilado a WASM)
- Build: Webpack + npm

### Requirements:
- Node.js
- Rust nightly (>=1.62.0)
- wasm-bindgen-cli

### Building:
Ver [dynmap/README.md](dynmap/README.md) para instrucciones completas.

Secuencia rápida:
```
cd dynmap
npm install
npm run wasm          # Compila Rust → WASM
npm run build         # Webpack build production
```

El output aparece en `dynmap/build/` y debe copiarse a `plugins/dynmap/web/` en el servidor.

Para desarrollo:
```
npm run dev           # Webpack dev server en localhost/test/
npm run wasm          # Recompila Rust (hot reload)
```

---

## 3. Building Ports plugin

El plugin Ports proporciona un sistema integrado de warps/teletransportación que funciona
con el sistema de territorios de Nodes. Permite crear puntos de viaje rápido entre territorios.

**Versión:** 1.21  
**Requirements:** Java JDK 21, Plugin `nodes` compilado

### Build steps:
1. Compila primero el plugin `nodes` (ver sección 1)
2. Asegúrate de que existe `nodes/build/libs/nodes.jar`
3. Go inside `ports/` y run:
```
./gradlew build
```
El JAR compilado `nodes-ports-*.jar` aparecerá en `build/libs/*.jar`.

---

## 4. Building Refinery (Herramienta auxiliar)

Refinery es una herramienta de procesamiento auxiliar para el plugin.
Soporta versiones antiguas de Minecraft (1.16.5, 1.18.2).

**Requirements:** Java JDK 16+

```
cd refinery
./gradlew build -P 1.18
```

*(Este módulo es opcional y puede estar en estado legacy)*

---

## 5. Building plugin documentation

La documentación está construida con **mdBook** (basado en Markdown).

### Documentación general del plugin:
Ver [docs/README.md](docs/README.md) para instrucciones completas.

**Requirements:** Rust

### Generando documentación de comandos automáticamente:

El script Python lee los comentarios de documentación en los archivos de comandos
y genera automáticamente la referencia de comandos in-game:

```
python scripts/generate_commands_docs.py
```

Ejecuta esto desde la raíz del repositorio cada vez que edites comandos.
Los comandos están en: `nodes/src/main/kotlin/phonon/nodes/commands/`

**Requirements:** Python 3



---

# Arquitectura del Proyecto

## Flujo de datos:

```
Servidor Minecraft (Paper/Spigot)
        ↓
    Plugin Nodes (Kotlin)
    ├─ Lógica de territorios
    ├─ Sistema de guerra
    ├─ Gestión de recursos
    └─ API interna
        ↓
Editor/Visor Web (dynmap)
    ├─ UI React
    ├─ WASM Rust (cálculos geométricos)
    └─ WebSocket (comunicación real-time)
        ↓
Plugin Ports (Kotlin)
    └─ Sistema de warps integrado
```

## Módulos de construcción:

| Módulo | Lenguaje | Versión MC | Propósito |
|--------|----------|-----------|----------|
| **nodes** | Kotlin | 1.21 (default), 1.18.2 | Plugin principal |
| **dynmap** | React + Rust/WASM | N/A | Visor/editor web |
| **ports** | Kotlin | 1.21 | Sistema de warps |
| **refinery** | Kotlin | 1.16.5, 1.18.2 | Herramienta auxiliar |
| **docs** | mdBook | N/A | Documentación |
| **scripts** | Python | N/A | Automatización |

---

# Desarrollo y Configuración

### Quick Build All (asume que tienes todas las dependencias):
```
# 1. Build Nodes plugin
cd nodes && ./gradlew build && cd ..

# 2. Build dynmap extension
cd dynmap && npm install && npm run build && cd ..

# 3. Build Ports plugin
cd ports && ./gradlew build && cd ..
```

### Development Workflow:

**Para desarrollar el plugin Nodes:**
- Edita archivos en `nodes/src/main/kotlin/phonon/`
- Run `./gradlew build` después de cambios
- Reinicia el servidor para recargar el plugin

**Para desarrollar el visor dynmap:**
- Edita UI en `dynmap/src/editor/` (React)
- Edita lógica en `dynmap/src/territory/` (Rust)
- Run `npm run dev` para dev server
- Run `npm run wasm` para recompilar Rust tras cambios

**Para documentación:**
- Edita archivos `.md` en `docs/src/`
- Genera automáticamente con `python scripts/generate_commands_docs.py`

---

# Issues/Todo
Ver [TODO.md](./TODO.md) para la lista completa de trabajos pendientes y mejoras planeadas.



# License
Licensed under [GNU GPLv3](https://www.gnu.org/licenses/gpl-3.0.en.html).
See [LICENSE.md](./LICENSE.md).



# Acknowledgements
Special thanks to early contributors:
- **Jonathan**: coding + map painting
- **Doneions**: coding + testing + lole