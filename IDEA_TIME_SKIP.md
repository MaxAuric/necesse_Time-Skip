# Documento de Diseño: Time Skip (Necesse 1.4.0)

- **Nombre del mod:** Time Skip
- **Autor:** MaxAuric
- **Versión objetivo del juego:** Necesse `1.4.0`
- **Estado:** Diseño refinado (listo para implementación)

---

## 1. Concepto

**Time Skip** mejora el sistema nativo de sueño en las camas de **Necesse 1.4.0**, reutilizando 100% los recursos, restricciones y mecánicas base del juego (sin sprites externos) y diseñado desde el inicio con soporte multi-idioma global.

En el juego base, cuando todos los jugadores están en la cama (o el jugador único en solitario), el tiempo comienza a avanzar automáticamente a velocidad `x20`. **Time Skip** transforma esa experiencia para darle control real y rápido al jugador:

### Pilares del diseño
- **1 solo jugador requerido (también en multijugador):** Basta con que un único jugador se acueste en una cama para poder avanzar el tiempo, sin obligar a que todos los jugadores conectados estén acostados a la vez.
- **Velocidad normal (`1x`) al acostarse mientras decides:** Al entrar en la cama, el avance acelerado no arranca solo; el reloj sigue corriendo con normalidad (`1x`) hasta que el jugador elija una acción (evitando congelar cultivos, aldeanos u otros jugadores).
- **4 modos de uso dentro de la cama:**
  1. **Opciones rápidas (utilidad real + avance casi instantáneo):**
     - **Hora de trabajo (Inicio del día):** cuando los aldeanos (settlers) se despiertan a trabajar y desaparecen los enemigos nocturnos de superficie.
     - **Hora de noche (Inicio de la noche):** cuando comienza la noche, los aldeanos van a dormir y se habilitan invocaciones/eventos nocturnos.
     - *(Calculadas dinámicamente desde `WorldEntity` para respetar mundos con duración de día/noche personalizada).*
  2. **Opción manual (avance casi instantáneo):** el jugador define una hora exacta a la que quiere despertar; el tiempo realiza un salto ultra-rápido / casi instantáneo hasta alcanzar esa hora exacta y despierta automáticamente.
  3. **Saltar días (avance casi instantáneo):** el jugador elige cuántos días completos adelantar (por ejemplo, `1` a `7` días), ideal para acelerar el crecimiento de cultivos y ciclos del mundo; el salto se detiene automáticamente si ocurre un raid/evento que bloquee el sueño.
  4. **Modo libre (nativo del juego):** activa el comportamiento acelerado por defecto de Necesse (`x20`) de forma continua hasta que el jugador decida levantarse.
- **Restricciones e interrupción 100% nativas:** Se respetan exactamente las restricciones nativas de las camas de Necesse (interiores, `preventSleep()`, etc.) y la cancelación nativa al levantarse o recibir daño.
- **Soporte multi-idioma desde la `v1.0`:** Todos los textos implementados con el sistema nativo `.lang` de Necesse en **Español (`es`)**, **Inglés (`en`)**, **Ruso (`ru`)** y **Chino Simplificado (`zh-cn`)**.

---

## 2. Funcionamiento

Flujo completo al usar una cama:

1. **Jugador entra en la cama:**
   - Se aplican las validaciones nativas de la cama en Necesse.
   - Aunque haya otros jugadores conectados en multijugador, **no se exige** que ellos se acuesten.
   - El reloj del mundo continúa a **velocidad normal (`1x`)** (sin acelerarse automáticamente) mientras se muestra un panel compacto nativo con la hora actual del mundo y las 3 opciones.
2. **Jugador elige una de las 4 opciones:**
   - **Rápida — Hora de trabajo:** calcula el próximo inicio del día (`MORNING` / fin de noche) y realiza un **salto ultra-rápido / casi instantáneo** hasta ese momento exacto.
   - **Rápida — Hora de noche:** calcula el próximo inicio de la noche (`NIGHT`) y realiza un **salto ultra-rápido / casi instantáneo** hasta ese momento exacto.
   - **Manual:** el jugador elige una hora objetivo (`00:00` – `23:59`); el reloj realiza un **salto ultra-rápido / casi instantáneo** siempre hacia adelante (pasando al día siguiente si la hora ya pasó hoy) hasta alcanzar esa hora exacta.
   - **Saltar días:** el jugador elige `N` días (con límite seguro, ej. `1` a `7` días); el reloj avanza `N * getDayTimeMax()` en pasos controlados (respetando la hora actual o despertando al inicio del día) y se detiene de inmediato si durante una noche se dispara un raid (`isSleepPrevented()`).
   - **Libre (Por defecto):** activa el sueño acelerado nativo de Necesse (`x20`) sin hora límite hasta que el jugador se levante manualmente.
3. **Finalización o cancelación:**
   - En las opciones **Rápida**, **Manual** y **Saltar días**, al llegar exactamente al objetivo el servidor sincroniza el reloj (`PacketChangeWorldTime`), detiene el salto y el jugador despierta automáticamente.
   - En cualquier momento, si el jugador que inició el salto se levanta usando el control nativo del juego, recibe daño o aparece un raid/evento que activa `preventSleep()`, el avance se cancela limpiamente y el tiempo vuelve a `1x`.

---

## 3. Posibles errores y casos borde (Edge Cases)

