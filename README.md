# 🐱 Michi Fight

Juego móvil de peleas de gatos por turnos, con estética pixel art, desarrollado para Android.

**ISW211 Programación de Dispositivos Móviles — Evaluación final**

## Integrantes — Equipo 10

- Leonardo Fabricio Zamora Medina
- Angel Carrillo Gaby

---

## Descripción general

**Michi Fight** es un videojuego de combate por turnos en el que el jugador crea a su propio gato y lo enfrenta a rivales callejeros. Su estilo visual está inspirado en los juegos retro: fondo negro, texto y bordes blancos, fuente pixelada y acentos de colores del arcoíris.

El jugador gana monedas y experiencia en cada victoria, sube de nivel, compra pociones y armas en la tienda y consulta su historial de batallas. Todo el progreso se guarda en una base de datos local. El juego además aprovecha el hardware del teléfono:

- Sacudir el celular lanza un ataque especial.
- El teléfono vibra al recibir golpes.
- Con la cámara se puede tomar una foto del gato real, que se convierte en pixel art y se usa como avatar.

## Problema o necesidad que atiende

Muchas personas tienen pausas cortas en su día y buscan despejarse unos minutos, pero la mayoría de los juegos móviles gratuitos exigen conexión a internet, muestran anuncios constantes o están diseñados para retener al usuario por largo tiempo. **Michi Fight** ofrece partidas de uno a tres minutos, **funciona sin internet, no tiene anuncios ni compras** y conserva el progreso entre sesiones.

El detalle completo está en el [documento de requerimientos](docs/01_requerimientos.md).

## Funcionalidades principales

| Funcionalidad | Descripción |
|---|---|
| 🐈 **Crear gato** | Nombre y clase a elegir (Callejero, Gordo o Siamés), cada una con estadísticas distintas. |
| ⚔️ **Combate por turnos** | Atacar, curar, usar objeto o huir; golpes críticos, animaciones y texto con efecto de máquina de escribir. |
| 👾 **8 rivales** | Tres niveles de dificultad (normal, difícil y jefe) y habilidades: esquiva, robo de vida, doble golpe y furia. |
| 📈 **Progresión** | Experiencia, subida de nivel y monedas como recompensa. |
| 🛒 **Inventario y tienda** | Compra de pociones (curar, fuerza, escudo) y armas equipables. |
| 📜 **Historial** | Registro de cada batalla, con estadísticas de victorias, derrotas, huidas y efectividad. |
| 📳 **Ataque "¡BUFIDO!"** | Se activa al **sacudir el teléfono** (acelerómetro), con vibración como respuesta. |
| 📷 **Foto del gato** | Foto tomada con la **cámara**, convertida en pixel art y usada como avatar en batalla. |
| 🔊 **Sonidos 8 bits** | Efectos para botones, golpes, curación, victoria, derrota y otras acciones. |

## Tecnologías utilizadas

| Categoría | Tecnología |
|---|---|
| Lenguaje | Java |
| IDE | Android Studio |
| Interfaz | Layouts XML con `ConstraintLayout`, estilos y drawables personalizados (`selector`, `layer-list`, `vector`) |
| Base de datos | SQLite mediante `SQLiteOpenHelper` (3 tablas, con migración de versión) |
| Listas | `ListView` con adaptadores personalizados (`ArrayAdapter`) |
| Sensores | Acelerómetro (`SensorManager`, `SensorEventListener`) |
| Háptica | `Vibrator` / `VibratorManager` con `VibrationEffect` |
| Cámara | `ActivityResultContracts.TakePicturePreview` y procesamiento de imagen con `Bitmap` |
| Audio | `SoundPool` |
| Animaciones | `ObjectAnimator` y `Handler` para la lógica de turnos |
| SDK mínimo | Android 7.0 (API 24) |

### Interpretación del acelerómetro

El acelerómetro entrega la aceleración en los ejes x, y y z en m/s². Cada valor se divide entre la gravedad terrestre (9.81 m/s²) para expresarlo en **fuerzas G**, y se calcula la magnitud total:

```
fuerzaG = √(gX² + gY² + gZ²)
```

Con el teléfono en reposo, la magnitud es de aproximadamente **1 G**, que corresponde solo a la gravedad. Si supera **2.5 G**, se considera una sacudida intencional. Para que un solo movimiento no cuente varias veces, se exige al menos 1 segundo entre detecciones. El sensor solo se escucha mientras la pantalla de batalla está visible (`onResume` / `onPause`), para ahorrar batería.

## Instrucciones para clonar, abrir, compilar y ejecutar

### Requisitos

- Android Studio (versión reciente).
- JDK 17, incluido con Android Studio.
- Un teléfono Android 7.0 o superior con la **depuración USB** activada, o un emulador.

