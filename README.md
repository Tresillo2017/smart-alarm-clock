# 🔔 Smart Alarm Clock — Sistema de Alarma Inteligente

Sistema de alarmas inteligente implementado en Java puro (sin interfaz gráfica), diseñado para demostrar principios de orientación a objetos, lógica de negocio desacoplada y buenas prácticas de ingeniería de software.

## Descripción del proyecto

SmartAlarm es una aplicación de lógica de negocio que simula el comportamiento de un despertador inteligente moderno (similar al de un smartphone). Permite gestionar múltiples alarmas con repetición semanal, sonidos personalizados, snooze configurable, y tres funcionalidades avanzadas: detección de conflictos entre alarmas, retos matemáticos para apagar la alarma, y un perfil de sueño con estadísticas.

Toda la interacción se realiza a través de un programa `Demo.java` que simula escenarios mediante inyección de `LocalDateTime`, sin necesidad de esperar tiempo real.

## Objetivos

- Modelar un sistema real de alarmas usando diseño orientado a objetos
- Aplicar principios SOLID: cada clase tiene una responsabilidad única
- Demostrar encapsulación, composición y separación de responsabilidades
- Implementar lógica de negocio desacoplada de cualquier interfaz
- Practicar TDD (Test-Driven Development) con JUnit 5
- Gestionar el proyecto con Git y ramas de funcionalidad

## Tecnologías utilizadas

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 17+ | Lenguaje principal |
| Maven | 3.9 | Gestión de dependencias y build |
| JUnit Jupiter | 5.10.2 | Tests unitarios |
| Git | - | Control de versiones |

## Instalación y ejecución

### Requisitos previos
- Java 17 o superior
- Maven 3.6 o superior

### Compilar y ejecutar

```bash
# Clonar el repositorio
git clone <url-del-repositorio>
cd smart-alarm

# Compilar
mvn compile

# Ejecutar tests
mvn test

# Empaquetar y ejecutar demo
mvn package
java -jar target/smart-alarm-1.0-SNAPSHOT.jar
```

### Salida esperada del demo

```
=== SMART ALARM DEMO ===

--- Alarmas registradas ---
[c70a72e4] Trabajo 07:30 RepeatSchedule[MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY] BEEP@80%
[304a7ee3] Gimnasio 06:00 RepeatSchedule[MONDAY, WEDNESDAY, FRIDAY] MUSIC@70%
[12386012] Fin de semana 09:00 RepeatSchedule[SATURDAY, SUNDAY] NATURE@60%
[9daca355] Reto matematico 08:00 RepeatSchedule[...] BEEP@50% [CHALLENGE]

--- Deteccion de conflictos ---
CONFLICTO detectado: Alarm conflicts with existing alarms: [...]

--- Proximas alarmas activas ---
  Gimnasio a las 06:00
  Trabajo a las 07:30
  Reto matematico a las 08:00

--- Simulacion: alarma de trabajo (lunes 7:30) ---
ALARM FIRING: Trabajo at 2026-05-25T07:30
Posponer 5 minutos...
Proxima activacion: 2026-05-25T07:35
Alarma detenida.

--- Simulacion: alarma con reto matematico (8:00) ---
ALARM FIRING: Reto matematico at 2026-05-25T08:00
Reto: 35 - 8 = ?
[... intentos incorrectos ...]
Reto fallido: true
Alarma con reto detenida.

--- Estadisticas de sueno ---
SleepStatistics{avgHours=8.1, totalSnoozes=0, punctuality=100%}
```

## Estructura del proyecto

