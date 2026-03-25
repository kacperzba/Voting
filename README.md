# Voting API

A simple voting system.

## What it does

- Manage elections
- Add election options
- Register voters
- Cast votes
- View election results

## Tech stack

- Java 17
- Spring Boot / Spring MVC
- Spring Data JPA
- Jakarta Validation
- Lombok
- Maven

## Key business rules

- Elections have a lifecycle: `DRAFT`, `ACTIVE`, `CLOSED`
- Options can be added only while an election is in `DRAFT`
- Closed elections cannot be reopened
- Voting is validated against the current election state and input data

## Project structure

- `api` — controllers and API models
- `domain` — entities, services, repositories, exceptions
- `resources` — application configuration
- `test` — unit and integration tests
