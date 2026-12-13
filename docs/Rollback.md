# MED-26 – Test rollbacku podczas przekazywania wizyt

## Cel testu

Sprawdzenie, czy przekazywanie wizyt innemu lekarzowi odbywa się w ramach jednej transakcji i czy wystąpienie błędu powoduje wycofanie wszystkich zmian.

## Stan bazy przed operacją

Lekarz A: `2c0c6e43-d394-46e4-9938-5ff6315728dc`

Lekarz B: `f6b0d39e-995f-43c2-9d8e-832d7128dbd9`

Data testu zastępstwa: 05.05.2031.

| ID wizyty | Lekarz | Godzina rozpoczęcia | Version |
|---|---|---|---|
| 6 | A | 09:00 | 0 |
| 7 | A | 09:30 | 0 |
| 8 | B | 09:30 | 0 |

## Wykonanie operacji

Pierwsza wizyta nie kolidowała z terminami lekarza zastępcy, dlatego metoda `changeDoctor()` zmieniła przypisanego lekarza.

Przy sprawdzaniu drugiej wizyty wykryto kolizję terminów i został rzucony `MedicalClinicException`.

## Logi aplikacji

Wybrane fragmenty rzeczywistych logów z 13.12.2026:

```text
18:55:56.614 Creating new transaction with name
[com.github.kaslern.medicalclinic.visit.VisitService.transferVisits]:
PROPAGATION_REQUIRED,ISOLATION_DEFAULT

18:55:56.910 update visits set doctor_id=?,end_time=?,
patient_id=?,start_time=?,version=? where id=? and version=?

18:55:56.915 Completing transaction for
[com.github.kaslern.medicalclinic.visit.VisitService.transferVisits]
after exception: com.github.kaslern.medicalclinic.exception.MedicalClinicException:
Visit time overlaps with an existing visit

18:55:56.918 Initiating transaction rollback

18:55:56.919 Rolling back JPA transaction on EntityManager

18:55:56.924 domain error VISIT_TIME_OVERLAP:
Visit time overlaps with an existing visit
```

## Odpowiedź HTTP

```json
{
    "detail": "Visit time overlaps with an existing visit",
    "instance": "/visits/transfer",
    "status": 409,
    "title": "Conflict",
    "code": "VISIT_TIME_OVERLAP"
}
```

## Stan bazy po operacji

| ID wizyty | Lekarz | Godzina rozpoczęcia | Version |
|---|---|---|---|
| 6 | A | 09:00 | 0 |
| 7 | A | 09:30 | 0 |
| 8 | B | 09:30 | 0 |

## Wnioski

Hibernate dzięki mechanizmowi Dirty Checking wykrył zmianę lekarza w pierwszej wizycie i wykonał zapytanie UPDATE podczas automatycznego flush przed kolejnym zapytaniem SELECT.

Pomimo wykonania UPDATE zmiany nie zostały zatwierdzone. Wykrycie kolizji drugiej wizyty spowodowało rzucenie wyjątku i rollback całej transakcji.

Stan bazy przed wykonaniem operacji i po niej jest identyczny, łącznie z wartościami version.

Test potwierdził atomowość operacji przekazywania wizyt – wszystkie zmiany zostają zatwierdzone albo wszystkie zostają wycofane.

**Wynik testu: pozytywny.**