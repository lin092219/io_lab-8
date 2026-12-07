# Testy, którym można zaufać

Projekt startowy wspólnych laboratoriów 09-10. Wymagania: JDK 17 lub 21 i Maven 3.9.x.
Instrukcja zajęć: `09-unit-tests/tasks.md` w repozytorium kursu.

```sh
mvn test
```

Pierwsze uruchomienie pobiera zależności i wymaga Internetu. Początkowe testy celowo mają słabe asercje,
a kod zawiera błąd do znalezienia na podstawie specyfikacji.
Testy `PricingService` z mockiem `PriceCatalog` napiszesz w zadaniu 5.
Notatki uzupełniaj w `observations.md`. Materiał `review/` służy do oceny propozycji testów.
