# Política de Privacidad — CornerBell

**Fecha de vigencia:** 28 de diciembre de 2026  
**Editor:** Northfield Software LTD (Maani Singh)  
**Contacto:** `support@northfieldsoftware.co.uk`  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido

## 1. Arquitectura Offline-First
CornerBell ejecuta su temporizador de asaltos, síntesis de campana de bronce, atenuación AudioFocus, llamadas de combos de Markov y registro de campamento **100% localmente en tu dispositivo**, sin registros de cuenta obligatorios ni rastreadores publicitarios de terceros.

## 2. Sincronización en la Nube y Entrenador IA Opcionales
- **Google Sign-In y Cloud Firestore (Opcional):** Si decides iniciar sesión en Ajustes, tus preajustes de asaltos, mazos de combos y registros se almacenan bajo tu cuenta de usuario aislada (`/users/{uid}/...`) en Firebase Firestore (`fleet-04-maani`, base de datos `corner-bell`) exclusivamente para sincronizar tus datos entre tus propios dispositivos.
- **Firebase AI Logic (Opcional):** Al pulsar "Generar Plan de Entrenador", tu instrucción de entrenamiento se envía a Gemini 2.5 Flash para generar un plan estructurado. Las instrucciones no se venden ni se utilizan para publicidad.

## 3. Permisos Utilizados
- `FOREGROUND_SERVICE` y `FOREGROUND_SERVICE_MEDIA_PLAYBACK`: Mantienen la campana y los anuncios de voz fiables cuando la pantalla está apagada.
- `POST_NOTIFICATIONS`: Muestra controles de asaltos en la pantalla de bloqueo (Pausar, Saltar, Detener).

## 4. Eliminación de Datos
Puedes eliminar cualquier registro local, preajuste o mazo en la aplicación en cualquier momento, o cerrar sesión y solicitar la eliminación completa de tus datos escribiendo a `support@northfieldsoftware.co.uk`.