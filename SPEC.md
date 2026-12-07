# ESPECIFICACIÓN TÉCNICA: SIREJ MÓVIL (KOTLIN MULTIPLATFORM + COMPOSE) - v2

## 1. Objetivo General
Implementar la primera versión funcional de la aplicación móvil **SIREJ Móvil** (Sistema de Registro Judicial) para el Consejo de la Magistratura, utilizando **Kotlin Multiplatform (KMP)** y **Compose Multiplatform (CMP)**.

Toda la lógica de negocio, modelos de datos, repositorios e interfaz gráfica deben residir estrictamente en el módulo común:
`shared/src/commonMain/kotlin/`

---

## 2. Directrices de Modernidad y Cero APIs Deprecadas (Regla Mandatoria)
Antes de generar o modificar cualquier archivo, el modelo / agente de codificación (Claude Code) debe contrastar las APIs utilizadas con la **documentación oficial vigente de JetBrains (Kotlin 2.0+ y Compose Multiplatform 1.6+)**:

1. **Material 3 Oficial (Evitar Material 2 / Legacy):**
   * Toda la interfaz debe consumir componentes de `androidx.compose.material3.*` (`Card`, `OutlinedTextField`, `FilterChip` / `AssistChip`, `CircularProgressIndicator`, `MaterialTheme`, `Text`).
   * **Prohibido** utilizar componentes o temas de Material 2 (`androidx.compose.material.*`) o librerías descontinuadas como las de Accompanist.
2. **Kotlin 2.0+ Idiomático:**
   * Utilizar **`data object`** para estados de `sealed interface` que no contienen parámetros (ej. `data object Loading`, `data object Empty`), en lugar del antiguo `object` plano, garantizando `toString()`, `equals()` y `hashCode()` automáticos y legibles.
   * Modelos inmutables con `data class` y propiedades `val`.
3. **Pureza Multiplataforma en `commonMain`:**
   * **0 dependencias de plataforma:** Prohibido importar paquetes que comiencen con `android.*` o `java.*` dentro de `shared/src/commonMain/kotlin/`. Todo debe compilar en cualquier target nativo.
4. **Cero Advertencias de Deprecación:**
   * No utilizar ninguna función, componente o modificador marcado con `@Deprecated`. Si una API tiene un reemplazo moderno recomendado por JetBrains/Google, se debe utilizar la versión actual.

---

## 3. Estructura de Paquetes en `commonMain`
El código debe organizarse estrictamente bajo el paquete base de la aplicación (por ejemplo `org.ucb.casediary` o el definido en el proyecto) siguiendo Clean Architecture:

```text
shared/src/commonMain/kotlin/<paquete_base>/
├── domain/
│   ├── model/
│   │   └── JudicialCase.kt
│   └── repository/
│       └── CaseRepository.kt
│
├── data/
│   └── repository/
│       └── InMemoryCaseRepository.kt
│
└── presentation/
    ├── state/
    │   └── CaseListUiState.kt
    ├── components/
    │   └── CaseCard.kt
    ├── screens/
    │   └── CaseListScreen.kt
    └── App.kt
```

---

## 4. Especificación Detallada por Capas

### A. Capa de Dominio (`domain/`)

#### 1. Modelo de Datos: `domain/model/JudicialCase.kt`
Declarar una `data class` inmutable con los siguientes atributos:
* `id: String`: Identificador interno único (ej. `"CASE-101"`).
* `caseNumber: String`: Número de expediente formal (ej. `"EXP-2026-SCZ-104"`).
* `court: String`: Juzgado asignado (ej. `"Juzgado Público Civil y Comercial 2º"`).
* `matter: String`: Materia judicial (ej. `"Civil"`, `"Penal"`, `"Familiar"`, `"Laboral"`).
* `status: String`: Estado procesal actual (`"En Trámite"`, `"Resuelto"`, `"En Apelación"`).
* `summary: String`: Breve descripción o carátula de la causa.
* `lastUpdate: String`: Fecha legible de última actuación (ej. `"04/12/2026"`).

#### 2. Contrato de Repositorio: `domain/repository/CaseRepository.kt`
Definir la interfaz que desacopla la fuente de datos:
```kotlin
interface CaseRepository {
    fun getAllCases(): List<JudicialCase>
    fun searchCases(query: String, statusFilter: String? = null): List<JudicialCase>
}
```

---

### B. Capa de Datos (`data/`)

