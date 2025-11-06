# KMP Demo Project - Roadmap & Architecture

## Project Overview

This document outlines the Kotlin Multiplatform (KMP) project structure, phases, and architectural evolution. The project is designed to demonstrate progressive modernization and code sharing between Android (XML-based) and iOS platforms.

---

## Current Architecture - Phase 1: Foundation (Main Branch)

### Project Structure

```mermaid
graph TB
    subgraph "Project Root"
        A["DemoXml"]
    end
    
    A --> B["app/"]
    A --> C["shared/"]
    A --> D["iosApp/"]
    A --> E["gradle/"]
    
    B --> B1["src/main/"]
    B1 --> B2["java/ - Android Logic"]
    B1 --> B3["res/ - XML Layouts"]
    B1 --> B4["AndroidManifest.xml"]
    
    B --> B5["build.gradle.kts"]
    
    C --> C1["src/commonMain/"]
    C1 --> C2["(Empty - Placeholder)"]
    C --> C3["src/androidMain/"]
    C --> C4["src/iosMain/"]
    C --> C5["build.gradle.kts"]
    
    D --> D1["iosApp/"]
    D1 --> D2["Swift Source"]
    D1 --> D3["Storyboards/XIB"]
    D --> D4["iosApp.xcodeproj/"]
```

### Technology Stack - Phase 1

#### Android Module (app/)
```mermaid
graph LR
    A["Android App"] --> B["XML UI Layer"]
    A --> C["Retrofit + OkHttp"]
    A --> D["SQLite Database"]
    A --> E["Coroutines"]
    
    C --> C1["REST API Calls"]
    D --> D1["Local Data Persistence"]
    E --> E1["Async Operations"]
```

#### iOS Module (iosApp/)
```mermaid
graph LR
    A["iOS App"] --> B["Swift UI Layer"]
    A --> C["URLSession"]
    A --> D["Core Data"]
    A --> E["Async/Await"]
    
    C --> C1["REST API Calls"]
    D --> D1["Local Data Persistence"]
    E --> E1["Async Operations"]
```


### Dependencies - Phase 1

#### Android (app/build.gradle.kts)
- **androidx.core:ktx** - Android core extensions
- **androidx.appcompat** - Android compatibility
- **retrofit2** - REST client (2.9.0)
- **okhttp3** - HTTP client (4.12.0)
- **kotlinx-coroutines-android** - Async operations
- **ktor-client-core** - HTTP client framework
- **androidx.lifecycle** - ViewModel, LiveData

#### Shared (shared/build.gradle.kts)
- **kotlin.stdlib** - Kotlin standard library
- **kotlinx-coroutines-core** - Shared coroutines
- **ktor-client-core** - Shared HTTP client
- **ktor-serialization-kotlinx-json** - JSON serialization
- **ktor-client-okhttp** - Android HTTP engine
- **ktor-client-darwin** - iOS HTTP engine (implicit)

---

## Phase 2: Shared Network Layer (Phase-2 Branch)

### Architecture Evolution

```mermaid
graph TB
    subgraph "Phase 2: Shared Network Layer"
        direction TB
        
        subgraph "Android"
            A1["Android App Layer"]
            A2["Shared Network Layer"]
            A3["Platform-Specific OkHttp"]
        end
        
        subgraph "Shared (KMP)"
            S1["Common Network API"]
            S2["HTTP Client Abstraction"]
            S3["Data Models"]
            S4["Serialization"]
        end
        
        subgraph "iOS"
            I1["iOS App Layer"]
            I2["Shared Network Layer"]
            I3["Platform-Specific URLSession"]
        end
        
        A1 -->|depends on| A2
        A2 -->|uses| S1
        S1 -->|abstracts| S2
        S3 -->|shared models| S2
        S4 -->|JSON conversion| S2
        
        I1 -->|depends on| I2
        I2 -->|uses| S1
        
        A3 -->|provides| S2
        I3 -->|provides| S2
    end
```

### Code Sharing Strategy

