# Laboratorio 09: Consumo de API con Retrofit

**Alumno:** Bellido Rony  
**Curso:** Programacion En Moviles  
**Proyecto:** Lab09  
**API utilizada:** [SampleAPIs - PlayStation](https://sampleapis.com/api-list/playstation)  

## 1. Introduccion

Este proyecto desarrolla una aplicacion movil en Android Studio usando Kotlin y Jetpack Compose. La aplicacion consume una API publica de videojuegos de PlayStation mediante Retrofit, guarda la informacion localmente con Room y organiza el codigo usando arquitectura MVVM.

La app no solo muestra datos de la API, sino que tambien permite buscar videojuegos, filtrar por categorias, navegar hacia una pantalla de detalle y conservar informacion local para que la interfaz pueda seguir mostrando datos desde la base de datos interna.

## 2. Objetivos

- Consumir una API REST publica usando Retrofit.
- Convertir respuestas JSON en modelos Kotlin con `@SerializedName`.
- Mostrar informacion en una interfaz moderna con Jetpack Compose.
- Implementar navegacion entre pantalla de listado y pantalla de detalle.
- Aplicar arquitectura MVVM separando capas de datos, logica y UI.
- Guardar datos localmente con Room.
- Usar `StateFlow` para manejar estados reactivos en el ViewModel.
- Agregar funcionalidades de busqueda, filtros y menu simple.

## 3. Tecnologias utilizadas

- Kotlin
- Android Studio
- Jetpack Compose
- Retrofit
- Gson Converter
- Room Database
- KSP
- Coroutines
- StateFlow
- Navigation Compose
- Coil Compose

## 4. API utilizada

La aplicacion consume la API publica de PlayStation disponible en SampleAPIs:

```text
https://api.sampleapis.com/playstation/
```

Endpoints trabajados en el servicio:

```kotlin
@GET("games")
suspend fun getGames(): List<GameModel>

@GET("games/{id}")
suspend fun getGameById(@Path("id") id: Int): GameModel

@GET("games")
suspend fun searchGamesByName(@Query("name") name: String): List<GameModel>

@GET("games")
suspend fun searchGamesByGenre(@Query("genre") genre: String): List<GameModel>
```

El servicio se encuentra en:

```text
app/src/main/java/com/tecsup/lab09/data/network/PlayStationApiService.kt
```

## 5. Arquitectura del proyecto

El proyecto esta estructurado usando MVVM:

```text
com.tecsup.lab09
|-- data
|   |-- local
|   |   |-- GameDao.kt
|   |   `-- GameDatabase.kt
|   |-- model
|   |   `-- GameModel.kt
|   |-- network
|   |   `-- PlayStationApiService.kt
|   `-- repository
|       `-- GameRepository.kt
|-- ui
|   |-- view
|   |   |-- ScreenGames.kt
|   |   `-- ScreenGameDetail.kt
|   `-- viewmodel
|       `-- GameViewModel.kt
`-- MainActivity.kt
```

## 6. Modelo de datos

El modelo principal es `GameModel`. Este modelo cumple doble funcion:

- Mapea el JSON recibido desde la API.
- Funciona como entidad de Room para guardar datos en SQLite.

Se usan anotaciones como:

```kotlin
@Entity(tableName = "games_table")
@SerializedName("name")
```

`@SerializedName` permite relacionar el nombre del campo JSON con una propiedad del modelo Kotlin. Por ejemplo, la API envia `name`, pero en la app se usa como `title`.

## 7. Persistencia local con Room

Room se usa para almacenar la lista de videojuegos en una base de datos local. Esto permite que la aplicacion tenga una fuente local de datos y pueda mostrar informacion guardada.

Componentes principales:

- `GameDatabase`: configura la base de datos.
- `GameDao`: define consultas para insertar y obtener juegos.
- `Converters`: convierte listas como generos, desarrolladores y editores a texto JSON para que Room pueda guardarlas.

Room no puede guardar directamente `List<String>`, por eso se creo un `TypeConverter`.

## 8. Repositorio

`GameRepository` actua como fuente unica de verdad. Esta clase comunica:

- La API remota mediante Retrofit.
- La base de datos local mediante Room.
- El ViewModel, que consume los datos para la interfaz.

El repositorio descarga datos desde internet, los guarda en Room y tambien permite obtener un juego por su `id`.

## 9. ViewModel y estados

`GameViewModel` administra los estados de la aplicacion usando `StateFlow`.

Estados principales:

- Lista completa de juegos.
- Lista filtrada para mostrar en pantalla.
- Juego seleccionado.
- Estado de carga.
- Mensajes de error.
- Texto de busqueda.
- Genero seleccionado.
- Opcion del menu seleccionada.

Esto permite que la UI se actualice automaticamente cuando cambia algun dato.

## 10. Funcionalidades implementadas

La aplicacion incluye:

- Listado de videojuegos desde la API.
- Guardado local en Room.
- Pantalla de detalle por `id`.
- Busqueda por nombre, desarrollador, editor o genero.
- Filtro por categoria/genero.
- Menu simple con opciones:
  - Todos
  - Con imagen
  - Sin imagen
- Boton para actualizar datos desde la API.
- Boton para limpiar filtros.
- Manejo de carga con `CircularProgressIndicator`.
- Manejo de errores cuando no hay conexion o falla la peticion.

## 11. Interfaz de usuario

La interfaz fue desarrollada con Jetpack Compose. Se usaron:

- `LazyColumn` para mostrar el catalogo.
- `LazyRow` para mostrar categorias.
- `Card` para representar cada videojuego.
- `OutlinedTextField` para busqueda.
- `FilterChip` para filtros.
- `AsyncImage` de Coil para cargar imagenes.
- `NavHost` para navegar entre pantallas.

Pantallas:

- `ScreenGames`: pantalla principal con listado, busqueda y filtros.
- `ScreenGameDetail`: pantalla de detalle del videojuego seleccionado.

## 12. Navegacion

La navegacion se implemento con Navigation Compose:

```kotlin
NavHost(
    navController = navController,
    startDestination = "games"
) {
    composable("games") {
        ScreenGames(navController, viewModel)
    }

    composable("gameVer/{id}") { backStackEntry ->
        val id = backStackEntry.arguments?.getInt("id") ?: 0
        ScreenGameDetail(navController, viewModel, id)
    }
}
```

Cuando el usuario selecciona un juego, se envia su `id` a la pantalla de detalle.

## 13. Ejecucion del proyecto

Para compilar el proyecto:

```powershell
.\gradlew.bat :app:assembleDebug
```

Para instalarlo en el emulador:

```powershell
.\gradlew.bat :app:installDebug
```

Durante la verificacion se comprobo que la aplicacion compila correctamente y no presenta cierre inesperado al iniciar.

## 14. Pregunta de observacion

Una de las partes mas desafiantes fue adaptar la aplicacion para que no sea solamente una lista basica de datos, sino una app mas completa y alineada al laboratorio. La API publica de PlayStation entrega informacion util, pero no todos los filtros estan documentados de forma clara para consultas remotas especificas. Por eso se decidio descargar el catalogo, guardarlo localmente con Room y aplicar busqueda y filtros desde el ViewModel.

Tambien fue necesario corregir un cierre inesperado causado por una incompatibilidad de version con `FlowRow` en Compose. El problema se identifico revisando `logcat`, donde aparecio un `NoSuchMethodError`. La solucion fue reemplazar esa parte por componentes compatibles con la version actual del proyecto.

## 15. Uso de IA en el desarrollo

Se uso IA como apoyo para:

- Revisar el enunciado del laboratorio.
- Adaptar el proyecto a la API de PlayStation.
- Mejorar la estructura MVVM.
- Agregar persistencia local con Room.
- Implementar busqueda, filtros y menu simple.
- Corregir errores de compilacion y errores en tiempo de ejecucion.
- Redactar este informe en formato README.

La IA fue utilizada como herramienta de asistencia, pero el proyecto fue adaptado al contexto del laboratorio y a los requisitos solicitados.

## 16. Conclusion

El proyecto cumple con el objetivo del Laboratorio 09: consumir una API REST con Retrofit y mostrar los datos en una aplicacion movil con Jetpack Compose. Ademas, se implemento una estructura mas completa con MVVM, Room, StateFlow, navegacion, busqueda y filtros, logrando una aplicacion mas funcional y presentable.