#### 3. Implementación en Memoria: `data/repository/InMemoryCaseRepository.kt`
Implementar `CaseRepository` utilizando una lista predefinida (`mock data`) con al menos 5 causas judiciales realistas en distintos distritos de Bolivia:
* `"EXP-2026-LPZ-012"` (Civil, En Trámite, Juzgado 1º de La Paz)
* `"EXP-2026-SCZ-104"` (Penal, En Apelación, Tribunal de Sentencia 2º de Santa Cruz)
* `"EXP-2026-CBB-088"` (Familiar, Resuelto, Juzgado de Familia 3º de Cochabamba)
* `"EXP-2026-ORU-045"` (Laboral, En Trámite, Juzgado de Trabajo 1º de Oruro)
* `"EXP-2026-CHQ-023"` (Civil, Resuelto, Juzgado Público 4º de Sucre)

La función `searchCases(query, statusFilter)` debe filtrar insensible a mayúsculas/minúsculas por número de expediente, juzgado o materia, y aplicar el filtro de estado si no es nulo ni `"Todos"`.

---

### C. Capa de Presentación (`presentation/`)

#### 4. Estados de UI: `presentation/state/CaseListUiState.kt`
Modelar los estados de pantalla con una `sealed interface` usando `data object` y `data class`:
```kotlin
sealed interface CaseListUiState {
    data object Loading : CaseListUiState
    data class Success(val cases: List<JudicialCase>) : CaseListUiState
    data class Empty(val message: String = "No se encontraron causas judiciales") : CaseListUiState
    data class Error(val errorMessage: String) : CaseListUiState
}
```

#### 5. Componente Visual: `presentation/components/CaseCard.kt`
Composable que renderiza cada expediente dentro de una `Card` moderna de Material 3:
* **Cabecera:** `caseNumber` en negrita con tipografía `MaterialTheme.typography.titleMedium` y un indicador visual o etiqueta con color según el estado:
  * `"En Trámite"`: Tono azul o primario.
  * `"Resuelto"`: Tono verde / éxito.
  * `"En Apelación"`: Tono naranja / ámbar.
* **Cuerpo:** Materia, Juzgado asignado y resumen (`summary`) con tipografía `bodyMedium`.
* **Pie:** Fecha de última actuación con estilo `labelSmall`.
* Espaciado consistente con `padding`, elevación sutil y esquinas redondeadas.

#### 6. Pantalla Principal: `presentation/screens/CaseListScreen.kt`
Composable `CaseListScreen(repository: CaseRepository)`:
* **Barra Superior o Encabezado:** Título `"SIREJ Móvil"` y subtítulo institucional `"Consejo de la Magistratura"`.
* **Buscador interactivo:** `OutlinedTextField` con `singleLine = true`, placeholder descriptivo, icono de lupa y botón para limpiar texto.
* **Filtros Rápidos:** Fila con scroll horizontal (`Row(Modifier.horizontalScroll(...))`) usando `FilterChip` de Material 3 para: `Todos`, `En Trámite`, `Resuelto`, `En Apelación`.
* **Gestión Reactiva de Estado:**
  * Uso de `remember` y `mutableStateOf` para el texto de búsqueda y el filtro seleccionado.
  * Renderizado condicional según el `CaseListUiState`:
    * `Loading`: `CircularProgressIndicator` centrado.
    * `Empty`: Mensaje visual limpio indicando que no hay coincidencias con botón para limpiar filtros.
    * `Success`: `LazyColumn` eficiente con `items(cases, key = { it.id })` que renderiza cada `CaseCard`.

#### 7. Contenedor Raíz: `presentation/App.kt`
Debe quedar limpio y minimalista:
* Inicializar la instancia de `InMemoryCaseRepository`.
* Envolver la aplicación en `MaterialTheme` de Material 3.
* Invocar directamente a `CaseListScreen(repository)`.

---

## 5. Criterios de Aceptación y Verificación Técnica
1. **Compilación Limpia y Cero Errores:**
   * El proyecto debe compilar limpiamente ejecutando:
     * En Windows: `.\gradlew.bat assembleDebug`
     * En macOS/Linux: `./gradlew assembleDebug`
2. **Cero Advertencias de Deprecación:**
   * La compilación no debe arrojar advertencias de uso de APIs obsoletas o deprecadas.
3. **Interactividad:**
   * Al tipear en el buscador o pulsar los chips de filtro, la lista de expedientes en pantalla debe reaccionar de inmediato.
4. **Pureza Multiplataforma:**
   * No debe existir ningún import de `android.*` o `java.*` dentro de `shared/src/commonMain`.
