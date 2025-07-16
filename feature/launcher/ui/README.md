# Launcher UI Module

## Overview
The Launcher UI Module contains the presentation layer components for the launcher feature. It implements the user interface using Jetpack Compose and follows the MVVM (Model-View-ViewModel) architecture pattern.

## Purpose
This module is responsible for displaying the list of installed applications and providing the user interface for launching them. It consumes the domain layer for business logic and data access.

## Key Features
- Display list of installed applications
- Launch applications when selected
- MVVM architecture with Jetpack Compose
- Dependency injection with Koin

## Components

### Screens
- **MainScreen**: The primary UI component that displays the list of installed applications and handles user interactions.

### ViewModels
- **MainViewModel**: Manages UI state and business logic for the main screen:
  - Loads the list of installed applications using the domain layer
  - Handles app launching when a user selects an application
  - Maintains the state of the UI using Kotlin Flow

### Dependency Injection
- **UiModule**: Koin module that provides dependencies for the UI layer, including the MainViewModel

## Architecture
The UI module follows the MVVM architecture pattern:
- **View**: Compose UI components in MainScreen.kt
- **ViewModel**: MainViewModel that manages state and user interactions
- **Model**: Domain layer entities and use cases

## Dependencies
- **Domain Module**: For business logic and use cases
- **Data Module**: For data access (indirectly through the domain module)
- **Jetpack Compose**: For modern declarative UI
- **Koin**: For dependency injection