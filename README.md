# Huellas — app de la protectora «Patas Amigas»

Proyecto integrador de las Unidades 1 y 2 (Módulo 0489 · Programación multimedia y
dispositivos móviles, CFGS DAM). App Android nativa en Java para que los voluntarios
de la protectora **Patas Amigas** sustituyan la libreta y el grupo de mensajería por
una app sencilla, que funciona sin conexión y es compatible con móviles antiguos.

## Pila técnica

- Java + layouts XML (Android Studio / Gradle)
- Una sola `Activity` con `NavHostFragment` y un fragmento por pantalla (Navigation
  Component + Safe Args)
- Persistencia local con **Room** (sin ningún acceso a la base de datos en el hilo
  principal: `ExecutorService` + `runOnUiThread`)
- `SharedPreferences` para el nombre del voluntario y el modo oscuro
- Material Design (`CardView`, `Chip`, `FloatingActionButton`, `Snackbar`,
  `AlertDialog`, menú contextual, menú de opciones)
- `minSdk 24` (Android 7.0) — compatible con los móviles antiguos de los voluntarios
- Extras: foto del animal con la cámara (permiso en tiempo de ejecución) y
  deep link `huellas://animal/{id}`

## Estructura

```
app/src/main/java/com/patasamigas/huellas/
├── model/      Animal.java, Registro.java (entidades Room)
├── data/       HuellasDao.java, AppDatabase.java, HuellasRepository.java
├── util/       Prefs.java (SharedPreferences)
└── ui/
    ├── inicio/     InicioFragment
    ├── animales/   AnimalesFragment, AnimalAdapter, EstadoUtil
    ├── ficha/      FichaFragment, RegistroAdapter
    ├── edicion/    EdicionFragment
    └── ajustes/    AjustesFragment
```

## Cómo compilar

```bash
./gradlew assembleDebug      # APK de depuración
./gradlew assembleRelease    # APK firmado (requiere keystore.properties, no incluido)
./gradlew connectedAndroidTest
```

La clave de firma (`*.jks`) y `keystore.properties` **no** se suben al repositorio
(ver `.gitignore`); se generan en local siguiendo las instrucciones de la memoria
técnica.

## Memoria técnica

Ver carpeta [`memoria/`](memoria/) para el análisis del caso, la justificación de la
plataforma, el modelo de datos, el grafo de navegación y las capturas en los dos
perfiles de dispositivo.