```
smart-alarm/
├── src/
│   ├── main/java/com/smartalarm/
│   │   ├── alarm/
│   │   │   ├── Alarm.java              # Entidad principal de alarma
│   │   │   ├── AlarmManager.java       # CRUD y consultas de alarmas
│   │   │   └── ConflictDetector.java   # Detección de conflictos [AVANZADA]
│   │   ├── exception/
│   │   │   ├── InvalidAlarmException.java
│   │   │   ├── AlarmNotFoundException.java
│   │   │   ├── ConflictException.java
│   │   │   └── ChallengeNotSolvedException.java
│   │   ├── schedule/
│   │   │   └── RepeatSchedule.java     # Programación semanal
│   │   ├── sound/
│   │   │   ├── SoundType.java          # Enum: BEEP, NATURE, MUSIC, CUSTOM
│   │   │   └── SoundProfile.java       # Tipo de sonido + volumen
│   │   ├── snooze/
│   │   │   └── SnoozeManager.java      # Gestión de snooze por alarma
│   │   ├── sleep/
│   │   │   ├── SleepSession.java       # Una sesión de sueño
│   │   │   ├── SleepTracker.java       # Registro de sesiones [AVANZADA]
│   │   │   └── SleepStatistics.java    # DTO inmutable de estadísticas
│   │   ├── challenge/
│   │   │   ├── Difficulty.java         # Enum: EASY, MEDIUM, HARD
│   │   │   ├── MathChallenge.java      # Reto aritmético [AVANZADA]
│   │   │   └── ChallengeGenerator.java # Fábrica de retos
│   │   ├── scheduler/
│   │   │   └── Scheduler.java          # Motor de tiempo inyectado
│   │   └── main/
│   │       └── Demo.java               # Programa de demostración
│   └── test/java/com/smartalarm/
│       └── (mirrors structure above)
├── docs/
│   └── superpowers/
│       ├── specs/2026-05-20-smart-alarm-design.md
│       └── plans/2026-05-20-smart-alarm-implementation.md
├── pom.xml
├── .gitignore
└── README.md
```

## Diseño orientado a objetos

### Principios aplicados

**Single Responsibility Principle (SRP):** Cada clase tiene exactamente una razón para cambiar. `Alarm` solo gestiona su estado. `AlarmManager` solo gestiona la colección. `ConflictDetector` solo detecta conflictos. `Scheduler` solo coordina el ciclo de disparo.

**Open/Closed Principle (OCP):** `RepeatSchedule` acepta cualquier combinación de días sin modificar el código existente. Añadir una nueva dificultad en `Difficulty` no requiere cambios en `MathChallenge`.

**Encapsulación real:** `MathChallenge` no expone la respuesta correcta — solo `verify(int answer)`. `SleepStatistics` es inmutable (solo getters, construido por `SleepTracker`). `RepeatSchedule` expone `getDays()` como `Set` no modificable.

**Composición sobre herencia:** `Alarm` compone `RepeatSchedule` y `SoundProfile` en lugar de extenderlos.

**Inyección de dependencias:** `Scheduler` recibe `AlarmManager`, `SnoozeManager`, `SleepTracker` y `ChallengeGenerator` por constructor — no los crea internamente. Esto permite tests sin mocks.

### Clases y responsabilidades

| Clase | Responsabilidad |
|---|---|
| `Alarm` | Estado de una alarma: id (UUID), hora, nombre, activa, sonido, repetición, challengeRequired |
| `AlarmManager` | CRUD de alarmas, detección de conflictos delegada, consulta de próximas activas |
| `ConflictDetector` | Detectar alarmas activas dentro de un umbral de tiempo con días comunes |
| `RepeatSchedule` | Wrapper de `EnumSet<DayOfWeek>` con presets y lógica `firesOn(day)` |
| `SoundProfile` | Tipo de sonido + volumen validado (0–100) |
| `SoundType` | Enum: `BEEP`, `NATURE`, `MUSIC`, `CUSTOM` |
| `SnoozeManager` | Contador de snoozes por alarma, cálculo de hora siguiente, límite máximo |
| `SleepSession` | Datos de una sesión: hora dormir, hora despertar, snoozes, puntual (≤1 snooze) |
| `SleepTracker` | Lista de sesiones, cálculo de estadísticas agregadas |
| `SleepStatistics` | DTO inmutable: avgHours, totalSnoozes, punctualityRate |
| `MathChallenge` | Operación aritmética, verificación de respuesta, contador de intentos (max 3) |
| `ChallengeGenerator` | Fábrica de `MathChallenge` según `Difficulty` con operandos aleatorios |
| `Difficulty` | Enum: `EASY` (max 10), `MEDIUM` (max 50), `HARD` (max 100) |
| `Scheduler` | Recibe `LocalDateTime` vía `tick()`, dispara alarmas, coordina snooze/stop/challenge |

