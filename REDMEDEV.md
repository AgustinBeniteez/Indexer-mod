# Guía de Desarrollo para Indexer Mod

Esta guía está destinada a desarrolladores que deseen compilar, modificar o probar el mod Indexer para Minecraft 1.21.1.

## Entorno de desarrollo

Esta rama usa Java 21, NeoForge 21.1.269 y el wrapper de Gradle incluido en el repositorio. Abre la carpeta del proyecto en tu IDE e importa el proyecto Gradle. Si tienes varias versiones de Java, selecciona el JDK 21 para Gradle.

## Compilación y pruebas

En PowerShell, ejecuta desde la raíz del proyecto los comandos que necesites.

```powershell
git switch NeoForge-1.21.1
.\gradlew.bat build
.\gradlew.bat runGameTestServer
.\gradlew.bat runClient
```

En Linux y macOS sustituye `.\gradlew.bat` por `./gradlew`.

- `build` genera `build/libs/indexer-neoforge-1.21.1-v-2.0.0.jar`. Instala este archivo en la carpeta `mods` del cliente y del servidor NeoForge.
- `runGameTestServer` crea un mundo temporal en `build/gameTestServer`. Comprueba la red, los brazos del conector, la inserción y extracción de objetos, el acceso al DropBox y varias recetas. Las pruebas se encuentran en `src/gameTest` y se excluyen del JAR de distribución.
- `runClient` inicia Minecraft en `run/neoforge-client`. Crea un mundo de prueba, coloca un cofre con un conector lateral y únelo al controlador mediante tuberías. Comprueba los filtros y abre el gestor para solicitar objetos.
- `runServer` utiliza la carpeta independiente `run/neoforge-server`.

## Estructura del Proyecto

```
src/
├── main/
│   ├── java/         # Código fuente Java
│   │   └── com/
│   │       └── agustinbenitez/
│   │           └── indexer/
│   │               ├── IndexerMod.java                    # Clase principal del mod
│   │               ├── ModBlocks.java                  # Registro de bloques
│   │               ├── ModBlockEntities.java           # Registro de entidades de bloque
│   │               ├── ModItems.java                   # Registro de ítems
│   │               ├── block/                          # Definiciones de bloques
│   │               ├── blockentity/                    # Entidades de bloque
│   │               ├── item/                           # Definiciones de ítems
│   │               └── screen/                         # Interfaces de usuario
│   └── resources/   # Recursos del mod (modelos, texturas, traducciones, etc.)
│       ├── META-INF/
│       │   └── neoforge.mods.toml                              # Archivo de configuración del mod
│       └── assets/
│           └── indexer/
│               ├── blockstates/                       # Estados de bloques
│               ├── lang/                              # Archivos de traducción
│               ├── models/                            # Modelos 3D
│               └── textures/                          # Texturas
└── test/            # Pruebas unitarias (si las hay)
```

## Modificación del Mod

### Añadir Nuevos Bloques o Ítems

1. Crea una nueva clase para el bloque/ítem en el paquete correspondiente.
2. Registra el nuevo bloque/ítem en `ModBlocks.java` o `ModItems.java`.
3. Añade los modelos, texturas y traducciones necesarios en la carpeta de recursos.
4. Si es necesario, crea una entidad de bloque y regístrala en `ModBlockEntities.java`.

### Modificar la Lógica de Indexación

La lógica principal de indexación se encuentra en las clases `IndexerControllerBlockEntity.java` e `IndexerConnectorBlockEntity.java`. Modifica estas clases para cambiar el comportamiento de indexación.

## Depuración

Para depurar el mod:

1. Ejecuta el cliente de Minecraft en modo de depuración desde tu IDE.
2. Utiliza puntos de interrupción en el código para seguir la ejecución.
3. Revisa los registros de Minecraft en la consola para identificar errores.

## Empaquetado y Distribución

Para crear un archivo JAR listo para distribución:

```bash
# En Windows
.\gradlew build

# En Linux/macOS
./gradlew build
```

El archivo JAR resultante en `build/libs/` puede distribuirse a los usuarios finales para su instalación en la carpeta `mods` de Minecraft 1.21.1 con NeoForge 21.1.269.

## Solución de Problemas Comunes

### Errores de Compilación

- Verifica que estás utilizando JDK 21.
- Ejecuta `.\gradlew clean` y luego `.\gradlew build` para limpiar archivos temporales.
- Asegúrate de que todas las dependencias estén correctamente configuradas en `build.gradle`.

### Problemas con Gradlew en Windows

- Si recibes el error "El término 'gradlew' no se reconoce como nombre de un cmdlet, función, archivo de script o programa ejecutable", esto puede deberse a dos razones:
  1. Estás usando la sintaxis incorrecta. Asegúrate de usar `.\gradlew` en lugar de `gradlew`.
  2. El archivo `gradlew.bat` no existe en tu proyecto.

### Errores en Tiempo de Ejecución

- Revisa los registros de Minecraft para identificar excepciones.
- Verifica que los modelos y texturas estén correctamente definidos y ubicados.
- Comprueba que los registros de bloques, ítems y entidades de bloque se realicen en el momento adecuado del ciclo de vida del mod.

## Contribuciones

Si deseas contribuir al desarrollo del mod:

1. Crea un fork del repositorio.
2. Realiza tus cambios en una rama separada.
3. Envía un pull request con una descripción detallada de los cambios realizados.

---

¡Feliz desarrollo! Si tienes preguntas o encuentras problemas, no dudes en abrir un issue en el repositorio del proyecto.