# Modelo de base de datos — Michi Fight

**Equipo 10:** Leonardo Fabricio Zamora Medina · Angel Carrillo Gaby
**Materia:** ISW211 Programación de Dispositivos Móviles

Archivos de esta carpeta:

| Archivo | Contenido |
|---|---|
| `modelo.sql` | Script SQL con la creación de las tablas, los datos iniciales, la migración v1 → v2 y las consultas principales. |
| `diagrama_er.png` | Diagrama entidad-relación de las tres tablas. |
| `explicacion.md` | Este documento. |

![Diagrama entidad-relación](diagrama_er.png)

## 1. Tecnología de almacenamiento

La aplicación guarda su información en una base de datos **SQLite** local llamada `michifight.db`. SQLite viene integrado en Android, no requiere servidor ni conexión a internet y conserva los datos aunque la aplicación se cierre o el teléfono se reinicie.

El acceso a la base de datos se concentra en la clase **`MichiDBHelper`**, que hereda de `SQLiteOpenHelper`. Esta clase:

- Crea las tablas la primera vez que se abre la aplicación (`onCreate`).
- Actualiza el esquema cuando cambia la versión (`onUpgrade`).
- Ofrece métodos para que las pantallas guarden y consulten datos sin escribir SQL directamente.

Además de la base de datos, la **foto del gato** se guarda como archivo PNG en el almacenamiento interno privado de la aplicación (`getFilesDir()`). En la tabla `gato` solo se guarda la **ruta** de ese archivo, lo cual evita guardar imágenes pesadas dentro de la base de datos.

## 2. Tablas

| Tabla | Qué guarda | Registros |
|---|---|---|
| **gato** | El personaje del jugador: nombre, clase, nivel, experiencia, estadísticas, monedas y ruta de la foto. | Uno por partida. |
| **objeto** | El catálogo de pociones y armas, junto con la cantidad que posee el jugador y si el arma está equipada. | Cinco (catálogo fijo). |
| **batalla** | El historial: rival, resultado, número de turnos, monedas ganadas y fecha. | Uno por cada pelea. |

**Relaciones:** conceptualmente, el gato *posee* objetos (a través de las columnas `cantidad` y `equipado`) y *participa* en muchas batallas. Como el juego solo maneja un gato por partida, estas relaciones no necesitan una llave foránea: al crear un gato nuevo, el inventario se reinicia y el gato anterior se reemplaza.

## 3. Cómo se almacena la información (INSERT)

| Momento | Operación | Método |
|---|---|---|
| Primera vez que se abre la app | Se crean las 3 tablas y se insertan los 5 objetos del catálogo. | `onCreate()` |
| El jugador crea su gato | Se borra el gato anterior, se inserta el nuevo y se le dan 2 "Leche tibia" de regalo. | `guardarGato()` |
| Termina una batalla | Se inserta un registro con el rival, el resultado (VICTORIA, DERROTA o HUIDA), los turnos, las monedas y la fecha actual. | `guardarBatalla()` |

## 4. Cómo se consulta la información (SELECT)

| Pantalla | Consulta | Método |
|---|---|---|
| Menú principal | Obtiene el gato para mostrar el saludo "Nombre Nv.X" o pedir que se cree uno. | `obtenerGato()` |
| Batalla | Carga las estadísticas del gato, el arma equipada y las pociones disponibles. | `obtenerGato()`, `obtenerArmaEquipada()`, `obtenerPocionesDisponibles()` |
| Inventario | Lista todo el catálogo ordenado (pociones primero, luego armas, por precio). | `obtenerObjetos()` |
| Historial | Lista las batallas de la más reciente a la más antigua y calcula estadísticas con `COUNT` y `SUM`. | `obtenerBatallas()`, `contarResultado()`, `totalMonedasGanadas()` |
| Mi gato | Muestra todos los datos del gato, su arma y su foto. | `obtenerGato()`, `obtenerArmaEquipada()` |

Los resultados de cada consulta se recorren con un `Cursor` y se convierten en objetos de las clases modelo (`Gato`, `Objeto`, `Batalla`). Después se muestran en pantalla mediante adaptadores (`ObjetoAdapter` y `BatallaAdapter`, que heredan de `ArrayAdapter`).

## 5. Cómo se actualiza la información (UPDATE)

| Situación | Qué se actualiza | Método |
|---|---|---|
| Ganar una batalla | Monedas, experiencia y, si sube de nivel, nivel, vida, ataque y defensa. | `actualizarGato()` |
| Comprar un objeto | Se restan monedas del gato y se suma 1 a la cantidad del objeto. | `comprarObjeto()` |
| Usar una poción en batalla | Se resta 1 a la cantidad (solo si es mayor que 0). | `usarObjeto()` |
| Equipar un arma | Se desequipan todas las armas y se marca `equipado = 1` en la elegida. | `equiparArma()` |
| Tomar o quitar la foto | Se guarda o se borra la ruta en la columna `foto`. | `actualizarGato()` |

## 6. Cómo se elimina la información (DELETE)

- **Borrar historial:** desde la pantalla de historial, previa confirmación, se ejecuta `DELETE FROM batalla` (`borrarHistorial()`). El gato y el inventario se conservan.
- **Nuevo michi:** al crear un gato nuevo se elimina el anterior y se reinicia el inventario.

## 7. Migración de versiones

La primera versión de la base de datos (versión 1) no tenía precios. Cuando se agregó la tienda, la versión cambió a **2**. Para que los jugadores que ya tenían la app **no perdieran su progreso**, el método `onUpgrade()` no borra las tablas: agrega la columna con `ALTER TABLE objeto ADD COLUMN precio` y asigna el precio de cada objeto con `UPDATE`.

## 8. Seguridad de las consultas

Las consultas que reciben valores variables usan parámetros (`?`) en lugar de concatenar texto, por ejemplo:

```java
db.rawQuery("SELECT COUNT(*) FROM batalla WHERE resultado = ?", new String[]{resultado});
```

Esto evita errores con caracteres especiales y previene la inyección de SQL.