## Diagramas UML

### Diagrama de clases

```mermaid
classDiagram
    class Alarm {
        -String id
        -String name
        -int hour
        -int minute
        -boolean active
        -boolean challengeRequired
        -RepeatSchedule repeatSchedule
        -SoundProfile soundProfile
        +shouldFireAt(DayOfWeek, int, int) boolean
        +setActive(boolean)
        +setChallengeRequired(boolean)
    }

    class AlarmManager {
        -List~Alarm~ alarms
        -ConflictDetector conflictDetector
        +addAlarm(Alarm)
        +removeAlarm(String)
        +setAlarmActive(String, boolean)
        +getAlarmsFiringAt(LocalDateTime) List~Alarm~
        +getNextActiveAlarms(int) List~Alarm~
        +getAllAlarms() List~Alarm~
    }

    class ConflictDetector {
        -int thresholdMinutes
        +findConflicts(Alarm, List~Alarm~) List~Alarm~
    }

    class RepeatSchedule {
        -EnumSet~DayOfWeek~ days
        +of(DayOfWeek...) RepeatSchedule$
        +daily() RepeatSchedule$
        +weekdays() RepeatSchedule$
        +weekends() RepeatSchedule$
        +firesOn(DayOfWeek) boolean
        +sharesAnyDayWith(RepeatSchedule) boolean
    }

    class SoundProfile {
        -SoundType soundType
        -int volume
        +defaultProfile() SoundProfile$
        +getSoundType() SoundType
        +getVolume() int
    }

    class SoundType {
        <<enumeration>>
        BEEP
        NATURE
        MUSIC
        CUSTOM
    }

    class SnoozeManager {
        -int maxSnoozes
        -int snoozeIntervalMinutes
        -Map~String, Integer~ snoozeCounts
        +snooze(String, LocalDateTime) LocalDateTime
        +canSnooze(String) boolean
        +getSnoozeCount(String) int
        +reset(String)
    }

    class SleepSession {
        -LocalDateTime sleepTime
        -LocalDateTime wakeTime
        -int snoozeCount
        -boolean onTime
        +getHoursSlept() double
        +isOnTime() boolean
    }

    class SleepTracker {
        -List~SleepSession~ sessions
        +recordSession(SleepSession)
        +getStatistics() SleepStatistics
        +getSessionCount() int
    }

    class SleepStatistics {
        -double avgHours
        -int totalSnoozes
        -double punctualityRate
        +getAvgHours() double
        +getTotalSnoozes() int
        +getPunctualityRate() double
    }

    class MathChallenge {
        -int operandA
        -int operandB
        -char operator
        -int correctAnswer
        -int attempts
        -boolean solved
        +verify(int) boolean
        +isSolved() boolean
        +isFailed() boolean
        +getDescription() String
    }

    class ChallengeGenerator {
        +generate(Difficulty) MathChallenge
    }

    class Difficulty {
        <<enumeration>>
        EASY
        MEDIUM
        HARD
    }

    class Scheduler {
        -AlarmManager alarmManager
        -SnoozeManager snoozeManager
        -SleepTracker sleepTracker
        -ChallengeGenerator challengeGenerator
        -Map firingAlarms
        -Map activeChallenges
        -Map snoozeUntil
        +tick(LocalDateTime)
        +isFiring(String) boolean
        +snoozeAlarm(String, LocalDateTime) LocalDateTime
        +stopAlarm(String, LocalDateTime)
        +getActiveChallenge(String) MathChallenge
    }

    Alarm *-- RepeatSchedule : compone
    Alarm *-- SoundProfile : compone
    SoundProfile --> SoundType
    AlarmManager o-- Alarm : contiene
    AlarmManager --> ConflictDetector : usa
    Scheduler --> AlarmManager : depende
    Scheduler --> SnoozeManager : depende
    Scheduler --> SleepTracker : depende
    Scheduler --> ChallengeGenerator : depende
    SleepTracker o-- SleepSession : contiene
    SleepTracker --> SleepStatistics : crea
    ChallengeGenerator --> MathChallenge : crea
    ChallengeGenerator --> Difficulty : usa
```