```mermaid
graph TB
    subgraph "Shared Network Layer"
        direction TB
        
        A["Common Code - commonMain"]
        B["Platform Abstraction<br/>expect/actual"]
        
        C["Android Implementation<br/>androidMain"]
        D["iOS Implementation<br/>iosMain"]
        
        A --> B
        B --> C
        B --> D
        
        style A fill:#e1f5
        style C fill:#fff3
        style D fill:#f3e5
    end
```

### Network Layer Design Pattern

```mermaid
sequenceDiagram
    participant App as App Layer
    participant Repo as Repository
    participant Client as API Client
    participant Platform as Platform HTTP Client
    participant Server as Remote Server
    
    App->>Repo: Request Data
    Repo->>Client: Execute Request
    Client->>Platform: Send HTTP Request
    Platform->>Server: Network Call
    Server-->>Platform: Response
    Platform-->>Client: Status + Data
    Client-->>Repo: ApiResponse<T>
    Repo-->>App: Parsed Result
```

### Benefits of Phase 2

| Benefit | Description |
|---------|-------------|
| **Code Sharing** | Network logic shared between Android and iOS |
| **Maintainability** | Single source of truth for API contracts |
| **Consistency** | Unified error handling and response models |
| **Testability** | Easier to mock and test shared logic |
| **Type Safety** | Kotlin's type system across platforms |
| **Reduced Duplication** | Data models defined once |

---





## Dependency Graph - Complete View

```mermaid
graph TB
    subgraph "UI Layers (Platform Specific)"
        A["Android XML UI"]
        B["iOS Swift UI"]
    end
    
    subgraph "App Modules (Platform Specific)"
        C["Android ViewModel"]
        D["iOS ViewController"]
    end
    
    subgraph "Shared Network Layer (Phase 2)"
        E["Common API Client"]
        F["Data Models"]
    end
    
    subgraph "Platform Implementations"
        G["Android OkHttp"]
        H["iOS URLSession"]
    end
    
    A --> C
    B --> D
    C --> E
    D --> E
    E --> F
    E --> G
    E --> H
```

---

## Development Workflow by Phase

### Phase 1: Foundation
```
Branch: main
Focus: Separate platform implementations
├── Android: Retrofit + OkHttp + XML UI
├── iOS: URLSession + Swift UI
└── Shared: Empty module (infrastructure only)
```

### Phase 2: Network Sharing
```
Branch: phase-2-shared-network
Focus: Extract common network layer
├── Create common API interfaces
├── Extract data models
├── Implement expect/actual pattern
├── Share HttpClient configuration
└── Maintain platform-specific HTTP engines
```

### Phase 3: Database Sharing (phase-3-shared-database / ph-2 branch)

**Branch**: ph-2 (current), phase-3-shared-database (planned)
**Focus**: Migrate from SQLiteOpenHelper to SQLDelight while sharing the same database file

#### Current Status: Hybrid Database Architecture

We are transitioning from legacy Android SQLiteOpenHelper to shared SQLDelight:

```mermaid
graph TB
    subgraph "Single Database File: app_data.db (version 2)"
        DB[(app_data.db<br/>posts, users, photos,<br/>comments, albums, todos)]
    end

    subgraph "Legacy System (Android Only)"
        A[DatabaseHelper<br/>SQLiteOpenHelper]
    end

    subgraph "New System (KMP Shared)"
        B[SQLDelight Driver]
        C[Type-safe Queries]
    end

    A -->|reads/writes| DB
    B -->|reads/writes| DB
    C -->|uses| B

    style DB fill:#e1f5fe
    style A fill:#fff3e0
    style B fill:#c8e6c9
```

#### Database Sharing Configuration

✅ **CONFIRMED: Both systems share `app_data.db`**

| Component | Database Name | Version | Tables |
|-----------|---------------|---------|--------|
| **DatabaseHelper** (legacy) | `app_data.db` | 2 | All 6 tables |
| **SQLDelight** (new) | `app_data.db` | 2 | Albums only (Phase 1) |

**File Locations:**
- Android DatabaseHelper: `app/src/main/java/dev/zaidaziz/demoxml/database/DatabaseHelper.kt`
- SQLDelight Schema: `shared/src/commonMain/sqldelight/dev/zaidaziz/demoxml/AppDatabase.sq`
- Android Driver: `shared/src/androidMain/kotlin/dev/zaidaziz/shared/data/db/DatabaseDriverFactory.android.kt`

