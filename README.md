# PollMe - System Głosowania

Aplikacja Spring Boot do zarządzania wyborami i głosowaniem.

## Technologie

- Java 21
- Spring Boot 3.2.1
- Spring Data JPA
- PostgreSQL
- Maven
- Lombok
- Swagger
- JUnit 5 + Mockito
- Docker & Docker Compose

## Funkcjonalności

### Zarządzanie wyborcami
- Dodawanie nowych wyborców (PESEL, imię, nazwisko)
- Blokowanie/odblokowywanie wyborców
- Przeglądanie listy wyborców

### Zarządzanie wyborami
- Tworzenie instancji wyborów (nazwa, opis, daty rozpoczęcia i zakończenia)
- Definiowanie opcji głosowania (kandydatów)
- Przeglądanie aktywnych wyborów

### Głosowanie
- Oddawanie głosu w wyborach
- Walidacja: wyborca może głosować tylko raz w danej instancji wyborów
- Walidacja: wyborca nie może głosować jeśli jest zablokowany
- Walidacja: głosowanie tylko w aktywnych wyborach w odpowiednim okresie
- Przeglądanie wyników wyborów z procentowym rozkładem głosów

## Architektura

Projekt wykorzystuje warstwową architekturę:

```
com.pollme
├── entity          # Encje JPA (Voter, Election, ElectionOption, Vote)
├── repository      # Repozytoria Spring Data JPA
├── service         # Logika biznesowa
├── controller      # Kontrolery REST
├── dto             # Data Transfer Objects (request/response)
├── mapper          # Mappery encji na DTO
├── exception       # Wyjątki biznesowe i GlobalExceptionHandler
└── config          # Konfiguracja aplikacji (Swagger)
```

## Wymagania

- Java 21
- Maven 3.x
- Docker & Docker Compose

## Uruchomienie

### 1. Uruchom PostgreSQL w Docker

```bash
docker-compose up -d
```

To uruchomi PostgreSQL na porcie 5432 z bazą danych `pollme`.

### 2. Uruchom aplikację

```bash
mvn spring-boot:run
```

Aplikacja będzie dostępna pod: `http://localhost:8080`

### 3. Swagger UI

Otwórz dokumentację API:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

## Zatrzymanie

```bash
# Zatrzymaj aplikację - CTRL+C w terminalu

# Zatrzymaj PostgreSQL
docker-compose down

# Usuń również dane (volumes)
docker-compose down -v
```

## Opcjonalnie: Uruchom aplikację również w Docker

Jeśli chcesz uruchomić całą aplikację w Docker (zamiast lokalnie), odkomentuj sekcję `app` w pliku `docker-compose.yml`, a następnie:

```bash
docker-compose up --build
```

## API Endpoints

### Voters (Wyborcy)

- `POST /api/voters` - Utwórz nowego wyborcę
- `GET /api/voters` - Pobierz wszystkich wyborców
- `GET /api/voters/{id}` - Pobierz wyborcę po ID
- `GET /api/voters/pesel/{pesel}` - Pobierz wyborcę po PESEL
- `PUT /api/voters/{id}/block` - Zablokuj wyborcę
- `PUT /api/voters/{id}/unblock` - Odblokuj wyborcę

### Elections (Wybory)

- `POST /api/elections` - Utwórz nowe wybory
- `GET /api/elections` - Pobierz wszystkie wybory
- `GET /api/elections/{id}` - Pobierz wybory po ID
- `GET /api/elections/active` - Pobierz aktywne wybory
- `POST /api/elections/{id}/options` - Dodaj opcję głosowania
- `GET /api/elections/{id}/options` - Pobierz opcje głosowania
- `GET /api/elections/{id}/results` - Pobierz wyniki wyborów

### Votes (Głosy)

- `POST /api/votes` - Oddaj głos
- `GET /api/votes/{id}` - Pobierz głos po ID
- `GET /api/votes/election/{electionId}` - Pobierz wszystkie głosy w wyborach
- `GET /api/votes/voter/{voterId}/election/{electionId}` - Pobierz głos wyborcy

## Przykładowe żądania

### Utwórz wyborcę

```bash
curl -X POST http://localhost:8080/api/voters \
  -H "Content-Type: application/json" \
  -d '{
    "pesel": "12345678901",
    "firstName": "Jan",
    "lastName": "Kowalski"
  }'
```

### Utwórz wybory

```bash
curl -X POST http://localhost:8080/api/elections \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Wybory na Wójta 2025",
    "description": "Wybory samorządowe",
    "startDate": "2025-01-01T00:00:00",
    "endDate": "2025-12-31T23:59:59"
  }'
```

### Dodaj opcję głosowania

```bash
curl -X POST http://localhost:8080/api/elections/1/options \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jan Kowalski",
    "description": "Kandydat nr 1"
  }'
```

### Oddaj głos

```bash
curl -X POST http://localhost:8080/api/votes \
  -H "Content-Type: application/json" \
  -d '{
    "voterId": 1,
    "electionId": 1,
    "electionOptionId": 1
  }'
```

### Pobierz wyniki

```bash
curl http://localhost:8080/api/elections/1/results
```

## Testy

### Uruchom wszystkie testy

```bash
mvn test
```

### Struktura testów

- **Testy jednostkowe**: `VoterServiceTest`, `VoteServiceTest`
- **Testy integracyjne**: `VoterIntegrationTest`, `VotingFlowIntegrationTest`

## Walidacje biznesowe

### Głosowanie
- Wyborca musi istnieć
- Wyborca nie może być zablokowany
- Wybory muszą być aktywne
- Wybory muszą być w trakcie (między startDate a endDate)
- Wyborca może głosować tylko raz w danej instancji wyborów
- Opcja głosowania musi należeć do wybranych wyborów

### Wybory
- Nazwa wyborów musi być unikalna
- Data zakończenia musi być po dacie rozpoczęcia
- Nie można dodawać opcji do zakończonych wyborów
- Nazwa opcji musi być unikalna w ramach wyborów

### Wyborcy
- PESEL musi być unikalny
- PESEL musi mieć dokładnie 11 cyfr

## Obsługa błędów

Aplikacja zwraca odpowiednie kody HTTP wraz z opisem błędu:

- `200 OK` - Żądanie zakończone sukcesem
- `201 Created` - Zasób został utworzony
- `400 Bad Request` - Błąd walidacji lub logiki biznesowej
- `404 Not Found` - Zasób nie został znaleziony
- `409 Conflict` - Konflikt (np. duplikat PESEL)
- `500 Internal Server Error` - Nieoczekiwany błąd serwera

## Docker - Przydatne komendy

### Sprawdź działające kontenery

```bash
docker ps
```

### Podłącz się do bazy danych

```bash
docker exec -it pollme-postgres psql -U postgres -d pollme
```

### Sprawdź logi PostgreSQL

```bash
docker-compose logs -f postgres
```

### Reset bazy danych

```bash
docker-compose down -v
docker-compose up -d
```

## Konfiguracja

Główna konfiguracja znajduje się w `src/main/resources/application.yml`:

- **Port aplikacji**: 8080
- **URL bazy**: `jdbc:postgresql://localhost:5432/pollme`
- **Username**: postgres
- **Password**: postgres

## Autor

Projekt stworzony jako zadanie rekrutacyjne.