**Justificación del diagrama:**
- `Alarm` **compone** `RepeatSchedule` y `SoundProfile` (composición fuerte — si la alarma desaparece, desaparecen también)
- `AlarmManager` **agrega** `Alarm` (agregación — las alarmas pueden existir sin el manager)
- `Scheduler` **depende** de sus 4 colaboradores inyectados por constructor (dependencia, no composición)
- `SleepTracker` **agrega** `SleepSession` y **crea** `SleepStatistics` (el DTO es nuevo en cada llamada)
- Los enums `SoundType` y `Difficulty` son referencias simples sin relación de herencia

### Diagrama de casos de uso

```mermaid
graph TD
    Usuario((Usuario))

    UC1[Crear alarma]
    UC2[Eliminar alarma]
    UC3[Activar/Desactivar alarma]
    UC4[Configurar nombre y hora]
    UC5[Configurar sonido y volumen]
    UC6[Configurar repetición semanal]
    UC7[Consultar próximas alarmas]
    UC8[Posponer alarma - Snooze]
    UC9[Detener alarma]
    UC10[Detectar conflictos]
    UC11[Resolver reto matemático]
    UC12[Consultar perfil de sueño]

    Sistema((Sistema))

    Usuario --> UC1
    Usuario --> UC2
    Usuario --> UC3
    Usuario --> UC4
    Usuario --> UC5
    Usuario --> UC6
    Usuario --> UC7
    Usuario --> UC8
    Usuario --> UC9
    Usuario --> UC12

    UC1 -.->|include| UC10
    UC9 -.->|extend| UC11
    UC8 -.->|extend| UC11

    Sistema --> UC10
    Sistema --> UC12
```

## Especificación de casos de uso

---

### CU-01: Crear alarma

| Campo | Descripción |
|---|---|
| **Nombre** | Crear alarma |
| **Objetivo** | Añadir una nueva alarma al sistema con su configuración completa |
| **Actor principal** | Usuario |
| **Precondiciones** | El sistema está inicializado. El AlarmManager está disponible. |

**Flujo principal:**
1. El usuario proporciona nombre, hora, minuto, días de repetición y perfil de sonido
2. El sistema valida los datos (nombre no vacío/≤50 chars, hora 0-23, minuto 0-59, volumen 0-100)
3. El sistema verifica que no exista conflicto con alarmas activas (CU-10)
4. El sistema asigna un UUID único a la alarma
5. La alarma se añade al AlarmManager con estado activo=true
6. El sistema confirma la creación

**Flujos alternativos:**
- **2a.** Datos inválidos → se lanza `InvalidAlarmException` con mensaje descriptivo
- **3a.** Conflicto detectado → se lanza `ConflictException` con lista de IDs en conflicto; la alarma NO se añade

**Postcondiciones:** La alarma existe en el sistema, está activa, y es consultable.

**Reglas de negocio:**
- El nombre no puede ser vacío ni superar 50 caracteres
- La hora debe estar entre 0 y 23 (inclusive)
- El minuto debe estar entre 0 y 59 (inclusive)
- El volumen debe estar entre 0 y 100 (inclusive)
- `RepeatSchedule` debe tener al menos un día seleccionado
- Dos alarmas activas con días comunes no pueden estar a menos de 10 minutos (configurable)

---

