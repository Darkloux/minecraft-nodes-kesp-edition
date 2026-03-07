Nodes - Referencia de Comandos de Chat
==============================

Este documento describe todos los comandos de chat disponibles en el servidor Nodes.
Los comandos se dividen en categorías: configuración de chat, gestión de pueblos, naciones,
alianzas, guerra, diplomacia y consultas de información.

---

## 📢 Configuración de Chat
Estos comandos cambian tu canal de chat para que solo ciertos grupos vean tus mensajes.
Úsalos para comunicarte de forma privada con tu pueblo, nación, o aliados.

- **/globalchat** (alias: **/gc**)
  - Establece chat a global (por defecto). Todos en el servidor ven tus mensajes.
  - **/gc mute**: Silencia el canal global (no verás mensajes globales).
  - **/gc unmute**: Reactiva el canal global.

- **/townchat** (alias: **/tc**)
  - Solo los miembros de tu pueblo ven tus mensajes de chat.
  - Mantenimiento de privacidad a nivel de pueblo.

- **/nationchat** (alias: **/nc**)
  - Solo los miembros de tu nación ven tus mensajes.
  - Útil para coordinación estratégica entre pueblos aliados.

- **/allychat** (alias: **/ac**)
  - Solo tus aliados (pueblos y naciones aliadas) ven tus mensajes.
  - Comunicación diplomática y coordinación militar.

---

## 🏘️ /town (alias: /t)
Comandos para gestionar tu pueblo. Este es el comando principal de gestión territorial.
Se usa principalmente ingame por jugadores.

**Ejemplos de funcionalidades:**
- Crear/disolver pueblos
- Agregar/remover miembros
- Cambiar propiedades de pueblo (nombre, descripción, roles)
- Gestionar territorios del pueblo
- Ver información de pueblo

{town_commands}

---

## 🌍 /nation (alias: /n)
Comandos para crear y gestionar naciones. Las naciones agrupan múltiples pueblos bajo
una entidad política mayor, permitiendo diplomacia a nivel de nación.

**Ejemplos de funcionalidades:**
- Crear/disolver naciones
- Agregar/remover pueblos (como ciudades-estado)
- Establecer roles y permisos a nivel de nación
- Gestionar capitales y símbolos
- Ver información de nación

{nation_commands}

---

## 🤝 /ally [nombre]
Ofrece o acepta una alianza con otro pueblo o nación. Las alianzas ofrecen
protección mutua contra guerras y crean lazos diplomáticos.

- **/ally [pueblo]**: Ofrece alianza a un pueblo. El pueblo debe aceptarla.
- **/ally [nación]**: Ofrece alianza a una nación entera.

**Efectos de alianza:**
- Los pueblos aliados no pueden declararse guerra mutuamente
- Acceso compartido a algunos canales de chat
- Visibilidad de territorios y información estratégica
- Duración configurable (puede ser permanente o temporal)

---

## 💔 /unally [nombre]
Termina una alianza con otro pueblo o nación. Ambas partes entran en un período
de tregua durante el cual no pueden volver a entrar en guerra inmediatamente.

- **/unally [pueblo]**: Rompe alianza con un pueblo.
- **/unally [nación]**: Rompe alianza con una nación.

**Período de tregua:**
- Duración configurable (típicamente 1-7 días)
- Ambos bandos no pueden declarar guerra durante este tiempo
- Facilita transiciones diplomáticas sin conflicto inmediato

---

## ⚔️ /war [nombre]
Declara guerra a otro pueblo o nación. La guerra habilita conflicto territorial
y restricciones especiales.

- **/war [pueblo]**: Declara guerra a un pueblo.
- **/war [nación]**: Declara guerra a una nación entera.

**Efectos de guerra:**
- Los territorios enemigos pueden ser reclamados (con penalizaciones)
- Los sky beacons (banderas aéreas) aparecen en territorios en conflicto
- Restricciones de construcción en zonas fronterizas
- Duración configurable (puede tener límite máximo)
- Requiere costo de recursos para declarar

**Estrategia:**
- Declara guerra a pueblos específicos o naciones enteras
- Planifica ataques territoriales durante guerra
- Gestiona múltiples guerras simultáneamente

---

## 🕊️ /peace [nombre]
Abre una ventana de negociación de paz con otro pueblo o nación.
Permite transitar de guerra a paz con términos acordados.

- **/peace [pueblo]**: Negotia tratado de paz con un pueblo.
- **/peace [nación]**: Negotia tratado de paz con una nación.

**Proceso de paz:**
- Ambas partes deben negociar términos
- Puede incluir: reparaciones, intercambio de territorios, garantías
- Resulta en tregua o renovación de alianza
- Previene conflicto cíclico infinito

---

## ⏳ /truce
Muestra los tiempos de tregua restantes con otros pueblos.
La tregua es un período donde no se puede declarar nueva guerra.

- **/truce**: Muestra tus tiempos de tregua actuales.
- **/truce [pueblo]**: Muestra los tiempos de tregua de otro pueblo (si es visible).

**Información mostrada:**
- Pueblo/nación con tregua activa
- Días/horas restantes de tregua
- Fecha en que la tregua expira

---

## ℹ️ /nodes (alias: /nd)
Comando informativo para consultear información general sobre el mundo.
Útil para explorar territorios, nodos, pueblos y naciones sin modificar nada.
Puede usarse ingame o en consola del servidor.

**Ejemplos de uso:**
- Listar pueblos/naciones del servidor
- Ver información de territorios específicos
- Localizar nodos de recursos
- Ver jugadores en línea y sus pueblos
- Consultar posiciones estratégicas

{nodes_commands}

---

## 🔧 /nodesadmin (alias: /nda)
Comando de administración para modificar manualmente el estado del mundo.
Destinado SOLO para uso de administradores ingame o en consola.

**Ejemplos de operaciones:**
- Crear/eliminar pueblos manualmente
- Crear/eliminar naciones
- Asignar/remover territorios
- Editar propiedades de pueblos/naciones
- Activar/desactivar estados de guerra manualmente
- Resetearte completamente (reload del mundo si es necesario)
- Debuggear estado interno consistencia de datos

**Advertencia:** ⚠️ Usa con cuidado. Estos comandos pueden corromper datos
si se usan incorrectamente. Siempre realiza backups antes de operaciones masivas.

{nodesadmin_commands}

---

# 📋 Notas Generales

- Los comandos que ves en este documento son auto-generados desde el código fuente del plugin.
- Para regenerar esta documentación, ejecuta: `python scripts/generate_commands_docs.py`
- Algunos comandos pueden variar según la versión de Minecraft y configuración del servidor.
- Consulta `/help [comando]` ingame para ayuda contextual de cualquier comando.
- Los argumentos entre `[corchetes]` son requeridos; entre `{llaves}` son opcionales.
