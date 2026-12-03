# Plan de Implementación — Time Skip (Necesse 1.4.0)

Checklist vivo de desarrollo por fases. Al completar cada fase se compila, se prueba in-game con `runDevClient` y se hace commit a GitHub.

---

## Fase 1 — Proyecto base Gradle en Necesse `1.4.0` + Base multi-idioma
- [x] Crear estructura Gradle (`gradlew`, `settings.gradle`, `build.gradle`) en `Time-Skip/` apuntando a Necesse `1.4.0`.
- [x] Configurar metadatos del mod (`maxauric.timeskip`, `Time Skip`, autor `MaxAuric`, `clientside = false`) y preparar `src/main/resources/preview.png`.
- [x] Crear clase principal `@ModEntry` (`TimeSkipMod`) con log de arranque.
- [x] Crear estructura base de archivos de localización en `src/main/resources/locale/`:
  - [x] `en.lang` (Inglés — base/fallback)
  - [x] `es.lang` (Español)
  - [x] `ru.lang` (Ruso)
  - [x] `zh-CN.lang` (Chino Simplificado)
- [x] Verificar compilación exitosa con `.\gradlew.bat buildModJar`.
- [x] **Prueba in-game:** Abrir Necesse con Steam abierto y confirmar que **Time Skip** aparece activo en el menú **Mods** sin errores.

---

## Fase 2 — Motor de salto temporal + Control nativo de cama (1 jugador)
- [x] Inspeccionar `BedObject`, `BedObjectEntity`, `BedContainer`, `SleepContainerForm` y `WorldEntity` en `Necesse.jar` (`1.4.0`).
- [x] Modificar el comportamiento nativo de la cama para:
  - [x] Permitir que **1 solo jugador** active el salto (incluso en multijugador).
  - [x] Mantener el tiempo a **velocidad normal (`1x`)** al acostarse mientras el jugador decide qué opción elegir.
  - [x] Respetar todas las restricciones nativas de cama y `worldEntity.isSleepPrevented()`.
- [x] Implementar el gestor de salto temporal en servidor (`TimeSkipManager`):
  - [x] Cálculo dinámico de **Hora de trabajo** (próximo inicio del día) y **Hora de noche** (próximo inicio de la noche) respetando duraciones personalizadas de día/noche.
  - [x] Cálculo seguro hacia adelante para **Hora manual** (`00:00`–`23:59`, cruzando medianoche si hace falta) y **Saltar días** (`1` a `7` días).
  - [x] Avance ultra-rápido por ticks (~1.0 s por salto / ~0.6 s por día) sincronizado con `PacketChangeWorldTime`.
  - [x] **Modo libre** reutilizando la aceleración nativa (`x20`) hasta que el jugador se levante.
  - [x] Cancelación limpia si el jugador se levanta, recibe daño, se desconecta o si un raid/evento activa `isSleepPrevented()`.
- [x] **Prueba in-game:** Probar desde cama que el reloj se mantiene en `1x` al acostarse y validar el motor de saltos y cancelaciones con `/timeskip`.

---

## Fase 3 — Interfaz nativa en la cama (4 modos)
- [x] Integrar el panel compacto nativo dentro de la interfaz de sueño (`SleepContainerForm`) mostrando:
  - [x] Reloj actual del mundo (`Día X - HH:MM`) actualizado en vivo.
  - [x] **Botones rápidos:** *Hora de trabajo* y *Hora de noche*.
  - [x] **Selector manual:** elegir hora exacta (`00:00`–`23:00`) con `[-]` / `[+]` + botón *Saltar a las HH:00*.
  - [x] **Selector de días:** elegir `1` a `7` días con `[-]` / `[+]` + botón *Saltar N día(s)*.
  - [x] **Botón Modo libre (Nativo `x20`)** y respeto total del botón/tecla nativa para levantarse.
- [x] Registrar paquete cliente → servidor (`PacketRequestTimeSkip`) para enviar la elección del jugador y despertar automáticamente al completar el objetivo.
- [x] **Prueba in-game:** Probar los 4 modos desde la interfaz visual de la cama, revisar posición/diseño del panel, crecimiento de cultivos y cancelación al levantarse.

---

## Fase 4 — Multijugador y Validación de los 4 idiomas
- [x] Implementar bloqueo atómico en servidor cuando varios jugadores se acuestan a la vez (evitar saltos simultáneos o conflictos de horario).
- [x] Avisos localizados en chat indicando qué jugador inició el salto y hasta qué hora/día (y aviso si un raid interrumpe el salto).
- [x] Propiedad de cancelación (que otro jugador se levante de otra cama no cancela el salto del iniciador) y despertar sincronizado de jugadores en cama al terminar un salto.
- [x] Revisar y pulir todas las cadenas en `en.lang`, `es.lang`, `ru.lang` y `zh-CN.lang` + uniformidad visual de botones (`ButtonColor.BASE`).
- [x] **Prueba in-game y multijugador:** Probar con 2 jugadores en LAN (`Auth 1` + `Auth 2`) acostándose a la vez, conflictos de horario, cancelación por dueño y cambio de idioma entre ES / EN / RU / ZH-CN.

---

## Fase 5 — Empaquetado `v1.0` y Publicación
- [x] Añadir portada `src/main/resources/preview.png` (`512x512`, `< 1 MB`).
- [x] Actualizar versión a `1.0` en `build.gradle`, retirar `runDevClient2` y pulir `README.md`.
- [x] Compilar `TimeSkip-1.4.0-1.0.jar`, crear tag `v1.0` en GitHub y preparar descripción en BBCode multi-idioma.
- [ ] Subir a **Steam Workshop** vía `.\gradlew.bat runClient` y publicar el Release en GitHub adjuntando el `.jar`.