### CU-02: Eliminar alarma

| Campo | Descripción |
|---|---|
| **Nombre** | Eliminar alarma |
| **Objetivo** | Eliminar permanentemente una alarma del sistema |
| **Actor principal** | Usuario |
| **Precondiciones** | El sistema tiene al menos una alarma registrada |

**Flujo principal:**
1. El usuario proporciona el ID de la alarma a eliminar
2. El sistema busca la alarma por ID
3. El sistema elimina la alarma de la lista
4. La alarma deja de poder dispararse

**Flujos alternativos:**
- **2a.** ID no encontrado → se lanza `AlarmNotFoundException`

**Postcondiciones:** La alarma ya no existe en el sistema.

**Reglas de negocio:** El ID debe corresponder a una alarma existente.

---

### CU-03: Activar/Desactivar alarma

| Campo | Descripción |
|---|---|
| **Nombre** | Activar o desactivar alarma |
| **Objetivo** | Cambiar el estado activo de una alarma sin eliminarla |
| **Actor principal** | Usuario |
| **Precondiciones** | La alarma existe en el sistema |

**Flujo principal:**
1. El usuario proporciona el ID y el nuevo estado (true/false)
2. El sistema localiza la alarma por ID
3. El sistema actualiza el campo `active`
4. Una alarma inactiva no se dispara ni genera conflictos

**Flujos alternativos:**
- **2a.** ID no encontrado → se lanza `AlarmNotFoundException`

**Postcondiciones:** El estado `active` de la alarma refleja el valor solicitado.

**Reglas de negocio:** Las alarmas inactivas son ignoradas por `ConflictDetector` y `Scheduler`.

---

### CU-04: Posponer alarma (Snooze)

| Campo | Descripción |
|---|---|
| **Nombre** | Posponer alarma |
| **Objetivo** | Retrasar una alarma en curso un intervalo configurable |
| **Actor principal** | Usuario |
| **Precondiciones** | La alarma está en estado "firing" (disparada). `SnoozeManager.canSnooze(id)` retorna true. |

**Flujo principal:**
1. El usuario solicita posponer la alarma activa
2. El sistema verifica que la alarma no tenga un reto matemático pendiente
3. `SnoozeManager` incrementa el contador y calcula la hora de reactivación (ahora + intervalo)
4. La alarma deja de estar en estado "firing"
5. El sistema programa la reactivación a la hora calculada
6. El sistema retorna la hora de próxima activación

**Flujos alternativos:**
- **2a.** La alarma tiene `challengeRequired=true` y el reto no está resuelto → se lanza `ChallengeNotSolvedException`
- **3a.** Se ha alcanzado el límite máximo de snoozes → `canSnooze` retorna false; el Scheduler detiene la alarma automáticamente

**Postcondiciones:** La alarma deja de sonar temporalmente. El contador de snoozes aumenta en 1.

**Reglas de negocio:**
- Máximo 5 snoozes por sesión (configurable en construcción del `SnoozeManager`)
- Intervalo de snooze: 5 minutos (configurable)
- Si hay reto matemático, debe resolverse antes de posponer

---

### CU-05: Detener alarma

| Campo | Descripción |
|---|---|
| **Nombre** | Detener alarma |
| **Objetivo** | Apagar definitivamente la alarma en curso y registrar la sesión de sueño |
| **Actor principal** | Usuario |
| **Precondiciones** | La alarma está en estado "firing". |

**Flujo principal:**
1. El usuario solicita detener la alarma
2. El sistema verifica que no haya reto matemático pendiente sin resolver
3. El sistema registra la sesión de sueño en `SleepTracker` (sleepTime = fireTime - 8h, wakeTime = now, snoozes = contador)
4. La alarma deja el estado "firing"
5. El contador de snoozes se reinicia

**Flujos alternativos:**
- **2a.** Reto activo no resuelto (y no fallido) → se lanza `ChallengeNotSolvedException`
- **2b.** Reto fallido (3 intentos agotados) → se permite detener igualmente

