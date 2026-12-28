# Política de Privacidad — LugTone

**Fecha de vigencia:** 28 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido  
**ID de paquete:** `com.northfield.lugtone`

## 1. Procesamiento acústico local (Cero almacenamiento de grabaciones de audio)
LugTone accede al micrófono de tu dispositivo (`android.permission.RECORD_AUDIO`) exclusivamente en tiempo real cuando inicias la escucha en el banco de trabajo radial. Las muestras de audio se procesan estrictamente en la memoria volátil del dispositivo utilizando nuestro motor DSP de FFT con puerta transitoria y Goertzel para calcular las frecuencias fundamental `(0,1)` y de borde de tirante `(1,1)`. **LugTone nunca graba, almacena ni sube audio de micrófono sin procesar.**

## 2. Almacenamiento sin conexión
Todos los perfiles de kits de batería, objetivos de Hz de golpeador y resonante, mediciones de tirantes y registros de deriva de tensión se almacenan localmente en tu dispositivo usando Android Room y DataStore. Puedes exportar o eliminar tus datos locales en cualquier momento.

## 3. Inicio de sesión opcional con Google y sincronización en la nube (Pro)
Iniciar sesión con Google mediante Android Credential Manager y Firebase Authentication (aislado por inquilino bajo `fleet-04-maani`) es **100% opcional** y nunca necesario para afinar tambores sin conexión. Si decides iniciar sesión y habilitar la sincronización en la nube (Cloud Kit Vault Sync), tu ID de usuario, metadatos de visualización y registros guardados se almacenan en tu ruta privada de Cloud Firestore (`/users/{uid}/...`).

## 4. Asesor acústico de IA opcional (Pro)
Cuando invocas el Asesor Acústico IA Pro con una foto seleccionada desde Android Photo Picker y el resumen de Hz de tu casco, esa imagen y el resumen de afinación se envían de forma segura por HTTPS a Firebase AI Logic (`gemini-2.5-flash`) únicamente para generar objetivos de afinación y diagnósticos de zumbidos. Las fotos nunca se acceden en segundo plano.

## 5. Google Play Billing
Las suscripciones in-app y desbloqueos vitalicios (`lugtone_pro_monthly`, `lugtone_pro_yearly`, `lugtone_pro_lifetime`) se procesan exclusivamente a través de Google Play Billing. Northfield Software LTD no recopila ni almacena datos de tarjetas de pago.

## 6. Contacto y solicitudes de eliminación
Para solicitar la eliminación de tu cuenta en la nube o datos sincronizados, envía un correo a `maanindersinghsidhu@gmail.com` con el asunto `LugTone Data Deletion`.