- **Múltiples jugadores acostados a la vez en Multijugador (conflictos de horario):**
  - *Problema:* Si dos o más jugadores están acostados al mismo tiempo y cada uno intenta elegir una hora diferente (o uno elige *Hora de noche* mientras otro elige *Hora de trabajo*), podrían dispararse dos saltos seguidos o desincronizar el reloj.
  - *Prevención:*
    1. **Bloqueo atómico en servidor:** Mientras un salto de tiempo esté activo, el servidor ignora/bloquea nuevas solicitudes de salto y notifica por chat quién está adelantando el tiempo y hasta qué hora.
    2. **Propiedad de la cancelación:** Si Jugador A inició el salto (o el modo libre) y Jugador B se levanta de otra cama, eso **no** cancela el salto de Jugador A; solo se cancela si el propio iniciador se levanta, recibe daño o se desconecta.
    3. **Despertar limpio:** Al completar un salto rápido o manual, el servidor notifica/despierta limpiamente y restaura el estado de sueño para evitar saltos encadenados accidentales.
- **Salto casi instantáneo vs. estabilidad de cultivos, aldeanos e iluminación:**
  - *Problema:* Un salto demasiado brusco sin sincronizar o retrocediendo el reloj puede causar saltos raros en iluminación, buffs o ciclos de cultivos/aldeanos.
  - *Prevención:*
    1. Avanzar **siempre hacia adelante** (`targetWorldTime > currentWorldTime`), nunca restar tiempo.
    2. En lugar de un solo salto ciego, evaluar avanzar en **pasos ultra-rápidos controlados** (duración total ~0.5–1 segundo hasta el objetivo exacto) sincronizados con `PacketChangeWorldTime`, igualando la sensación de inmediatez sin romper el motor de tiempo ni la iluminación.
- **Cambio de día (cruzar medianoche `23:59 → 00:00`):**
  - Si son las `20:00` y se elige `06:00`, calcular el delta positivo hacia el día siguiente para garantizar que `worldTime` siempre crezca de forma monótona.
- **Mundos con duración de día/noche personalizada:**
  - Necesse permite configurar la duración del día y la noche (50% a 500%+) al crear el mundo. Las opciones rápidas (**Hora de trabajo** y **Hora de noche**) deben calcularse dinámicamente usando `WorldEntity` (`getDayDuration()`, `getNightDuration()`, `getDayTimeMax()`, `isNight()`) en vez de horas fijas.
- **Cancelación por daño o desconexión:**
  - Si el jugador iniciador recibe daño o se desconecta del servidor mientras hay un salto o modo libre activo, limpiar el estado inmediatamente y restaurar la velocidad `1x` para no dejar el servidor atrapado en aceleración.
- **Raids (Asaltos) y eventos aleatorios durante saltos de tiempo / varios días (verificado en `Necesse.jar` 1.4.0):**
  - *Cómo funciona nativamente:* En `ServerSettlementData.tickNextRaid()`, el contador `nextRaid` baja por tick real del servidor, y cuando llega a `<= 0` el raid se dispara **justo en la transición de día a noche** (`isNight() && !lastRaidCheckWasNight`). En cuanto aparece el raid, `SettlementRaidLevelEvent` llama a **`worldEntity.preventSleep()`** en cada tick.
  - *Implicación y prevención:* Al saltar varios días en pasos controlados, si al cruzar una noche se dispara un raid, `worldEntity.isSleepPrevented()` se vuelve `true` de inmediato. Nuestro salto comprobará `isSleepPrevented()` en cada paso y **cancelará automáticamente los días restantes, despertando al jugador** para que pueda defender su asentamiento sin que el raid destruya la aldea mientras duerme.
- **Límite seguro de días y consumo de aldeanos/cultivos en "Saltar días":**
  - *Problema:* Si se permitiera saltar una cantidad arbitraria (ej. 100 días), podría haber lag, desbordes o aldeanos quedándose sin comida de golpe.
  - *Prevención:* Limitar el selector de días a un rango razonable (por ejemplo, **`1` a `7` días** por salto) y avanzar en pasos controlados sincronizados para que el crecimiento de cultivos y los ciclos del mundo se procesen limpiamente.
- **Restricciones nativas (`preventSleep()`):**
  - Si un evento nativo de Necesse bloquea el sueño (`worldEntity.isSleepPrevented()`), respetar el bloqueo tanto al iniciar como durante cualquier salto activo.

---

## 4. Cosas del juego a reutilizar

Para mantener el mod ligero, compatible con Necesse `1.4.0` y sin sprites externos:

- **Camas y flujo nativo de sueño:**
  - Restricciones nativas de camas (`BedObject`, `BedObjectEntity`, `BedContainer`, `preventSleep()`), animación de acostarse y cancelación nativa al levantarse o recibir daño.
- **Reloj y aceleración nativa (`WorldEntity`):**
  - `WorldEntity.sleepingModifier` (`20f` para modo libre), `addWorldTime(long)` / `keepSleeping()`, `isSleeping()`, `getWorldTime()`, `getDayTimeReadable()`, `getDayTimeHour()`, `getDayTimeMinute()`, `hourToDayTime(float)`, `getTimeOfDay()` (`MORNING`, `NIGHT`), `isNight()`, `getDayDuration()`, `getNightDuration()` y `PacketChangeWorldTime`.
- **Interfaz nativa (`Form`, `FormTextButton`, `FormSlider`, `FormLabel`):**
  - Panel compacto sobre la pantalla de sueño con el mismo estilo visual de Necesse.
- **Localización nativa (`Localization` / `LocalMessage`):**
  - Archivos `.lang` en `src/main/resources/locale/`: `en.lang`, `es.lang`, `ru.lang`, `zh-cn.lang`.