**Postcondiciones:** La alarma ya no está activa en esta sesión. La sesión de sueño queda registrada.

**Reglas de negocio:** Un reto fallido (3 intentos) permite detener la alarma. Solo un reto sin intentar o con intentos restantes bloquea el stop.

---

### CU-06: Detectar conflictos entre alarmas

| Campo | Descripción |
|---|---|
| **Nombre** | Detectar conflictos |
| **Objetivo** | Verificar automáticamente que una nueva alarma no se solape con alarmas existentes |
| **Actor principal** | Sistema |
| **Precondiciones** | Se está añadiendo una alarma. Existen alarmas activas en el sistema. |

**Flujo principal:**
1. Al invocar `AlarmManager.addAlarm()`, se llama automáticamente a `ConflictDetector.findConflicts()`
2. Para cada alarma activa existente, se comprueba si comparte al menos un día con la nueva
3. Si hay días comunes, se calcula la diferencia de minutos entre las horas
4. Si la diferencia es menor al umbral (default 10 min), se considera conflicto
5. Si hay conflictos, se lanza `ConflictException` con la lista de IDs en conflicto

**Flujos alternativos:**
- **4a.** No hay alarmas activas → retorna lista vacía, no hay excepción
- **4b.** Los días no se solapan → no hay conflicto aunque las horas sean iguales

**Postcondiciones:** Si hay conflicto, la alarma NO es añadida al sistema.

**Reglas de negocio:**
- Solo se comparan alarmas activas (`isActive() == true`)
- El umbral es configurable (por defecto 10 minutos)
- Los días deben solaparse (una alarma de lunes no conflictúa con una de sábado)

---

### CU-07: Resolver reto matemático

| Campo | Descripción |
|---|---|
| **Nombre** | Resolver reto matemático |
| **Objetivo** | Verificar la respuesta del usuario para desbloquear el apagado de la alarma |
| **Actor principal** | Usuario |
| **Precondiciones** | La alarma tiene `challengeRequired=true` y está en estado "firing". Se ha generado un `MathChallenge`. |

**Flujo principal:**
1. Al dispararse la alarma, el sistema genera un `MathChallenge` vía `ChallengeGenerator` con dificultad MEDIUM
2. El sistema muestra la operación al usuario: `operandA operator operandB = ?`
3. El usuario introduce su respuesta
4. El sistema verifica la respuesta con `challenge.verify(answer)`
5. Si es correcta, el reto queda marcado como resuelto (`isSolved() == true`)
6. El usuario puede ahora detener o posponer la alarma

**Flujos alternativos:**
- **4a.** Respuesta incorrecta → `verify()` retorna false; el intento se contabiliza
- **4b.** Tercer intento incorrecto → `isFailed()` retorna true; la alarma puede detenerse igualmente
- **5a.** Reto ya resuelto → `verify()` retorna false sin incrementar intentos

**Postcondiciones:** El reto queda marcado como resuelto o fallido.

**Reglas de negocio:**
- Máximo 3 intentos antes de que el reto se marque como fallido
- Un reto fallido permite igualmente detener la alarma (penalización implícita)
- La respuesta correcta no se expone públicamente (encapsulación)
- Las operaciones son: suma (+), resta (-), multiplicación (*)
- La resta nunca produce resultado negativo (operandos se intercambian si b > a)

---

### CU-08: Consultar perfil de sueño

| Campo | Descripción |
|---|---|
| **Nombre** | Consultar perfil de sueño |
| **Objetivo** | Obtener estadísticas agregadas de las sesiones de sueño registradas |
| **Actor principal** | Usuario |
| **Precondiciones** | Se ha producido al menos una sesión de sueño (una alarma detenida). |

**Flujo principal:**
1. El usuario solicita las estadísticas de sueño
2. `SleepTracker.getStatistics()` recorre todas las sesiones registradas
3. Calcula promedio de horas dormidas
4. Suma total de snoozes acumulados
5. Calcula porcentaje de sesiones puntuales (snoozeCount ≤ 1)
6. Retorna un `SleepStatistics` inmutable

