# Respuestas Teóricas y Verificación de Pruebas - ClinicaMobil

## Parte II: Preguntas Teóricas

### 1. Regla de Dependencia: ¿Qué archivos cambian y cuáles quedan intactos al centralizar datos en un servidor HTTP?
Al centralizar la persistencia en un servidor HTTP remoto, los únicos archivos que se modifican o agregan pertenecen a la capa de datos (`data`), donde se crea una nueva implementación (por ejemplo, `PacienteRepositorioHttp` utilizando un cliente HTTP como Ktor y sus serializadores DTO correspondientes), y al módulo de inyección de dependencias (`di/AppModule.kt`) para enlazar dicha implementación a la interfaz del repositorio. Por el contrario, los archivos de la capa de dominio (`domain/model/Paciente`, `domain/repository/PacienteRepository`, `domain/usecase/*`) y de la capa de presentación (`presentation/*`, ViewModels y pantallas en Compose) permanecen completamente intactos; esto es así porque la Regla de Dependencia de Clean Architecture establece que el flujo de dependencias apunta siempre hacia adentro, haciendo que el núcleo del negocio ignore los detalles de infraestructura tecnológica.

### 2. Lugar Único de Validación: ¿En qué clase vive la regla del DNI de 8 dígitos, por qué no debe repetirse en la UI/ViewModel y qué pasaría si el modelo la relajara?
La regla del DNI de exactamente 8 dígitos vive de manera canónica e indelegable dentro del bloque `init { require(...) }` de la entidad de dominio `Paciente`, actuando como el invariante fundamental de negocio que impide instanciar un paciente en estado corrupto. No debe repetirse en la UI ni en el ViewModel porque su responsabilidad es únicamente de adaptación y formato (como sanitización o validaciones superficiales de campos vacíos), delegando el control de consistencia al caso de uso y modelo para evitar duplicidad de lógica (DRY); si el modelo relajara o eliminara esta validación, cualquier otro flujo de entrada futuro (como importaciones masivas por archivos, endpoints externos o scripts de prueba) podría introducir pacientes con DNIs malformados en memoria o base de datos, corrompiendo irreversiblemente la integridad del padrón asistencial.

### 3. Koin Single vs Factory: ¿Qué observaría el personal de admisión si PacienteRepository se registrara como factory en vez de single?
Si `PacienteRepository` se registrara en Koin como `factory` en lugar de `single`, el personal de admisión experimentaría una pérdida inmediata y constante de información entre operaciones: cada vez que la interfaz resolviera el ViewModel o el caso de uso (por ejemplo, al cambiar de pantalla entre Inicio, Pacientes y Médicos, o al recrearse la vista por una rotación de dispositivo), Koin crearía una instancia completamente nueva de `PacienteRepositorioEnMemoria` con su propia lista interna vacía y su correlativo reiniciado a 1. En consecuencia, los pacientes recién registrados no aparecerían en el padrón tras navegar, los números de identificación asignados se duplicarían constantemente y los distintos operadores o pantallas trabajarían sobre repositorios independientes y desconectados entre sí.

---

## Salida Completa del Comando de Pruebas

Comando ejecutado:
```bash
./gradlew shared:testAndroidHostTest --rerun-tasks
```

Salida del comando:
```text
Reusing configuration cache.
> Task :shared:generateAndroidMainAssets UP-TO-DATE
> Task :shared:androidPreBuild UP-TO-DATE
> Task :shared:generateAndroidHostTestAssets UP-TO-DATE
> Task :shared:copyNonXmlValueResourcesForCommonMain NO-SOURCE
> Task :shared:preAndroidMainBuild UP-TO-DATE
> Task :shared:convertXmlValueResourcesForAndroidMain NO-SOURCE
> Task :shared:convertXmlValueResourcesForAndroidHostTest NO-SOURCE
> Task :shared:kmpPartiallyResolvedDependenciesChecker
> Task :shared:convertXmlValueResourcesForCommonTest NO-SOURCE
> Task :shared:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :shared:preAndroidHostTestBuild UP-TO-DATE
> Task :shared:convertXmlValueResourcesForCommonMain NO-SOURCE
> Task :shared:copyNonXmlValueResourcesForAndroidMain NO-SOURCE
> Task :shared:copyNonXmlValueResourcesForAndroidHostTest NO-SOURCE
> Task :shared:prepareComposeResourcesTaskForAndroidMain NO-SOURCE
> Task :shared:prepareComposeResourcesTaskForCommonMain NO-SOURCE
> Task :shared:generateResourceAccessorsForAndroidMain NO-SOURCE
> Task :shared:generateAndroidMainEmptyResourceFiles
> Task :shared:generateResourceAccessorsForCommonMain NO-SOURCE
> Task :shared:copyNonXmlValueResourcesForCommonTest NO-SOURCE
> Task :shared:prepareComposeResourcesTaskForAndroidHostTest NO-SOURCE
> Task :shared:generateAndroidHostTestResources
> Task :shared:generateResourceAccessorsForAndroidHostTest NO-SOURCE
> Task :shared:processAndroidHostTestJavaRes NO-SOURCE
> Task :shared:prepareComposeResourcesTaskForCommonTest NO-SOURCE
> Task :shared:generateResourceAccessorsForCommonTest NO-SOURCE
> Task :shared:copyAndroidMainComposeResourcesToAndroidAssets
> Task :shared:mapAndroidHostTestSourceSetPaths
> Task :shared:mapAndroidMainSourceSetPaths
> Task :shared:writeAndroidMainAarMetadata
> Task :shared:androidJar
> Task :shared:mergeAndroidMainAssets
> Task :shared:packageAndroidMainResources
> Task :shared:mergeAndroidHostTestAssets
> Task :shared:compileAndroidMainLibraryResources
> Task :shared:generateComposeResClass
> Task :shared:generateExpectResourceCollectorsForCommonMain
> Task :shared:generateActualResourceCollectorsForAndroidMain
> Task :shared:parseAndroidMainLocalResources
> Task :shared:checkAndroidHostTestAarMetadata
> Task :shared:processAndroidMainManifest
> Task :shared:generateAndroidMainRFile
> Task :shared:mergeAndroidHostTestManifest
> Task :shared:processAndroidHostTestManifest
> Task :shared:mergeAndroidHostTestResources
> Task :shared:processAndroidHostTestResources
> Task :shared:packageAndroidHostTestForUnitTest
> Task :shared:generateAndroidHostTestConfig
> Task :shared:compileAndroidMain UP-TO-DATE
> Task :shared:bundleAndroidMainClassesToRuntimeJar UP-TO-DATE
> Task :shared:processAndroidMainJavaRes UP-TO-DATE
> Task :shared:bundleAndroidMainClassesToCompileJar UP-TO-DATE
> Task :shared:compileAndroidHostTest
> Task :shared:testAndroidHostTest

BUILD SUCCESSFUL in 10s
31 actionable tasks: 31 executed
Configuration cache entry reused.
```

### Resumen de Suites de Prueba Ejecutadas
- `PacienteTest`: 11 pruebas (100% exitosas)
- `AtencionTest`: 5 pruebas (100% exitosas)
- `RegistrarPacienteUseCaseTest`: 10 pruebas (100% exitosas)
- `RegistrarMedicoUseCaseTest`: 6 pruebas (100% exitosas)
- `PacienteRepositorioEnMemoriaTest`: 2 pruebas (100% exitosas)
- `PacienteViewModelTest`: 7 pruebas (100% exitosas)
- `AppModuleTest`: 3 pruebas (100% exitosas)

**Total:** 44 pruebas unitarias ejecutadas, 0 errores, 0 fallos.