#### Migration Strategy

```mermaid
graph LR
    A[Phase 3.1<br/>Add all tables<br/>to SQLDelight] --> B[Phase 3.2<br/>Parallel Usage<br/>Both systems work]
    B --> C[Phase 3.3<br/>Gradual Migration<br/>Replace queries]
    C --> D[Phase 3.4<br/>Remove DatabaseHelper<br/>SQLDelight only]

    style A fill:#fff3e0
    style B fill:#fff9c4
    style C fill:#e1f5fe
    style D fill:#c8e6c9
```

#### Implementation Steps

**Step 1: Complete SQLDelight Schema** ✅ Current Phase
```kotlin
// AppDatabase.sq - Add all 6 tables matching DatabaseHelper structure
CREATE TABLE posts (...);
CREATE TABLE users (...);
CREATE TABLE photos (...);
CREATE TABLE comments (...);
CREATE TABLE albums (...);
CREATE TABLE todos (...);
```

**Step 2: Ensure Version Compatibility**
```kotlin
// Both systems use version 2
// DatabaseHelper.kt
companion object {
    private const val DATABASE_VERSION = 2
}

// DatabaseDriverFactory.android.kt
override val version: Long = 2  // Must match!
```

**Step 3: Parallel Usage**
- Old code continues using DatabaseHelper
- New code uses SQLDelight queries
- Both read/write to same `app_data.db` file
- No data duplication or sync needed

**Step 4: Gradual Migration**
- Migrate one feature at a time
- Replace ContentValues with SQLDelight queries
- Test thoroughly before removing old code

#### Project Structure

```
shared/src/
├── commonMain/
│   ├── kotlin/dev/zaidaziz/shared/data/
│   │   ├── db/
│   │   │   ├── Database.kt (wrapper)
│   │   │   └── DatabaseDriverFactory.kt (expect)
│   │   └── repository/
│   │       └── (shared repositories)
│   └── sqldelight/dev/zaidaziz/demoxml/
│       └── AppDatabase.sq (ALL 6 tables)
├── androidMain/
│   └── kotlin/.../db/
│       └── DatabaseDriverFactory.android.kt
└── iosMain/
    └── kotlin/.../db/
        └── DatabaseDriverFactory.ios.kt

app/src/main/java/dev/zaidaziz/demoxml/
└── database/
    └── DatabaseHelper.kt (legacy, to be deprecated)
```

#### Database Driver Implementation

```kotlin
// Android (reads existing app_data.db created by DatabaseHelper)
actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(
            schema = AppDatabase.Schema,
            context = context,
            name = "app_data.db"  // Same file as DatabaseHelper!
        )
    }
}

// iOS (creates new app_data.db with same schema)
actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(
            schema = AppDatabase.Schema,
            name = "app_data.db"
        )
    }
}
```

#### Benefits of Shared Database

| Benefit | Description |
|---------|-------------|
| **No Data Migration** | SQLDelight reads existing DatabaseHelper data |
| **Gradual Migration** | Migrate features incrementally without breaking changes |
| **Type Safety** | SQLDelight generates type-safe Kotlin APIs |
| **Cross-Platform** | Same database logic on Android and iOS |
| **Modern API** | Coroutines-based API vs callback-based ContentValues |
| **Less Boilerplate** | No manual SQL string building or cursor parsing |

#### Tables Schema Overview

All 6 tables are defined identically in both systems:

| Table | Columns | Purpose |
|-------|---------|---------|
| **posts** | id, user_id, title, body | User posts/articles |
| **users** | id, name, username, email, phone, website | User profiles |
| **photos** | id, album_id, title, url, thumbnail_url | Photo gallery |
| **comments** | id, post_id, name, email, body | Comments on posts |
| **albums** | id, user_id, title | Photo albums |
| **todos** | id, user_id, title, completed | Todo items |

#### Next Steps

1. ✅ Define all 6 tables in `AppDatabase.sq`
2. ✅ Configure SQLDelight to use `app_data.db` version 2
3. 🔄 Test both systems accessing same database (current)
4. ⏳ Migrate Album feature to use SQLDelight queries
5. ⏳ Gradually migrate remaining features
6. ⏳ Remove DatabaseHelper once all code uses SQLDelight