### Pasos

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/USUARIO/MichiFight-Equipo10.git
   ```
2. **Abrir** Android Studio → **File → Open** → seleccionar la carpeta `MichiFight-Equipo10`.
3. Esperar a que termine la **sincronización de Gradle**. Si no inicia sola, usar **File → Sync Project with Gradle Files**.
4. **Compilar:** **Build → Rebuild Project**.
5. **Ejecutar en un teléfono real:**
   - En el teléfono: *Ajustes → Acerca del teléfono →* tocar 7 veces *Número de compilación*. Después, en *Opciones de desarrollador*, activar *Depuración USB*.
   - Conectar el teléfono por USB y aceptar el mensaje de autorización.
   - Seleccionarlo en la lista de dispositivos de Android Studio y presionar **Run ▶**.
6. **En un emulador** (opcional): **Device Manager → Create Device**, con API 24 o superior. El acelerómetro se simula desde *Extended Controls → Virtual sensors*. El ataque especial también se activa manteniendo presionado el texto morado.

> Para usar todas las funciones conviene un teléfono real, ya que el emulador no vibra y su cámara es una escena virtual.

## Evidencias visuales

### Prototipos de interfaz

![Prototipos de las pantallas](docs/02_prototipos/mockups_todas.png)

### Diagrama de navegación

![Diagrama de navegación](docs/02_prototipos/diagrama_navegacion.png)

### Capturas de la aplicación en funcionamiento

| Menú | Batalla | Inventario |
|---|---|---|
| ![Menú](capturas/menu.png) | ![Batalla](capturas/batalla.png) | ![Inventario](capturas/inventario.png) |

| Historial | Mi gato (foto con cámara) | App en teléfono real |
|---|---|---|
| ![Historial](capturas/historial.png) | ![Perfil](capturas/perfil.png) | ![Teléfono real](capturas/telefono_real.jpg) |

### Modelo de base de datos

![Diagrama entidad-relación](docs/03_base_de_datos/diagrama_er.png)

La explicación de cómo se almacena, consulta y actualiza la información está en [docs/03_base_de_datos/explicacion.md](docs/03_base_de_datos/explicacion.md), y el script en [modelo.sql](docs/03_base_de_datos/modelo.sql).

## Estructura del repositorio

```
MichiFight-Equipo10/
├── app/src/main/
│   ├── java/com/equipo/michifight/   ← Activities, modelos, adaptadores y utilidades
│   └── res/                          ← layouts, drawables, font, raw (sonidos), values
├── docs/
│   ├── 01_requerimientos.md
│   ├── 02_prototipos/                ← mockups y diagrama de navegación
│   └── 03_base_de_datos/             ← modelo.sql, diagrama_er.png, explicacion.md
├── capturas/                         ← capturas de la app
└── README.md
```

| Clase | Responsabilidad |
|---|---|
| `MainActivity` | Menú principal |
| `CrearGatoActivity` | Creación del gato |
| `BatallaActivity` | Combate, acelerómetro, vibración y sonidos |
| `InventarioActivity` | Tienda e inventario |
| `HistorialActivity` | Historial y estadísticas |
| `PerfilActivity` | Datos del gato y cámara |
| `MichiDBHelper` | Base de datos SQLite |
| `Gato`, `Objeto`, `Batalla`, `Rival` | Clases modelo |
| `ObjetoAdapter`, `BatallaAdapter` | Adaptadores de listas |
| `FotoUtils`, `Sonidos` | Procesamiento de fotos y audio |

## Recursos gráficos y de audio

- **Sprites del gato:** dibujo vectorial en pixel art de elaboración propia (`gato_pixel.xml`).
- **Efectos de sonido:** de elaboración propia, sintetizados por el equipo con ondas cuadradas, triangulares y ruido, al estilo 8 bits.
- **Fuente tipográfica:** Press Start 2P, bajo la licencia SIL Open Font License (ver referencias).

## Referencias

Android Developers. (s. f.-a). *Guarda datos con SQLite*. Google. Recuperado el 30 de noviembre de 2026, de https://developer.android.com/training/data-storage/sqlite

Android Developers. (s. f.-b). *SQLiteOpenHelper*. Google. Recuperado el 30 de noviembre de 2026, de https://developer.android.com/reference/android/database/sqlite/SQLiteOpenHelper

Android Developers. (s. f.-c). *Sensores de movimiento*. Google. Recuperado el 30 de noviembre de 2026, de https://developer.android.com/develop/sensors-and-location/sensors/sensors_motion

Android Developers. (s. f.-d). *SensorManager*. Google. Recuperado el 30 de noviembre de 2026, de https://developer.android.com/reference/android/hardware/SensorManager

Android Developers. (s. f.-e). *Vibrator*. Google. Recuperado el 30 de noviembre de 2026, de https://developer.android.com/reference/android/os/Vibrator

Android Developers. (s. f.-f). *Obtén un resultado de una actividad*. Google. Recuperado el 30 de noviembre de 2026, de https://developer.android.com/training/basics/intents/result

Android Developers. (s. f.-g). *SoundPool*. Google. Recuperado el 30 de noviembre de 2026, de https://developer.android.com/reference/android/media/SoundPool

Android Developers. (s. f.-h). *Depura tu base de datos con el Inspector de bases de datos*. Google. Recuperado el 30 de noviembre de 2026, de https://developer.android.com/studio/inspect/database

CodeMan38. (2011). *Press Start 2P* [Fuente tipográfica]. Google Fonts. https://fonts.google.com/specimen/Press+Start+2P

Fox, T. (2015). *Undertale* [Videojuego]. Toby Fox. (Inspiración para el estilo visual del juego).
