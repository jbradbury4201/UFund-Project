---
geometry: margin=1in
---
# PROJECT Design Documentation

## Team Information
* Team name: Bricked Builders
* Team members
  * Matthew Malanga
  * Jason Bradbury 
  * Omer Bahadir
  * Patrick Natale

## Executive Summary

This project is a web-based U-Fund application for BTC (Because They Care) that helps organize and distribute essential items like food and clothing to people in need.

### Purpose
The U-Fund application helps BTC manage its charitable work. Administrators can organize and modify a list of supplies such as food, clothing, and hygiene products, while helpers and users can see what is offered and order items that are available.

### Glossary and Acronyms

| Term | Definition |
|------|------------|
| SPA | Single Page Application |
| U-Fund | The web application supporting BTC's charitable operations |
| Need | A specific essential item (food, clothing, etc.) required for distribution |
| Basket | A storage of the Needs a User wants to order |
| Helper | The role of a User that wants needs |
| Admin | A user who manages the Need inventory |
| User | An identity of someone using the BTC website |
| BTC | Because They Care - organization |
| DAO | Data Access Object |
| REST | Representational State Transfer |

## Requirements

This section describes the features of the BTC U-Fund application.

### Definition of MVP
The MVP is a web platform where BTC administrators can create and manage a list of essential items, and helpers can browse available supplies to help with distribution. The system saves inventory data to persistent storage and includes a simple, responsive interface.

### MVP Features
- **Need Management**: Create, view, edit, and remove essential item needs
- **Search Functionality**: Look up needs by name or type
- **Persistent Storage**: JSON file-based data storage
- **REST API**: RESTful endpoints for all operations
- **Responsive UI**: Angular-based single page application

### Enhancements
- Search and filtering by type or location
- User authentication with roles for volunteers and admins
- Real-time inventory updates and low-stock alerts
- Improved accessibility and interface polish
- Features for tracking distributions and generating reports

## Application Domain

![Domain Model](Design_Model.png)

The BTC U-Fund system focuses on managing essential items for people in need. The two main entities are **Needs** and **Baskets**. A Need represents one essential item (like food, clothing, or hygiene products) and includes details like name, type, quantity, and urgency. Baskets contain the needs that each User wants. Each User has one basket tied to their entity, and can add the respective needs that they would like to their basket.  

Administrators can create, edit, or delete Needs. Helpers can browse what’s available and add items to their Basket.

## Architecture and Design

### Summary

![The Tiers & Layers of the Architecture](architecture-tiers-and-layers.png)

The BTC U-Fund web app follows a Model–View–ViewModel (MVVM) structure:

**View Layer**: Angular & TypeScript single-page application  
**ViewModel Layer**: Spring Boot REST API with three main controllers:
- `NeedController` - Handles operations for individual essential items  
- `BasketController` - Manages user baskets 

**Model Layer**:  
- Model Classes: `Need`, `Basket`, `User`  
- DAO Interfaces: `NeedDAO`, `BasketDAO`  
- DAO Implementations: `NeedFileDAO`, `BasketFileDAO`  
- Storage: `needs.json`, `basket.json`

### Overview of User Interface

The interface is built in Angular to keep it straightforward for BTC staff and volunteers. Navigation lets users browse needs, search for specific items, and see inventory details. The layout adapts to different screen sizes, and every action gives clear visual feedback.

### View Tier
The View Tier includes the Angular components that handle display and user interaction. Main components include:

- **App Component**: Root component managing global app state  
- **Basket Component**: Display User's basket and manage ordering
- **Need Components**: Display and update individual items  
- **Search Components**: Handle searching and filtering inventory  
- **Service Layer**: sends HTTP requests to the backend API  

Angular communicates with the REST API using HTTP requests, keeping the user interface separate from the business logic.

### ViewModel Tier
This tier contains the REST API built with Spring Boot. It includes:

**NeedController** – Handles creating, updating, and deleting essential item needs, and searching by name or type.  
**BasketController** – Handles updating, adding, and deleting needs in a User's respective basket
**InventoryController** – Manages overall inventory operations and reporting across the BTC system.

### Model Tier
The Model Tier handles data persistence and business logic:

**Model Classes**:  
- `Need`: Represents an essential item with properties like id, name, type, and quantity  
- `User`: Represents a User entity with a username
- `Baslet`: Represents the items that a User wants to order or is interested in (shopping cart)

**Data Access Layer**:  
- `NeedDAO` and `BasketDAO`: Define how data is accessed  
- `NeedFileDAO` and `BasketFileDAO`: Implement file-based persistence using JSON  

The DAOs handle saving and loading data safely, and they automatically generate unique IDs for each item.

## OO Design Principles

**Single Responsibility Principle**: Each class focuses on one clear task — controllers handle HTTP requests, DAOs handle data, and models represent entities.  

**Dependency Inversion Principle**: Controllers depend on DAO interfaces, not specific implementations, making the system flexible and easier to test.  

**Open/Closed Principle**: The DAO design allows adding new storage methods later without changing existing code.  

**Interface Segregation Principle**: Separate DAOs for Needs and Baskets ensure that each only exposes the methods it actually requires.  

## Static Code Analysis / Future Design Improvements

**Areas for Improvement**
1. Better exception handling for inventory and distribution operations  
2. More input validation for item data and quantities  
3. Remove small code duplications in DAOs  
4. Add authentication for BTC staff and volunteers  

**Future Plans**
- Move from JSON to a database for larger inventories  
- Add low-stock alerts and real-time updates  
- Add barcode scanning for faster inventory management  
- Build reporting features to show BTC’s community impact  

## Testing

### Acceptance Testing
All user stories for the MVP were implemented and verified. The main focus was testing inventory management, maintaining basket statuses, and search features to make sure BTC’s workflow needs were met.

### Unit Testing and Code Coverage
The testing plan covered all layers:

- **Model Tier**: Verified constructors, getters, and business logic for `Need` and `Basket`  
- **Persistence Tier**: Tested all CRUD and search operations in `NeedFileDAOTest` and `BasketFileDAOTest`  
- **Controller Tier**: Checked HTTP request handling and integration with persistence logic  

We aimed for around 80% overall coverage, and closer to 90% for the main business logic that handles essential item distribution.

## Ongoing Rationale

**2024/09/30: Sprint 1** – We chose JSON file-based persistence for the MVP because it was simple to set up and let BTC start managing inventory quickly without a database.  

**2024/09/30: Sprint 1** – We used separate DAO classes for Needs and Baskets to keep responsibilities clear and let each evolve independently later.  

**2024/09/30: Sprint 1** – We built tests without mocking frameworks so they reflect how the full system behaves, helping us catch real integration problems early.

**[Sprint 2, 3 & 4]** Expand to cover up to 4 OO principles and include supporting diagrams._

## Static Code Analysis / Future Design Improvements

**[Sprint 4]** Identify areas flagged by static analysis and provide recommendations._

**Areas for Improvement**
1. Example issue  
2. Example issue  

**Future Plans**
- Example improvement  
- Example improvement  

## Testing

> _Provide information about the testing performed and the results._

### Acceptance Testing
**[Sprint 2 & 4]** Summarize acceptance testing results._

### Unit Testing and Code Coverage
**[Sprint 4]** Discuss your unit testing strategy, coverage targets, and achieved results._

## Ongoing Rationale

**[Sprint 1, 2, 3 & 4]** Throughout the project, record key team decisions, design milestones, and justification._

- **YYYY/MM/DD: Sprint X** – Example decision and reasoning
