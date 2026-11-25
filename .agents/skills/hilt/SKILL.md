---
name: hilt
description: Expert guidance on implementing Dagger Hilt Dependency Injection in modern Android applications with Jetpack Compose, following clean code and architectural best practices. Covers setup, Hilt modules (@Module, @InstallIn, @Binds, @Provides), ViewModel injection (@HiltViewModel, SavedStateHandle), application bootstrap (@HiltAndroidApp), and activity entry points (@AndroidEntryPoint).
---

# Dagger Hilt Dependency Injection Skill

This skill provides comprehensive instructions for integrating Dagger Hilt into an Android application using Jetpack Compose, based on official Android recommendations and expert Hilt guides.

## Core Concepts & Principles
1. **Inversion of Control & Loose Coupling:** Classes do not create their own dependencies; they receive them via constructor or field/parameter injection.
2. **Compile-Time Safety:** Hilt validates dependency wiring at compile time, eliminating runtime DI errors.
3. **Lifecycle Scoping:** Built-in Android components (`SingletonComponent`, `ActivityRetainedComponent`, `ViewModelComponent`, `ActivityComponent`, etc.) manage lifecycle-aware instances.
4. **Clean Code Integration:** Prefer constructor injection with `@Inject` whenever possible. Use `@Module` with `@Binds` for interface-to-implementation bindings (efficient, zero method body boilerplate) and `@Provides` for external/library classes or custom creation logic.

## Step-by-Step Implementation Guide

### 1. Gradle Dependencies & Plugins
In `gradle/libs.versions.toml`:
```toml
[versions]
hilt = "2.56.2" # or compatible version
ksp = "2.3.13"

[libraries]
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }

[plugins]
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
```

In project root `build.gradle.kts`:
```kotlin
plugins {
    alias(libs.plugins.hilt) apply false
}
```

In app `build.gradle.kts`:
```kotlin
plugins {
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

dependencies {
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
```

### 2. Application Entry Point
Annotate your custom `Application` class with `@HiltAndroidApp`:
```kotlin
@HiltAndroidApp
class ToDoApplication : Application()
```

### 3. Database & Repository Modules
Provide Room database and DAOs, and bind repository interfaces:
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    provideDatabase(@ApplicationContext context: Context): TodoDatabase {
        return TodoDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    provideTodoDao(database: TodoDatabase): TodoDao = database.todoDao()

    @Provides
    @Singleton
    provideUserDao(database: TodoDatabase): UserDao = database.userDao()
}
```

If using repository implementation:
```kotlin
class TodoRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val todoDao: TodoDao
) : TodoRepository {
    // ...
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindTodoRepository(impl: TodoRepositoryImpl): TodoRepository
}
```

### 4. ViewModel Injection
Annotate ViewModels with `@HiltViewModel` and constructor with `@Inject`:
```kotlin
@HiltViewModel
class ToDoListViewModel @Inject constructor(
    private val repository: TodoRepository
) : ViewModel() {
    // ...
}
```
For dynamic arguments or `SavedStateHandle`, Hilt automatically provides `SavedStateHandle`:
```kotlin
@HiltViewModel
class ToDoDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: TodoRepository
) : ViewModel() {
    private val toDoId: Int = savedStateHandle.get<Int>("toDoId") ?: -1
    // ...
}
```

### 5. Activity Entry Point
Annotate `MainActivity` with `@AndroidEntryPoint`:
```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    // ...
}
```
In Compose screens, obtain ViewModels simply using `viewModel()` or `hiltViewModel()`:
```kotlin
val viewModel: ToDoListViewModel = viewModel()
// or
val viewModel: ToDoListViewModel = hiltViewModel()
```
