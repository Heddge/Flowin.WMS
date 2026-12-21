# Flowin.WMS

**Warehouse Management System for a Sorting Center**

Flowin.WMS is a backend-oriented Warehouse Management System (WMS) designed to manage and coordinate warehouse operations within a single sorting center.

The project focuses on reliable inventory management, controlled stock movements, warehouse task processing, and data consistency.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Backend development |
| Spring Boot | Backend application framework |
| PostgreSQL | Relational database |
| React + TypeScript | Web client |
| Android | Mobile client for warehouse workers |
| Nginx | Web server and reverse proxy |
| Docker | Application containerization |

## System Architecture

The system follows a **Modular Monolith** architecture. Its backend is organized into modules responsible for individual warehouse domains and business processes.

The deployment architecture includes separate application environments for the web server, backend application, and database.

<p align="center">
  <img src="docs/diagrams/deploymentdiagram.svg" width="100%" alt="Flowin.WMS Deployment Diagram">
</p>

## Database Design

The database schema represents the core warehouse domain, including warehouse infrastructure, inventory balances, employees, tasks, reservations, orders, and stock movement history.

The data model is designed to maintain consistency between inventory records and warehouse operations.

<p align="center">
  <img src="docs/diagrams/erdiagram.svg" width="100%" alt="Flowin.WMS Entity Relationship Diagram">
</p>

---

**Flowin.WMS** — a warehouse management system built with a focus on backend engineering, data integrity, and reliable business operations.
