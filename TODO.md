# Minecraft Nodes - Lista de Trabajos Pendientes

Este documento enumera las mejoras, correcciones y características planificadas para el proyecto.
Los elementos están organizados por área de desarrollo y prioridad aproximada.

---

# 🔴 ALTA PRIORIDAD - Problemas críticos

## Sincronización y Async (CRITICAL)

-   **Sincronización de tareas async** - Las tareas asincrónicas no tienen sincronización adecuada.
    No hay locking apropiado para garantizar que el código async se ejecute correctamente.
    Esto puede causar race conditions y corrupción de datos.
    **Impacto:** Alto - Afecta integridad de datos de territorios y nodos.

-   **Sincronización del guardado de archivos** - El guardado del estado del mundo en filesystem 
    también necesita revisión de sincronización. Los cambios pueden perderse si se sobreescriben 
    mutuamente durante operaciones concurrentes.
    **Impacto:** Alto - Pérdida de datos de territorios.

-   **Usar java.nio en lugar de java.io.File** - El código actual usa `java.io.File` (deprecated).
    Necesita migrar a `java.nio` para mejor rendimiento y manejo de I/O.
    **Impacto:** Medio - Deuda técnica, mejora de rendimiento.

---

## Estado Global y Limitaciones del Diseño

-   **Mundo único global** - El estado de Nodes está en una variable global y solo soporta un mundo.
    Si quisieras tener el mapa de Nodos en Overworld + Nether separadamente, no es posible actualmente.
    **Justificación:** El diseño original asume un único mapa/mundo por servidor.
    Este cambio sería una refactorización mayor.
    **Impacto:** Bajo - No es objetivo cercano del proyecto.

-   **Falta de comando reload** - No existe `/nodes reload` para recargar el mundo sin reiniciar.
    Es muy inconveniente durante desarrollo y configuración.
    **Impacto:** Medio - Afecta dev experience y administración.

---

## API y Extensibilidad

-   **API no documentada** - La mayoría de funcionalidad está adjunta al objeto `Nodes` 
    con la intención de que actúe como API. Sin embargo, no está bien definida y es subject to change.
    **Necesario:** Definir contrato público de API, documentar, versionear.
    **Impacto:** Medio - Limita extensibilidad y estabilidad para plugins dependientes.

-   **Sin API para propiedades custom** - No hay forma para plugins externos de agregar 
    propiedades personalizadas a nodos o territorios.
    **Impacto:** Bajo - Necesario si se prevén extensiones futuras.

---

# 🟡 PRIORIDAD MEDIA - Mejoras de Mecánicas

## Sistema de Ingresos (Propuesta)

-   **Descentralizar ingresos de territorios** - Actualmente todos los ingresos de nodos 
    van a un almacenamiento global. Propuesta: Colocar chests/inventarios de ingresos 
    en los territorios mismos, obligando a los jugadores a construir redes de suministro 
    para recolectar recursos.
    
    **Ventajas:**
    - Más roleplay y gestión territorial
    - Mecánica más interesante
    
    **Desventajas:**
    - Potencialmente tedioso de manejar
    - Requiere rebalanceo de economía
    
    **Implementación:** Configurable on/off
    **Impacto:** Alto gameplay - Cambio mecánico importante.

---

## Sistema de Guerra (War Mechanics)

-   **Reclamar territorios no contiguos** - Actualmente no puedes reclamar territorios 
    que están separados por mar/wasteland a corta distancia. Se debería permitir con 
    algún tipo de penalización de costo.
    **Impacto:** Medio - Expansión territorial más realista.

-   **Penalización de borde en seazones** - La penalización por reclamar en bordes de seazone 
    actualmente aplica a todos los chunks. Debería aplicar solo a chunks de borde 
    que NO lindan con tierra amiga.
    **Impacto:** Bajo - Balanceo de mecánica de guerra.

-   **Reducir lag de sky beacons** - Los bloques de bandera (sky beacon) en el aire 
    crean mucha lag cuando se crean. Investigar usar packet `MultiBlockChange` 
    en lugar de cambios individuales para reducir FPS drop.
    **Impacto:** Medio - Optimización de rendimiento.

---

# 🔵 PRIORIDAD BAJA - UI y Minimap

## Indicadores en Minimap

-   **Indicador de puertos en chunks** - Mostrar símbolos en la minimap para indicar 
    dónde hay puertos (warps). 
    **Dependencia:** Requerirá minimap API pública ya que Ports es un plugin separado.
    **Impacto:** Bajo - Mejora QoL/UI.

-   **Indicador de war flags** - Mostrar chunks con banderas de guerra activas 
    con un símbolo especial o animación (ej. flashing) en la minimap.
    **Impacto:** Bajo - Mejora visual.

---

# 📊 Resumen de Áreas

| Área | Estado | Urgencia | Esfuerzo |
|------|--------|----------|----------|
| Sincronización async | ❌ Incompleto | 🔴 Alta | Alto |
| Guardado filesystem | ❌ Necesita revisión | 🔴 Alta | Medio |
| Migración java.nio | ❌ Pendiente | 🔴 Alta | Medio |
| Comando reload | ❌ No existe | 🟡 Media | Bajo |
| API documentada | ⚠️ Parcial | 🟡 Media | Medio |
| Ingresos descentralizados | 💭 Propuesta | 🟡 Media | Alto |
| War mechanics | 🔧 Mejoras | 🟡 Media | Medio |
| Minimap indicators | 💭 Propuesta | 🔵 Baja | Bajo |

---

# 🎯 Roadmap Sugerido

1. **Fase 1 (Crítico):** Sincronización async + guardado filesystem
2. **Fase 2 (Importante):** Comando reload + migración java.nio
3. **Fase 3 (Core):** API documentada + propuestas mecánicas
4. **Fase 4 (Polish):** Indicadores minimap + optimizaciones