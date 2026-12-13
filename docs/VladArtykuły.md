
# VLAD NOTATKI

## 1. Relacja 1:1 – @OneToOne

Vlad rekomnduje używania wspólnego klucza głownego (`MapsId`) ze wzgledu na prostote i wydajność ponieważ ogranicza liczbe kolumn i indeksów w bazie.

Stosowanie niepotrzebnych relacji dwukierunkowych powoduje podczas zapytania od strony `"mappedby"` generowanie dodatkowych zapytań przez Hibernate który pomimo ustawienia `LAZY` ustala identyfikator powiązanej encji i sprawdza czy ona istnieje.

W przypadku obowiązkowej relacji dwukierunkowej zastosowanie `@MapsId` ustawienie `LAZY` i `Optional  = false` po stronie mapowane pozwala uniknąć dodatkowych zapytań.

### Jak podejmować decyzję?

| Sytuacja | Rozwiązanie |
|---|---|
| Encje mają niezależną tożsamość | Osobne PK i FK |
| Encja zależna nie potrzebuje własnej tożsamości | `@MapsId` |
| Potrzebujesz relacji dwukierunkowej i obie encje muszą istnieć | `@MapsId` + `LAZY` + `optional = false` |
| Nie potrzebujesz relacji dwukierunkowej | Relacja jednokierunkowa |

---

## 2. Relacja 1:N – @OneToMany

Vlad pokazuje ze jednokierunkowe `@OneToMany` bez `@JoinColumn`, tworzy dodatkową tabele pośrednią co zwieksza ilość operacji SQL ktore muszą zostać wykonane na tej tabeli, dodanie `@JoinColumn` po stronie rodzica rowiązuje problem dodatkowej tabeli pośredniej ale nadal generuje dodatkowe operacje SQL, ponieważ hibernate najpierw zapisuje encje dzieci a dopiero potem uzupełnia klucze obce.

Wniosek jest taki ze w wielu przypadkach `@ManyToOne` z `@JoinColumn` po stronie dziecka jest lepszym wyborem bo nie generuje dodatkowych operacji.

Zwykle najlepiej unikać jednokierunkowego `@OneToMany` po stronie rodzica jesli relacje możemy zrealizować poprzez jednokierunkowe `@ManyToOne` po stronie dziecka.

Relacje dwukierunkową warto stosować kiedy rzeczywiście jej potrzebujemy a liczba elementów jest niewielka.

W przypadku dużej kolekcji lepiej zastosować `@ManyToOne` z zapytaniami z możliwością paginacji.

---

## 3. Relacja M:N – @ManyToMany

Przy relacjach `@ManyToMany` potrzebujemy tabeli pośredniej ponieważ wiele rekordów w jednej tabeli może być powiązane z wieloma rekordami w drugiej tabeli.

Stosowanie `List` przy relacjach `@ManyToMany` jest nieefektywne ponieważ Hibernate np. przy usunieciu jednego wiersza usuwa wszystkie powiązania, a potem ponownie zapisuje te które nie zostały przeznaczone do usunięcia, dlatego preferowaną kolekcją przy tej relacji jest `Set` ponieważ w przypadku Setu hibernate usuwa tylko konkretne powiązanie.

Stosowanie kaskady `Remove` przy relacji `@ManyToMany` może doprowadzić do usunięcia współdzielonych encji.

Rownież przy tej relacji wymagane są metody sychronizującę obie strony aby zachować spójność obiektów w javie.

Jeśli potrzebujemy posortowanej kolekcji możemy używać `SortedSet` z adnotacją `@SortNatural` lub `@SortComparator`.

Należy też pamiętać o poprawnej implementacji `equals` i `hashCode` do porównywania encji wykorzystywać unikalny klucz biznesowy lub odpowiednio obsłużony identyfikator encji.
