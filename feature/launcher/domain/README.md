# Launcher Domain Module

## Overview
The Launcher Domain Module contains the business logic and core components for the launcher feature. It follows clean architecture principles by defining the domain entities, use cases, and repository interfaces.

## Purpose
This module serves as the business logic layer, independent of UI and data source implementations. It defines the core functionality of the launcher feature and the contracts that the data layer must implement.

## Key Features
- Business logic for retrieving installed applications
- Business logic for launching applications
- Domain entities and repository interfaces
- Clean architecture implementation

## Components

### Models
- **ApplicationInfo**: Data class representing an installed application with:
  - `packageName`: Unique identifier for the application
  - `appName`: Display name of the application

### Interfaces
- **ApplicationsRepository**: Repository interface for accessing installed applications
  - `getInstalledApps()`: Retrieves a list of installed applications
  
- **AppLauncher**: Interface for launching applications
  - `launchApp(packageName)`: Launches an application by its package name

### Use Cases
- **GetInstalledAppsUseCase**: Retrieves the list of installed applications
  - Depends on ApplicationsRepository
  - Returns a list of ApplicationInfo objects

- **LaunchAppUseCase**: Launches an application by its package name
  - Depends on AppLauncher
  - Returns a boolean indicating success or failure

### Dependency Injection
- **DomainModule**: Koin module that provides dependencies for the domain layer

## Architecture
The domain module follows clean architecture principles:
- It contains business logic independent of UI and data sources
- It defines interfaces that the data layer must implement
- It uses use cases to encapsulate business rules
- It has no dependencies on other modules (except for DI framework)

## Usage
The domain module is used by the UI layer to access business logic and by the data layer to implement the required interfaces. It serves as the central component in the clean architecture pattern.