**Flujos alternativos:**
- **2a.** No hay sesiones registradas → retorna `SleepStatistics{avgHours=0, totalSnoozes=0, punctualityRate=0}`

**Postcondiciones:** El objeto `SleepStatistics` refleja el estado actual de todas las sesiones.

**Reglas de negocio:**
- Una sesión es "puntual" si `snoozeCount <= 1`
- `SleepStatistics` es inmutable — no puede modificarse tras su creación
- El tiempo de sueño se aproxima como `fireTime - 8 horas` (en ausencia de datos reales)

---

## Reflexión técnica

### Decisiones de diseño

**Tiempo inyectado:** La decisión más importante del proyecto. En lugar de usar `LocalDateTime.now()` internamente, el `Scheduler` recibe el tiempo como parámetro en `tick(LocalDateTime)`. Esto hace el código 100% determinista y testeable sin mocks de tiempo, y permite al `Demo` simular escenarios en segundos.

**`RepeatSchedule` como clase wrapper:** Podría haberse usado directamente `EnumSet<DayOfWeek>`, pero la clase wrapper permite añadir presets (`weekdays()`, `weekends()`) y el método `sharesAnyDayWith()` sin exponer la implementación interna. Siguiendo el principio de Tell, Don't Ask.

**`SleepStatistics` inmutable:** El DTO de estadísticas es construido por `SleepTracker` y no tiene setters. Esto previene modificaciones accidentales y hace el objeto seguro para pasar entre componentes.

**`MathChallenge.verify()` sin getter de respuesta:** La respuesta correcta es `private final` y nunca se expone. Esto demuestra encapsulación real: el contrato es "dime si mi respuesta es correcta", no "dame la respuesta para compararla yo mismo".

**Excepciones como `RuntimeException`:** Se eligió `RuntimeException` en lugar de checked exceptions para no contaminar las firmas de todos los métodos con `throws`. Las excepciones de dominio como `ConflictException` y `ChallengeNotSolvedException` representan condiciones de negocio que el llamador puede decidir manejar o no.

### Problemas encontrados

- **Snooze en el Scheduler:** El campo local `snoozeUntil` en el Scheduler generó una colisión de nombres con el método `snoozeAlarm`. Se resolvió renombrando el campo a `snoozeUntil` (Map) y la variable local en el método.
- **Demo con reto aleatorio:** El `ChallengeGenerator` produce operandos aleatorios, lo que hacía el demo no determinista. Se solucionó forzando 3 intentos incorrectos para demostrar el flujo de "reto fallido", y añadiendo un `MathChallenge` fijo (5+3) para mostrar la resolución correcta.

### Mejoras futuras

- Persistencia de alarmas (serialización a JSON o base de datos)
- Modo vacaciones (desactivar todas las alarmas temporalmente)
- Despertar circadiano (aumento gradual de volumen)
- Notificaciones mediante Observer pattern
- Interfaz de línea de comandos interactiva

### Deuda técnica

- El tiempo de "inicio de sueño" se aproxima como `fireTime - 8h`. En una aplicación real, el usuario registraría explícitamente cuándo se fue a dormir.
- `Scheduler` mantiene 3 Maps internos que podrían refactorizarse en un objeto `AlarmSession` para mayor cohesión.

### Patrones aplicados

- **Factory Method:** `RepeatSchedule.daily()`, `RepeatSchedule.weekdays()`, `SoundProfile.defaultProfile()`
- **Factory/Creator:** `ChallengeGenerator` como fábrica de `MathChallenge`
- **Value Object:** `SleepStatistics` (inmutable, sin identidad propia)
- **Dependency Injection:** `Scheduler` recibe todos sus colaboradores por constructor

## Reflexión sobre el uso de IA

### Herramientas utilizadas

**Claude (Anthropic)** — Asistente principal para diseño, planificación e implementación.

