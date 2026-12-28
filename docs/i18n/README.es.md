# LugTone — Afinador de Tambores y Ecualizador de Armónicos

**LugTone** (`com.northfield.lugtone`) es un banco de trabajo de afinación acústica de parches de precisión construido con Kotlin, Jetpack Compose y Material 3.

## Características Principales
- **Banco de trabajo radial de mapas de tirantes:** Radar poligonal interactivo de 4/6/8/10/12 tirantes que grafica Hz en tiempo real por varilla de tensión, anillo objetivo y flechas de torque animadas en estrella.
- **DSP Bessel con puerta transitoria:** FFT interpolada parabólicamente + refinamiento Goertzel para separar la fundamental central de membrana circular `(0,1)` del tono de borde de tirante `(1,1)` dentro de una banda de frecuencia bloqueada por el usuario, evitando saltos de frecuencia cerca de las varillas.
- **Pulso háptico de precisión y accesos directos:** Pulso táctil cuando un tirante se bloquea dentro de `±0.5 Hz` del objetivo, además de accesos directos para Redoblante, Tom y Bombo y widget de pantalla de inicio Jetpack Glance.
- **Matriz de kits e intervalos musicales:** Relaciones de Hz entre golpeador y resonante, deltas de semitonos e intervalos en todo el kit con exportación a CSV y tarjeta PDF con marca.
- **Capacidades Pro Opcionales:** Play Billing v8 (`$3.99/mes`, `$24.99/año`, `$49.99` vitalicio), Firebase AI Logic (`gemini-2.5-flash`) y sincronización opcional con Cloud Firestore Kit Vault.

## Compilación y Verificación
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew bundleRelease
```

## Privacidad y Licencia
- Sin anuncios, sin inicios de sesión obligatorios, cero almacenamiento de audio de micrófono. Consulta [PRIVACY_POLICY.es.md](PRIVACY_POLICY.es.md).
- Licenciado bajo la [Licencia Apache 2.0](LICENSE).
