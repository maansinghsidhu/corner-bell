# CornerBell — Temporizador de Boxeo, Muay Thai y MMA con Atenuación de Música

**CornerBell** (`com.northfield.cornerbell`) es una consola de intervalos Android de Darkroom Studio desarrollada con Kotlin, Jetpack Compose, Material 3, Room, DataStore y Glance.

## Capacidades Principales
- **Atenuación de Audio Segura (`AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`)**: Anuncia campanadas de bronce, advertencias de clapper de 10 segundos, campanas de tempo y anuncios de voz sin silenciar ni congelar Spotify o la reproducción de música.
- **Anillo Radial para Guantes**: Dial de telemetría concéntrico con arco de tempo sincronizado por pulsos, teletipo de combos con cadenas de Markov y controles táctiles para guantes.
- **Matriz de Línea de Tiempo de Asaltos**: Creador de asaltos personalizado para preajustes de Boxeo, Muay Thai, MMA, Bolsa Pesada y Sombra.
- **Entrenador IA de Campamento (`gemini-2.5-flash`)**: Genera cronómetros estructurados y mazos de combos ponderados a partir de notas de sparring (con alternativa determinista offline).
- **Registro de Campamento y Exportaciones**: Historial local en Room, exportación CSV segura, respaldo JSON y reportes PDF de preparación listos para entrenadores.
- **Superpoderes Nativos Android**: Servicio en Primer Plano con controles multimedia en Pantalla de Bloqueo, Quick Settings Tile, App Shortcuts y Widget Glance.

## Compilación desde el Código Fuente
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Privacidad y Licencia
- Cero anuncios, cero rastreadores de publicidad, temporizador central 100% offline.
- Licenciado bajo Apache-2.0 — Northfield Software LTD (`support@northfieldsoftware.co.uk`).