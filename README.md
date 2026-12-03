# Time Skip (v1.0)

Mod para **Necesse 1.4.0** que mejora el sistema nativo de sueño en camas permitiendo elegir exactamente a qué hora despertar o cuántos días saltar, con soporte multi-idioma automático en **Español, Inglés, Ruso y Chino Simplificado**.

## Características
- **Solo 1 jugador requerido (también en multijugador):** No exige que todos los jugadores conectados estén acostados para avanzar el tiempo.
- **Velocidad normal (`1x`) al acostarse:** El tiempo sigue corriendo con normalidad mientras decides qué opción usar, sin oscurecer la pantalla ni congelar cultivos o aldeanos.
- **4 modos integrados directamente sobre el botón *Despertarse* (interfaz homogénea nativa):**
  1. **Opciones rápidas (salto casi instantáneo):** *Hora de trabajo* (inicio del día cuando los aldeanos salen a trabajar) y *Hora de noche* (inicio de la noche para jefes/eventos nocturnos), con tooltips mostrando la hora exacta dinámica del mundo.
  2. **Hora manual (`00:00`–`23:00`):** Elige cualquier hora exacta con `[-]` / `[+]` y despierta automáticamente al llegar.
  3. **Saltar días (`1`–`7` días):** Acelera días completos para el crecimiento de cultivos y ciclos del mundo sin afectar tu hambre ni la velocidad física de los aldeanos.
  4. **Modo libre (Nativo `x20`):** Conserva el sueño acelerado continuo de Necesse hasta que decidas levantarte.
- **Restricciones y seguridad nativas:** Respeta las restricciones nativas de camas, se interrumpe automáticamente si un raid/evento activa `preventSleep()`, y en multijugador bloquea saltos simultáneos conflictivos y avisa en el chat en el idioma de cada jugador.
- **Traducción automática en 4 idiomas:** `es.lang` (Español), `en.lang` (Inglés), `ru.lang` (Ruso) y `zh-CN.lang` (Chino Simplificado), adaptándose al ajuste de idioma general de Necesse.

## Documentación
- Diseño del mod: [`IDEA_TIME_SKIP.md`](IDEA_TIME_SKIP.md)
- Checklist de fases: [`PLAN_FASES.md`](PLAN_FASES.md)

## Instalación

### Opción 1: Steam Workshop (Recomendada)
1. Suscríbete a **Time Skip** en la Steam Workshop de Necesse.
2. Abre el juego, entra al menú **Mods** y asegúrate de que esté activado.

### Opción 2: Instalación manual (`.jar`)
1. Descarga `TimeSkip-1.4.0-1.0.jar` desde la sección **Releases** de este repositorio.
2. Copia el archivo `.jar` dentro de la carpeta de mods de Necesse según tu sistema operativo:
   - **Windows:** `%APPDATA%\Necesse\mods\` *(es decir, `C:\Users\<TuUsuario>\AppData\Roaming\Necesse\mods\`)*
   - **macOS:** `~/Library/Application Support/Necesse/mods/`
   - **Linux:** `~/.config/Necesse/mods/`
3. Si la carpeta `mods` no existe, créala manualmente.
4. Abre **Necesse**, entra al menú **Mods**, activa **Time Skip** y guarda los cambios.

> **Multijugador:** Debe estar instalado tanto en el **servidor/host** como en todos los **clientes** que se conecten.

## Compilación (solo para desarrolladores)

> **¿Solo quieres jugar con el mod?** No necesitas hacer nada de esta sección; sigue directamente los pasos de **Instalación** arriba.

Esta sección es únicamente para quienes quieran clonar o hacer un *fork* del repositorio para modificar el código, probar cambios, corregir algún error o actualizar el mod a una versión futura del juego.

### Requisitos
- **Java Development Kit (JDK 17)** instalado (por ejemplo, Eclipse Temurin 17).
- **Necesse `1.4.0`** instalado en Steam.

### Comandos
- **Generar el `.jar` del mod:**
  ```powershell
  .\gradlew.bat buildModJar
  ```
  El archivo compilado se generará en `build/jar/TimeSkip-1.4.0-1.0.jar`.

- **Probar el mod en modo desarrollo:**
  ```powershell
  .\gradlew.bat runDevClient
  ```
