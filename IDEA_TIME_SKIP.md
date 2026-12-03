# Documento de Diseño: Time Skip (Necesse 1.4.0)

- **Nombre del mod:** Time Skip
- **Autor:** MaxAuric
- **Versión objetivo del juego:** Necesse `1.4.0`
- **Estado:** Refinamiento de diseño (previo a programación)

---

## 1. Concepto

**Time Skip** es un mod ligero y 100% nativo para **Necesse 1.4.0** que permite al jugador **definir exactamente a qué hora despertar** (o adelantar el reloj del mundo) al acostarse en una cama, en lugar de depender únicamente del comportamiento fijo de sueño del juego base.

### Pilares del diseño
- **Estética 100% nativa:** Reutiliza las camas, la interfaz y el reloj interno de Necesse (sin sprites externos).
- **Control flexible del horario:** Al interactuar con una cama (o mientras estás acostado), el jugador puede elegir a qué momento del día/noche despertar (por ejemplo: **Amanecer**, **Mediodía**, **Atardecer**, **Medianoche**, o una hora específica).
- **Soporte para dormir a cualquier hora:** Permitir usar la cama tanto de día como de noche para saltar hasta el horario deseado (ideal para farmear jefes/eventos nocturnos o saltar noches largas).
- **Multi-idioma desde el inicio (opcional a confirmar):** Aprovechar el sistema nativo `locale/` (`es.lang`, `en.lang`) desde el comienzo para facilitar su publicación internacional en Steam Workshop.

### Preguntas abiertas para refinar antes de programar
1. **¿Cómo prefieres elegir la hora?**
   - **Opción A:** Botones rápidos predefinidos (*Amanecer 06:00*, *Mediodía 12:00*, *Atardecer 18:00*, *Medianoche 00:00*).
   - **Opción B:** Un deslizador (*slider*) o selector numérico de hora exacta (`00:00` a `23:00`).
   - **Opción C:** Ambos (botones rápidos + ajuste fino de hora).
2. **¿Cómo debe pasar el tiempo al confirmar?**
   - **Acelerado rápido** (como el sueño nativo de Necesse pero frenando automáticamente justo a la hora elegida, para que el mundo/cultivos/aldeanos avancen natural y visualmente).
   - **Salto instantáneo** (el reloj salta directamente a la hora elegida).
3. **¿Qué pasa en Multijugador?**
   - ¿Requiere que **todos los jugadores** estén acostados (como en Necesse vanilla), o permite configurar un porcentaje / votación / permiso de host?
4. **¿Restricciones durante el salto?**
   - ¿Bloquear el salto si hay un **jefe vivo** o un **raid/asalto** activo en el asentamiento?
   - ¿Bloquearlo dentro de **Incursiones** o **cuevas**?

---

## 2. Funcionamiento

Flujo base propuesto (sujeto a refinamiento según las respuestas anteriores):

1. **Interacción con la cama:**
   - El jugador se acuesta en cualquier cama nativa de Necesse.
2. **Selección de horario:**
   - Aparece un panel compacto y limpio sobre la pantalla de sueño mostrando la **hora actual del mundo** y las opciones de horario objetivo para despertar.
3. **Avance del reloj:**
   - Al elegir una hora objetivo (siempre hacia adelante en el tiempo, pasando al día siguiente si la hora elegida ya pasó hoy), el servidor acelera/adelanta el reloj del mundo (`WorldEntity`) hasta alcanzar esa hora exacta.
4. **Despertar automático:**
   - Al llegar a la hora elegida, el reloj vuelve a velocidad normal, el jugador despierta automáticamente y el tiempo continúa su curso habitual.

---

## 3. Posibles errores y casos borde (Edge Cases)

Puntos críticos a resolver antes de escribir código:

- **Cambio de día (cruzar medianoche `23:59 → 00:00`):**
  - Si son las `20:00` y el jugador elige despertar a las `06:00` (Amanecer), el mod debe calcular correctamente el salto hacia el **día siguiente** y nunca retroceder el reloj (retroceder `worldTime` puede romper temporizadores de buffs, cultivos, settlers o eventos).
- **Eventos activos (Jefes, Raids / Asaltos, Incursiones):**
  - Adelantar el tiempo mientras hay un raid o jefe activo podría cancelar o desincronizar el evento. Conviene validar si hay un raid/jefe cerca o si el jugador está en una incursión.
- **Multijugador y sincronización del reloj:**
  - El avance del tiempo debe ser **100% autoritativo en el servidor** (`level.isServer()`) y sincronizado a todos los clientes mediante el paquete nativo de tiempo de Necesse (`PacketWorldData` / `WorldEntity`) para evitar desincronización de luz día/noche.
  - Si hay varios jugadores conectados, evitar que un solo jugador salte el tiempo mientras otro está peleando con un jefe (salvo que la configuración del servidor lo permita).
- **Interrupción manual (levantarse antes de tiempo):**
  - Si el jugador se mueve o cierra la cama antes de llegar a la hora objetivo (en modo acelerado), el salto debe cancelarse limpiamente y restaurar la velocidad normal del tiempo.
- **Estado del jugador (hambre / buffs / daño):**
  - Si un enemigo ataca al jugador mientras duerme, debe despertarse y cancelar el salto de tiempo inmediatamente.
  - Verificar cómo afecta el avance acelerado a la barra de hambre, cultivos y ciclos de trabajo de los aldeanos (settlers).
- **Camas en cuevas o dimensiones sin ciclo día/noche visible:**
  - En cuevas el reloj global del mundo sigue avanzando igual; asegurarse de que el tooltip/UI muestre claramente la hora actual y que no haya errores visuales.

---

## 4. Cosas del juego a reutilizar

Para mantener el mod ligero, compatible con Necesse `1.4.0` y sin sprites externos:

- **Sistema nativo de camas y sueño:**
  - `BedObject`, `BedObjectEntity` y el flujo nativo de acostarse/dormir (`SleepUpdate` / `PacketPlayerSleep` / `BedContainer`).
- **Reloj del mundo (`WorldEntity`):**
  - Métodos nativos de tiempo de `WorldEntity` (`getDayTimeReadable()`, `getDayTimeHour()`, `getDayTimeMinute()`, `getDay()`, `getDayTimeMax()`, avance/velocidad de sueño nativo).
- **Interfaz nativa (`Form` / `FormTextButton` / `FormSlider`):**
  - Componentes nativos de UI de Necesse para mostrar el selector de horario integrado limpiamente con el estilo visual del juego.
- **Localización nativa (`Localization` / `LocalMessage`):**
  - Archivos `.lang` en `src/main/resources/locale/` para soportar múltiples idiomas desde el primer día.
