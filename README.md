# Gestión de Estado en el laboratorio 6 con Jetpack Compose

Esta aplicación demuestra un enfoque para la gestión de estado en Jetpack Compose utilizando principalmente las funciones `remember` y `rememberSaveable`. Este método es adecuado para estados que son simples, están contenidos dentro de un solo Composable o se elevan (hoisted) a un ancestro común cercano.

## Principios Fundamentales

En Jetpack Compose, la UI es una función del estado. Cuando el estado cambia, los Composables que leen ese estado se recomponen para reflejar los nuevos valores.

-   **`remember`**: Se utiliza para almacenar un objeto en la Composición. Este objeto se conserva a través de las recomposiciones. Sin embargo, **`remember` no sobrevive a los cambios de configuración (como la rotación de pantalla) ni a la muerte del proceso de la actividad.** Es ideal para estados temporales o que pueden ser recalculados fácilmente.

-   **`rememberSaveable`**: Similar a `remember`, pero adicionalmente **guarda y restaura el estado a través de los cambios de configuración y la muerte del proceso de la actividad.** Lo hace guardando el estado en el `Bundle` del `SavedStateHandle`. Es crucial para estados que el usuario espera que persistan, como el texto ingresado en un campo de búsqueda o la página actual de una lista.

## Ejemplos de Uso en la Aplicación

### 1. Estado de la Interfaz de Usuario Local (ej. `HomeScreen.kt`)

En `HomeScreen.kt`, varios estados se manejan localmente usando `remember` y `rememberSaveable`:

Gestión de Estado y `ViewModel`

¿Qué ventajas tuvo no usar `ViewModel` en esta app?**
Simplicidad para estados de UI locales y menos código inicial para pantallas sencillas. `rememberSaveable` manejó bien la persistencia básica.

¿Qué limitaciones hubo al no usar `ViewModel`?**
Dificultad para manejar lógica de negocio compleja, compartir estado avanzado entre pantallas y realizar pruebas unitarias aisladas de la lógica de estado.

¿Qué pasa si la app rota o se suspende en background?**
Gracias a `rememberSaveable`, los datos importantes (como el término de búsqueda y el tema) se restauran. Los datos en `remember` (como la lista de fotos) se recargan al restaurarse el estado que los desencadena. Un `ViewModel` podría retener más datos en memoria directamente.

¿Cuándo sí convendría usar `ViewModel` en proyectos más grandes?**
*   Para separar claramente la lógica de negocio de la UI.
*   Para retener datos complejos en memoria eficientemente durante cambios de configuración.
*   Cuando la lógica de obtención y manejo de datos es compleja.
*   Para compartir estado fácilmente entre múltiples pantallas.
*   Para mejorar la testabilidad de la lógica de negocio.
*   Para manejar operaciones asíncronas de forma más robusta y ligada a un ciclo de vida más largo que el de un Composable.