### Proceso de uso

La IA fue utilizada en tres fases diferenciadas:

**1. Diseño y especificación:** Se empleó un proceso de brainstorming iterativo con preguntas específicas: arquitectura de paquetes, modelo de `RepeatSchedule`, estrategia de simulación de tiempo. La IA propuso opciones con trade-offs y el alumno tomó las decisiones.

**2. Planificación:** La IA generó un plan de implementación detallado con 13 tareas, cada una con código TDD completo (test primero, implementación después), comandos exactos de Maven y mensajes de commit.

**3. Implementación:** La IA implementó el código siguiendo el plan aprobado. Cada tarea fue revisada contra la especificación y contra criterios de calidad de código.

### Ejemplos de prompts utilizados

```
"Diseña la arquitectura de paquetes para un sistema de alarmas Java sin GUI.
Propón 2-3 opciones con trade-offs."

"¿Cómo modelar la repetición semanal? Opciones: EnumSet directo,
clase wrapper con presets, o bitmask."

"Implementa RepeatSchedule con TDD: test primero (que falle),
luego implementación mínima que lo pase."
```

### Código generado por IA

| Componente | Generado por IA | Modificado | Revisado manualmente |
|---|---|---|---|
| Estructura Maven (pom.xml) | 100% | No | Sí |
| Excepciones propias | 100% | No | Sí |
| RepeatSchedule | 100% | No | Sí (tests verificados) |
| SoundProfile/SoundType | 100% | No | Sí |
| Alarm | 100% | No | Sí (lógica validate()) |
| ConflictDetector | 100% | No | Sí (lógica threshold) |
| AlarmManager | 100% | No | Sí |
| SnoozeManager | 100% | No | Sí |
| SleepTracker/Statistics | 100% | No | Sí |
| MathChallenge | 100% | No | Sí (lógica isFailed()) |
| Scheduler | 95% | 5% | Sí (snooze naming) |
| Demo.java | 80% | 20% | Sí (flujo reto aleatorio) |

### Ventajas observadas

- Velocidad: el esqueleto del proyecto (13 clases + 54 tests) se generó en horas en lugar de días
- Consistencia: los nombres de métodos y las firmas son coherentes entre clases porque la IA mantiene contexto
- TDD natural: la IA sigue el ciclo red-green sin necesidad de recordarlo

### Limitaciones y errores encontrados

- **Reto matemático no determinista:** El `Demo` original usaba `ChallengeGenerator` para el ejemplo, pero los operandos son aleatorios. La IA no detectó inicialmente que esto hacía el demo impredecible. Se corrigió manualmente añadiendo un `MathChallenge` fijo.
- **Importación de `DayOfWeek`:** La primera versión del Demo usaba `java.time.DayOfWeek` inline en el constructor. Se simplificó con un import estático.
- **Validación mental vs. real:** La IA puede generar código que compila pero cuya lógica de negocio requiere verificación cuidadosa. Por ejemplo, la regla `onTime = snoozeCount <= 1` parece trivial pero define qué se considera "puntual" — una decisión de negocio que debe validarse.

### Reflexión crítica

La IA es una herramienta de amplificación, no de sustitución. Fue extremadamente útil para:
- Generar boilerplate (excepciones, getters/setters, pom.xml)
- Mantener consistencia de nombres a lo largo de 13 clases
- Escribir tests antes de la implementación (TDD)

Fue menos fiable para:
- Detectar problemas de usabilidad del Demo (reto aleatorio no demostrable)
- Elegir qué "puntualidad" significa en el dominio del negocio
- Tomar decisiones de diseño que requieren criterio humano

**Todo el código generado fue revisado y ejecutado localmente.** La validación final fue: `mvn test` pasando 54 tests y `java -jar` produciendo la salida esperada.

---

*Proyecto desarrollado para la asignatura de Entornos de Desarrollo — DAM, UCAM 2025/2026*
*Desarrollado con asistencia de Claude (Anthropic)*
