# CornerBell — Cronômetro de Boxe, Muay Thai e MMA com Atenuação de Música

O **CornerBell** (`com.northfield.cornerbell`) é um console de intervalos Android da Darkroom Studio construído com Kotlin, Jetpack Compose, Material 3, Room, DataStore e Glance.

## Principais Recursos
- **Atenuação de Áudio Segura (`AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`)**: Anuncia sinos de bronze, avisos de clapper de 10 segundos, sinos de tempo e chamadas de voz sem silenciar ou travar o Spotify ou a reprodução de música.
- **Anel Radial para Luvas**: Dial de telemetria concêntrico com arco de tempo sincronizado por pulsos, ticker de teleprompter de combos com cadeia de Markov e controles de toque em qualquer lugar.
- **Matriz de Cronograma de Rounds**: Construtor de rounds personalizado para predefinições de Boxe, Muay Thai, MMA, Saco Pesado e Sombra.
- **Treinador IA de Camp (`gemini-2.5-flash`)**: Gera cronômetros estruturados e decks de combos ponderados a partir de notas de sparring (com alternativa determinista offline).
- **Registro de Camp e Exportações**: Histórico local em Room, exportação CSV segura, backup JSON e relatórios PDF de prontidão para treinadores.
- **Superpoderes Nativos Android**: Serviço em Primeiro Plano com Controles de Mídia na Tela de Bloqueio, Quick Settings Tile, Atalhos de Aplicativo e Widget Glance.

## Compilação a Partir do Código-Fonte
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Privacidade e Licença
- Zero anúncios, zero rastreadores de anúncios de terceiros, cronômetro principal 100% offline.
- Licenciado sob Apache-2.0 — Northfield Software LTD (`support@northfieldsoftware.co.uk`).