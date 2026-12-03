# Documento de Diseño: Time Skip (Necesse 1.4.0)

- **Nombre del mod:** Time Skip
- **Autor:** MaxAuric
- **Versión objetivo del juego:** Necesse `1.4.0`
- **Estado:** Fase 0 — Refinamiento de diseño (previo a programación)

---

## 1. Concepto

**Time Skip** mejora el sistema nativo de sueño en las camas de **Necesse 1.4.0**, reutilizando 100% los recursos, restricciones y mecánicas base del juego (sin sprites externos).

En el juego base, cuando todos los jugadores están en la cama (o el jugador único en solitario), el tiempo comienza a avanzar automáticamente de forma rápida (`x20`). **Time Skip** transforma esa experiencia para darle control real y útil al jugador:

### Pilares del diseño
- **1 solo jugador requerido (también en multijugador):** Basta con que un único jugador se acueste en una cama para poder avanzar el tiempo, sin obligar a que todos los jugadores conectados estén acostados a la vez.
- **Espera de decisión al acostarse:** Al entrar en la cama, el avance acelerado no arranca solo; el tiempo queda detenido/en espera hasta que el jugador elija qué hacer.
- **3 modos de uso dentro de la cama:**
  1. **Opciones rápidas (enfocadas en utilidad real del juego):**
     - **Hora de trabajo (Inicio del día):** momento en que los aldeanos (settlers) se despiertan a trabajar y desaparecen los enemigos nocturnos de superficie.
     - **Hora de noche (Inicio de la noche):** momento en que comienza la noche, los aldeanos van a dormir y se pueden invocar jefes/eventos nocturnos.
     - *(Investigación de mecánicas de Necesse: no existen otras franjas horarias con mecánicas exclusivas aparte del inicio del día y el inicio de la noche; además, se calcularán dinámicamente desde `WorldEntity` para respetar mundos con duración de día/noche personalizada).*
  2. **Opción manual:** el jugador define una hora exacta a la que quiere despertar; el tiempo avanza acelerado (`x20`) y se frena/despierta automáticamente al llegar a esa hora.
  3. **Modo libre (nativo del juego):** activa el comportamiento por defecto de Necesse (el tiempo avanza acelerado continuamente hasta que el jugador decida levantarse).
- **Restricciones nativas:** Se respetan exactamente las restricciones nativas de las camas de Necesse (por ejemplo, uso válido de cama en interiores y bloqueo nativo `preventSleep()` cuando corresponda).
- **Interrupción manual nativa:** Si el jugador decide cancelar y levantarse antes de tiempo (o recibe daño), se usa la cancelación nativa del juego sin fricción.

### Puntos por confirmar antes de cerrar Fase 0
1. **Al entrar a la cama (antes de elegir opción):** ¿Preferimos que el tiempo del mundo quede **congelado (`0x`)** o que simplemente **siga a velocidad normal (`1x`) sin acelerarse** hasta que el jugador pulse una opción? *(Ver sección 3: impacto en cultivos y otros jugadores en multijugador).*
2. **Idiomas en la `v1.0`:** ¿Preparamos el mod desde el inicio con archivos `.lang` para **Español, Inglés, Ruso y Chino Simplificado**?

---

## 2. Funcionamiento

Flujo completo al usar una cama:

1. **Jugador entra en la cama:**
   - Se aplican las validaciones nativas de la cama en Necesse.
   - Aunque haya otros jugadores conectados en multijugador, **no se exige** que ellos se acuesten.
   - El avance acelerado (`x20`) **no comienza todavía**; aparece un panel compacto nativo con la hora actual del mundo y las 3 opciones.
2. **Jugador elige una de las 3 opciones:**
   - **Rápida — Hora de trabajo:** calcula el próximo inicio del día (`MORNING` / fin de noche) según la configuración de duración de día/noche del mundo y acelera el tiempo hasta llegar ahí.
   - **Rápida — Hora de noche:** calcula el próximo inicio de la noche (`NIGHT`) y acelera el tiempo hasta llegar ahí.
   - **Manual:** el jugador elige una hora objetivo (`00:00` – `23:59`); el reloj acelera siempre hacia adelante (pasando al día siguiente si la hora ya pasó hoy) y se detiene al alcanzarla.
   - **Libre (Por defecto):** activa el sueño acelerado nativo de Necesse sin hora límite hasta que el jugador se levante manualmente.
3. **Finalización o cancelación:**
   - En las opciones **Rápida** y **Manual**, al llegar exactamente a la hora objetivo el servidor detiene el acelerado y el jugador despierta automáticamente (o el tiempo vuelve a velocidad normal).
   - En cualquier momento, si el jugador se levanta usando el control nativo del juego, el salto se cancela de inmediato y el tiempo vuelve a su velocidad normal (`1x`).

