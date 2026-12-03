# Documento de requerimientos — Michi Fight

**Materia:** ISW211 Programación de Dispositivos Móviles
**Equipo 10:**
- Leonardo Fabricio Zamora Medina
- Angel Carrillo Gaby

**Versión del documento:** 1.0 — noviembre de 2026

---

## 1. Problema o necesidad

Muchos estudiantes y trabajadores tienen pausas cortas a lo largo del día (entre clases, en el transporte o mientras esperan) y buscan una forma rápida de despejarse. Sin embargo, gran parte de los juegos móviles gratuitos presentan problemas que arruinan esa pausa: requieren conexión a internet, muestran anuncios constantes, piden crear una cuenta o están diseñados para retener al usuario durante largas sesiones mediante compras dentro de la aplicación.

Existe la necesidad de un juego **ligero, offline y sin anuncios**, que pueda jugarse en partidas de uno a tres minutos, que **conserve el progreso** del jugador entre sesiones y que aproveche las capacidades físicas del teléfono para ofrecer una experiencia más interactiva que solo tocar la pantalla.

## 2. Objetivo general

Desarrollar una aplicación móvil para Android que ofrezca un juego de combate por turnos entre gatos, con estética pixel art en blanco y negro con acentos de colores, que funcione sin conexión a internet, almacene de forma persistente el progreso del jugador en una base de datos local y utilice el acelerómetro, la vibración, la cámara y el audio del dispositivo para enriquecer la experiencia de juego.

## 3. Usuarios a quienes está dirigida

| Perfil | Descripción |
|---|---|
| **Usuario principal** | Jóvenes y adultos (aprox. 12 a 35 años) con un teléfono Android que buscan entretenimiento casual en pausas cortas. |
| **Nivel técnico** | Básico: la interfaz usa botones grandes, textos cortos y un flujo lineal, por lo que no requiere experiencia previa con videojuegos. |
| **Contexto de uso** | Lugares sin conexión estable (transporte, escuela), sesiones breves y uso con una sola mano en orientación vertical. |

## 4. Funcionalidades principales

1. **Creación del gato:** el jugador elige un nombre y una de tres clases (Callejero, Gordo o Siamés), cada una con estadísticas distintas.
2. **Combate por turnos:** peleas contra rivales generados al azar, con acciones de atacar, curar, usar objeto y huir, golpes críticos y una inteligencia artificial sencilla para el rival.
3. **Rivales variados:** ocho rivales con tres niveles de dificultad (normal, difícil y jefe) y habilidades especiales como esquiva, robo de vida, doble golpe y furia.
4. **Progresión:** experiencia, subida de nivel con mejora de estadísticas y monedas como recompensa.
5. **Inventario y tienda:** compra de pociones (curación, fuerza y escudo) y de armas equipables con las monedas ganadas.
6. **Historial y estadísticas:** registro de cada batalla con su resultado, fecha, número de turnos y monedas, además de totales y porcentaje de efectividad.
7. **Ataque especial con acelerómetro:** al sacudir el teléfono durante el turno del jugador se ejecuta el "¡BUFIDO!", un ataque potente que solo puede usarse una vez por pelea.
8. **Retroalimentación háptica y sonora:** vibración al recibir golpes y efectos de sonido 8 bits en las acciones del juego.
9. **Perfil con foto:** el jugador puede tomar una foto con la cámara, que se convierte en pixel art y se usa como avatar de su gato en las batallas.

## 5. Requerimientos funcionales

