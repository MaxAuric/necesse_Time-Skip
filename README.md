# Time Skip (En desarrollo)

Mod para **Necesse 1.4.0** que permite definir el horario al que despertar o dormir usando las camas y el reloj nativos del juego.

## Características planeadas
- Selector de horario integrado al usar una cama (botones rápidos y/o ajuste de hora).
- Posibilidad de dormir/adelantar el tiempo tanto de día como de noche.
- 100% basado en recursos nativos de Necesse (sin sprites externos).
- Compatible con un jugador y multijugador.

## Documentación
- Documento de diseño y refinamiento: [`IDEA_TIME_SKIP.md`](IDEA_TIME_SKIP.md)

## Instalación

### Opción 1: Steam Workshop (Próximamente)
1. Suscríbete a **Time Skip** en la Steam Workshop de Necesse.
2. Abre el juego, entra al menú **Mods** y asegúrate de que esté activado.

### Opción 2: Instalación manual (`.jar`)
1. Descarga el archivo `.jar` desde la sección **Releases** de este repositorio cuando esté publicado.
2. Copia el archivo `.jar` dentro de la carpeta de mods de Necesse según tu sistema operativo:
   - **Windows:** `%APPDATA%\Necesse\mods\` *(es decir, `C:\Users\<TuUsuario>\AppData\Roaming\Necesse\mods\`)*
   - **macOS:** `~/Library/Application Support/Necesse/mods/`
   - **Linux:** `~/.config/Necesse/mods/`
3. Abre **Necesse**, entra al menú **Mods**, activa **Time Skip** y guarda los cambios.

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
- **Probar el mod en modo desarrollo:**
  ```powershell
  .\gradlew.bat runDevClient
  ```
