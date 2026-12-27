# MED-25 – Kaskady i relacje dwukierunkowe

## 1. Usuwanie lekarza i jego konta

### Przed poprawkami

| Operacja | HTTP | Zmiany w bazie |
|---|---|---|
| Usunięcie lekarza | 500 | Brak |
| Usunięcie konta przypisanego do lekarza | 500 | Brak |

Usuwanie lekarza blokował klucz obcy w tabeli doctor_facilities.
Usuwanie jego konta blokował klucz obcy w tabeli doctors.

### Wprowadzone poprawki

Przed usunięciem lekarza odpinamy go od wszystkich placówek
za pomocą metody removeDoctor() i zapisujemy zmodyfikowane
placówki, ponieważ Facility jest właścicielem relacji.

Hibernate sam usuwa wpisy z doctor_specializations,
ponieważ Doctor jest właścicielem tej relacji.

Nie zastosowano CascadeType.REMOVE, ponieważ lekarz,
konto, placówki i specjalizacje mają niezależne cykle życia.

### Po poprawkach

| Tabela | Przed | Po |
|---|---:|---:|
| user_account | 2 | 2 |
| patients | 1 | 1 |
| doctors | 1 | 0 |
| doctor_facilities | 2 | 0 |
| doctor_specializations | 2 | 0 |
| facilities | 2 | 2 |
| specializations | 3 | 3 |

Usunięcie lekarza nie powoduje usunięcia jego konta,
placówek ani specjalizacji.

Po usunięciu lekarza można również usunąć jego konto
bez naruszenia klucza obcego.

## 2. Kaskady Patient – UserAccount

### Przed poprawkami

Tworzenie pacjenta wymagało osobnego zapisu konta
i pacjenta w PatientService.

Usunięcie pacjenta zwracało HTTP 204 i powodowało
usunięcie jednego pacjenta oraz jednego konta.

Obie operacje były realizowane ręcznie przez serwis,
bez wykorzystania kaskad Hibernate.

### Wprowadzone poprawki

Dodano CascadeType.PERSIST do relacji Patient – UserAccount.
Usunięto ręczne wywołanie userAccountRepository.save()
podczas tworzenia pacjenta.

### Test CascadeType.PERSIST

| Tabela | Przed | Po |
|---|---:|---:|
| user_account | 1 | 2 |
| patients | 1 | 2 |

Zapis pacjenta automatycznie zapisuje jego nowe konto.

### Test CascadeType.REMOVE

Zmieniłem konfigurację kaskady na CascadeType.ALL.
Usunąłem ręczne usuwanie konta z PatientService.

| Tabela | Przed | Po |
|---|---:|---:|
| user_account | 2 | 1 |
| patients | 2 | 1 |

Pozostałe tabele bez zmian.

Usunięcie pacjenta automatycznie usuwa jego konto.
Efekt jest identyczny jak przed poprawkami, jednak teraz
Hibernate odpowiada za usunięcie obu encji w ramach
jednej transakcji.

Kaskada działa jednokierunkowo: Patient -> UserAccount.

## 3. Podsumowanie konfiguracji relacji

Do uzupełnienia po zakończeniu implementacji.

## 4. Discovery relacji dwukierunkowych

### Rekurencja w JSON
Przy zwracaniu encji bezpośrednio z kontrolera może dojść
do zapętlenia podczas serializacji JSON.

Przykład:

Doctor -> Facility -> Doctor -> Facility -> ...

Lekarz posiada kolekcję placówek, a każda placówka
posiada kolekcję lekarzy.

W projekcie unikam tego problemu ponieważ zwracam DTO, np. DoctorDto zwraca kolekcje FacilityDto, 
ale FacilityDto nie zwraca kolekcji lekarzy.

### Lombok na encjach z relacjami
Automatyczne generowanie metod toString(), equals()
i hashCode() może powodować problemy w przypadku
relacji dwukierunkowych.

Uwzględnienie powiązanych encji w tych metodach może
prowadzić do rekurencji, StackOverflowError oraz
niepotrzebnego pobierania danych z relacji LAZY.

### Niespójność stron relacji
Hibernate nie synchronizuje automatycznie obu stron
relacji dwukierunkowej w pamięci aplikacji.

Dodanie lekarza do kolekcji doctors w Facility nie
powoduje automatycznego dodania placówki do kolekcji
facilities w Doctor.

Dlatego zastosowałem metody pomocnicze:

- Facility.addDoctor()
- Facility.removeDoctor()
- Doctor.addSpecialization()
- Doctor.removeSpecialization()