| ID | Requerimiento | Prioridad |
|---|---|---|
| RF-01 | El sistema debe permitir crear un gato indicando un nombre (máximo 10 caracteres) y una clase. | Alta |
| RF-02 | El sistema debe validar que el nombre del gato no esté vacío antes de guardarlo. | Alta |
| RF-03 | El sistema debe mostrar una vista previa de las estadísticas (vida, ataque, defensa) de la clase seleccionada. | Media |
| RF-04 | El sistema debe guardar el gato del jugador en una base de datos local y recuperarlo al abrir la aplicación. | Alta |
| RF-05 | El sistema debe obligar a crear un gato antes de acceder a la batalla, el inventario o el perfil. | Alta |
| RF-06 | El sistema debe generar un rival aleatorio de acuerdo con el nivel del jugador, con nombre, color, nivel y estadísticas propias. | Alta |
| RF-07 | El sistema debe permitir al jugador atacar, curarse (máximo dos veces por pelea), usar un objeto o intentar huir durante su turno. | Alta |
| RF-08 | El sistema debe calcular el daño como ataque más un valor aleatorio menos la defensa, con un mínimo de 1 y un 15 % de probabilidad de golpe crítico (daño doble). | Alta |
| RF-09 | El sistema debe ejecutar el turno del rival automáticamente, el cual puede atacar o curarse cuando su vida es baja. | Alta |
| RF-10 | El sistema debe aplicar las habilidades especiales de los rivales: esquiva, robo de vida, doble golpe y furia. | Media |
| RF-11 | El sistema debe mostrar barras de vida y un cuadro de diálogo que narre cada acción con efecto de máquina de escribir. | Media |
| RF-12 | Al ganar, el sistema debe otorgar monedas y experiencia proporcionales al nivel y la dificultad del rival, y subir de nivel al gato cuando alcance la experiencia necesaria. | Alta |
| RF-13 | El sistema debe registrar cada batalla (rival, resultado, turnos, monedas y fecha) en el historial. | Alta |
| RF-14 | El sistema debe mostrar el catálogo de objetos con su descripción, precio y cantidad que posee el jugador. | Alta |
| RF-15 | El sistema debe permitir comprar objetos solo si el jugador tiene monedas suficientes; las armas solo pueden comprarse una vez. | Alta |
| RF-16 | El sistema debe permitir equipar una sola arma a la vez, la cual suma ataque en las batallas. | Media |
| RF-17 | El sistema debe permitir usar pociones durante la batalla y descontarlas del inventario. | Alta |
| RF-18 | El sistema debe mostrar el historial de batallas ordenado de la más reciente a la más antigua, con estadísticas de victorias, derrotas, huidas, efectividad y monedas ganadas. | Alta |
| RF-19 | El sistema debe permitir borrar el historial de batallas previa confirmación del usuario. | Media |
| RF-20 | El sistema debe detectar una sacudida del dispositivo mediante el acelerómetro (fuerza mayor a 2.5 G) y ejecutar el ataque especial una vez por pelea durante el turno del jugador. | Alta |
| RF-21 | El sistema debe ofrecer una alternativa accesible al ataque especial (mantener presionado el indicador) cuando el dispositivo no tenga acelerómetro. | Baja |
| RF-22 | El sistema debe hacer vibrar el dispositivo al recibir un golpe, al usar el ataque especial y al perder. | Media |
| RF-23 | El sistema debe permitir tomar una foto con la cámara, convertirla a pixel art (32×32 px), guardarla y usarla como avatar del gato. | Alta |
| RF-24 | El sistema debe permitir eliminar la foto del perfil y crear un gato nuevo, previa confirmación. | Baja |
| RF-25 | El sistema debe reproducir efectos de sonido en las acciones principales (botones, golpes, curación, ataque especial, victoria y derrota). | Media |

## 6. Requerimientos no funcionales

| ID | Tipo | Requerimiento |
|---|---|---|
| RNF-01 | Compatibilidad | La aplicación debe funcionar en Android 7.0 (API 24) o superior. |
| RNF-02 | Disponibilidad | La aplicación debe funcionar completamente sin conexión a internet. |
| RNF-03 | Persistencia | Los datos del jugador deben conservarse al cerrar la aplicación y al actualizarla a una versión nueva (migración de la base de datos sin pérdida de datos). |
| RNF-04 | Usabilidad | Los botones deben tener al menos 48 dp de alto y la interfaz debe usarse con una sola mano en orientación vertical. |
| RNF-05 | Usabilidad | Toda la interfaz debe estar en español y los textos deben definirse en `strings.xml`. |
| RNF-06 | Rendimiento | Los efectos de sonido deben reproducirse sin retraso perceptible (uso de `SoundPool`) y la transición entre turnos no debe superar 2 segundos. |
| RNF-07 | Eficiencia | El acelerómetro solo debe estar activo mientras la pantalla de batalla esté visible, para ahorrar batería. |
| RNF-08 | Privacidad | La foto del gato se guarda únicamente en el almacenamiento interno de la aplicación; no se comparte ni se envía a ningún servidor. |
| RNF-09 | Permisos | La aplicación no debe solicitar permisos peligrosos en tiempo de ejecución: la cámara se usa mediante la aplicación del sistema y la vibración es un permiso normal. |
| RNF-10 | Diseño | La interfaz debe mantener una estética pixel art consistente: fondo negro, texto y bordes blancos, fuente Press Start 2P y acentos de colores del arcoíris. |
| RNF-11 | Mantenibilidad | El código debe organizarse en clases modelo (`Gato`, `Objeto`, `Batalla`, `Rival`), un helper de base de datos y una actividad por pantalla. |

## 7. Restricciones y alcance

- El juego es de un solo jugador y solo admite un gato por partida.
- No incluye modo en línea, cuentas de usuario ni compras con dinero real.
- La orientación está fija en vertical.