---

## 3. Posibles errores y casos borde (Edge Cases)

- **Frenar/detener el tiempo de golpe al entrar en la cama (¡muy importante!):**
  - El reloj del mundo (`worldTime`) en Necesse está ligado al **crecimiento de cultivos**, rutinas de **aldeanos (settlers)**, estaciones de trabajo y ciclo de luz.
  - **Riesgo si se congela a `0x`:** Si se frena `worldTime` a cero mientras el jugador está en el menú de la cama, en **multijugador** los cultivos, hornos o el ciclo día/noche del resto de jugadores quedarían congelados (y un jugador podría abusar quedándose en la cama para congelar el día indefinidamente). Además, congelar y reanudar `worldTime` bruscamente puede causar pequeños saltos visuales de iluminación si no se sincroniza con `PacketChangeWorldTime`.
  - **Alternativa segura a evaluar:** Mantener el reloj a **velocidad normal (`1x`)** mientras el menú está abierto (simplemente bloqueando el acelerado `x20` hasta que el jugador elija), o bien limitar la pausa total (`0x`) solo a partidas de **un jugador**.
- **Sobrepasar la hora objetivo a velocidad `x20`:**
  - Como el sueño nativo acelera el tiempo a `x20`, en un solo tick el reloj puede avanzar varios minutos de juego y "pasarse" de la hora exacta si se compara con igualdad estricta (`==`).
  - *Prevención:* Comparar por **cruce de objetivo** (`currentWorldTime >= targetWorldTime`) y ajustar/frenar exactamente en el tick en que se alcanza o supera el objetivo.
- **Cambio de día (cruzar medianoche `23:59 → 00:00`):**
  - Calcular siempre el objetivo en **tiempo absoluto hacia adelante** (`targetWorldTime > currentWorldTime`), pasando al día siguiente si esa hora ya ocurrió hoy. **Nunca retroceder `worldTime`**, ya que rompería cultivos, buffs y temporizadores de aldeanos.
- **Mundos con duración de día/noche personalizada:**
  - Necesse permite configurar la duración del día y la noche (50% a 500%+) al crear el mundo. Las opciones rápidas (**Hora de trabajo** y **Hora de noche**) deben calcularse usando los métodos nativos de `WorldEntity` (`getDayDuration()`, `getNightDuration()`, `getDayTimeMax()`, `isNight()`) y no horas fijas rígidas.
- **Multijugador (1 jugador activando el salto mientras otros juegan):**
  - Asegurar que el servidor sincronice suavemente el estado de sueño (`keepSleeping()` / `PacketChangeWorldTime`) a todos los clientes y que, si el jugador que inició el salto se levanta o recibe daño, el acelerado se detenga inmediatamente para todo el servidor.
  - Si dos jugadores están en camas distintas y eligen horarios distintos, definir regla clara (ej. prevalece la última elección o la más cercana).
- **Cancelación por daño o desconexión:**
  - Si el jugador recibe daño en la cama o se desconecta del servidor mientras un salto está activo, limpiar el objetivo activo y restaurar la velocidad normal (`1x`) para que el servidor no se quede atrapado en `x20`.

---

## 4. Cosas del juego a reutilizar

Para mantener el mod ligero, compatible con Necesse `1.4.0` y sin sprites externos:

- **Camas y flujo nativo de sueño:**
  - Restricciones nativas de camas (`BedObject`, `BedObjectEntity`, `BedContainer`, `preventSleep()`), animación de acostarse y cancelación nativa al levantarse o recibir daño.
- **Reloj y aceleración nativa (`WorldEntity`):**
  - `WorldEntity.sleepingModifier` (`20f`), `keepSleeping()`, `isSleeping()`, `getWorldTime()`, `getDayTimeReadable()`, `getDayTimeHour()`, `getDayTimeMinute()`, `hourToDayTime(float)`, `getTimeOfDay()` (`MORNING`, `NIGHT`), `isNight()`, `getDayDuration()`, `getNightDuration()` y `PacketChangeWorldTime`.
- **Interfaz nativa (`Form`, `FormTextButton`, `FormSlider`, `FormLabel`):**
  - Panel compacto sobre la pantalla de sueño con el mismo estilo visual de Necesse.
- **Localización nativa (`Localization` / `LocalMessage`):**
  - Archivos `.lang` en `src/main/resources/locale/` (`es.lang`, `en.lang`, `ru.lang`, `zh-cn.lang`).