### Phase 4: Full Domain Sharing
```
Branch: phase-4-full-sharing
Focus: Share business logic
├── Extract use cases
├── Share domain entities
└── Unified business logic
```

---

## Key Expect/Actual Declarations

### Phase 1 → Phase 2 Transition

```
File: shared/src/commonMain/kotlin/dev/zaidaziz/shared/data/network/HttpClient.kt

expect fun createHttpClient(): HttpClient

File: shared/src/androidMain/kotlin/dev/zaidaziz/shared/data/network/HttpClient.android.kt

actual fun createHttpClient(): HttpClient {
    return HttpClient(OkHttp) {
        // Android-specific config
    }
}

File: shared/src/iosMain/kotlin/dev/zaidaziz/shared/data/network/HttpClient.ios.kt

actual fun createHttpClient(): HttpClient {
    return HttpClient(Darwin) {
        // iOS-specific config
    }
}
```

---

## Building & Testing Strategy

### Local Development

```mermaid
graph LR
    A["Android App"] -->|gradle sync| B["Shared Module"]
    C["iOS App"] -->|build phases| B
    
    B -->|build & test| D["commonMain"]
    D -->|compile| E["androidMain + iosMain"]
```

### CI/CD Considerations

- **Android Tests**: Unit tests in `commonTest`, instrumented in `androidDeviceTest`
- **iOS Tests**: Swift XCTest framework
- **Shared Tests**: Kotlin test framework in `commonMain/commonTest`

---

## Migration Path: XML to KMP

```mermaid
graph LR
    A["Phase 1<br/>XML Android<br/>Swift iOS"] -->|Extract Network| B["Phase 2<br/>Shared Network<br/>XML Android<br/>Swift iOS"]
    B -->|Extract Database| C["Phase 3<br/>Shared Data Layer<br/>XML Android<br/>Swift iOS"]
    C -->|Extract Domain| D["Phase 4<br/>Shared Business Logic<br/>Modern UI (Optional)"]
```

---

## Standards & Best Practices

### Code Organization
- **Package structure** follows feature-based modularity
- **Separation of concerns**: Network, Data, Domain, UI
- **DRY principle**: Single responsibility per file
- **Naming conventions**: PascalCase for classes, camelCase for functions

### Architecture Principles
- **SOLID principles** applied across layers
- **Dependency injection** for testability
- **Expect/Actual pattern** for platform-specific code
- **Immutable data models** for thread safety

### Testing Strategy
- **Unit tests** in commonTest (shared logic)
- **Integration tests** in platform-specific modules
- **Mock implementations** for external dependencies

### Documentation
- Inline code comments for complex logic
- README files in each major directory
- Keep this roadmap updated with each phase

---

## Gradle Configuration Templates

### Phase 2 Shared Network Module
```kotlin
// shared/build.gradle.kts updates
sourceSets {
    commonMain {
        dependencies {
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
    }
    androidMain {
        dependencies {
            implementation(libs.ktor.client.okhttp)
        }
    }
    iosMain {
        dependencies {
            implementation(libs.ktor.client.darwin)
        }
    }
}
```

---

## Quick Reference: Branch Status

| Branch | Phase | Status | Focus |
|--------|-------|--------|-------|
| `main` | 1 | ✓ Active | Foundation Setup |
| `phase-2-shared-network` | 2 | → Ready | Network Layer |
| `phase-3-shared-database` | 3 | → Planned | Database Layer |
| `phase-4-full-sharing` | 4 | → Planned | Domain Logic |

---

## Getting Started

### Phase 1: Main Branch (Current)
1. Clone repository
2. Open Android project in Android Studio
3. Build and run `app` module
4. Open iOS project in Xcode
5. Build and run `iosApp` target

### Phase 2: Network Layer (Next)
```bash
git checkout phase-2-shared-network
# Shared network code will be in shared/src/commonMain/
```

---

## Contact & Questions

For architecture decisions and implementation details, refer to the README files in respective modules.

---

**Last Updated**: Phase 1 Complete  
**Next Phase**: Phase 2 - Shared Network Layer

