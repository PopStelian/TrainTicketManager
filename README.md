# Train Ticketing App

Java console application for train reservations, route search, and basic administration.

## Project structure

- `model` - simple entities: `Route`, `Train`, `Booking`, `JourneyOption`
- `repository` - in-memory storage for routes, trains, and bookings
- `service` - business logic: booking, journey search, delays, administration
- `ui` - console menu

## Implemented features

- booking one or more tickets
- capacity check to prevent overbooking
- email-style confirmation after booking
- search for direct or transfer journeys between two stations
- messages when no valid journey exists
- administration: add / edit / delete routes and trains
- show bookings for a specific train
- mark delays and notify passengers


## Startup data

The application starts with demo data from Romania:

- routes: `R1` to `R6`
- trains: `T100` to `T601`

## Usage examples

### 1. List routes

Option:

```text
1
```

Example output:

```text
R1 | Cluj-Napoca - Turda - Alba Iulia - Sibiu - Brasov | Cluj-Napoca -> 25 min -> Turda -> 35 min -> Alba Iulia -> 50 min -> Sibiu -> 70 min -> Brasov
R2 | Timisoara - Arad - Deva - Sibiu | Timisoara -> 35 min -> Arad -> 40 min -> Deva -> 55 min -> Sibiu
```


### 2. List trains

Option:

```text
2
```

Example output:

```text
T100 | route R1 | departure 06:30 | delay 0 min | seats 0/120
T200 | route R2 | departure 07:10 | delay 0 min | seats 0/110
```

### 3. Book tickets

Example:

```text
3
T100
Popescu Ana
ana@example.com
2
```

The application checks available seats and displays the booking confirmation.

### 4. Search a journey

Example:

```text
4
Iasi
Brasov
07:00
```

The result can include a direct journey or a transfer journey, if one exists.

### 5. Admin mode

```text
5
```

The admin mode allows adding, editing or deleting routes and trains (see the application menu).

