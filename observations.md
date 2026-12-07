# Notatki z laboratorium

## Ocena początkowego testu

- Dlaczego asercja nie wystarcza do sprawdzenia rabatu:
  `assertTrue(result >= 0)` sprawdza tylko, czy cena nie jest ujemna — nie
  porównuje jej z kwotą ze specyfikacji. Każda dodatnia liczba, także błędna,
  przechodzi test. Dla 1000 groszy, SILVER, bez abonamentu oczekiwane jest 900,
  a zwrócone 1000 — oba wyniki spełniają warunek, więc błąd rabatu pozostaje
  niewykryty. Test weryfikuje własność wyniku, nie jego wartość.

## Przypadki przed pisaniem testów

| Dane wejściowe | Oczekiwany wynik ze specyfikacji | Wykrywany błąd |
| --- | --- | --- |
| 4999, SILVER, false | 4499 | próg liczony od ceny po rabacie zamiast od bazowej (odjęcie 500 dałoby 3999) |
| 5000, SILVER, false | 4000 | brak odjęcia 500 na progu (4500) |
| 5001, SILVER, false | 4000 | odjęcie 500 poniżej progu lub zaokrąglenie w górę (4001) |
| 4999, GOLD, false | 3999 | próg liczony od ceny po rabacie (3499) |
| 5000, GOLD, false | 3500 | brak odjęcia 500 na progu (4000) |
| 5001, GOLD, false | 3500 | odjęcie 500 poniżej progu |
| 4999, STANDARD, false | 4999 | odjęcie 500 poniżej progu (4499) |
| 5000, STANDARD, false | 4500 | brak odjęcia 500 na progu (5000) |
| 5001, STANDARD, false | 4501 | odjęcie 500 poniżej progu |
| 101, SILVER, false | 90 | zaokrąglenie w górę (91) |
| 101, GOLD, false | 80 | zaokrąglenie w górę (81) |
| 6000, SILVER, false | 4900 | błąd z przykładu ze specyfikacji |
| 0, STANDARD, false | 0 | dolna granica odrzucona jako niepoprawna |
| 1000000, STANDARD, false | 999500 | górna granica odrzucona jako niepoprawna |
| 1000000, SILVER, false | 899500 | górna granica odrzucona jako niepoprawna |
| 1000000, GOLD, false | 799500 | górna granica odrzucona jako niepoprawna |
| -1, STANDARD, false | IllegalArgumentException | brak walidacji dolnej granicy |
| -1, GOLD, true | IllegalArgumentException | abonent pominięty w walidacji |
| 1000001, STANDARD, false | IllegalArgumentException | brak walidacji górnej granicy |
| 1000001, SILVER, true | IllegalArgumentException | abonent pominięty w walidacji |
| 1000, STANDARD, true | 0 | abonent płaci cenę zamiast 0 |
| 1000, SILVER, true | 0 | abonent płaci cenę zamiast 0 |
| 1000, GOLD, true | 0 | abonent płaci cenę zamiast 0 |
| 5000, GOLD, true | 0 | abonent płaci cenę zamiast 0 |

## Naprawa błędu

- Reguła naruszona przez kod: próg 5000 groszy jest traktowany jako wyłączny
  (`>` zamiast `>=`). Specyfikacja mówi „co najmniej równa 5000", więc cena
  bazowa dokładnie 5000 groszy powinna już skutkować odjęciem 500 groszy.
  Warunek progu porównuje poprawną cenę (bazową, nie po rabacie) — błąd
  dotyczy wyłącznie operatora porównania.
- Test, który był czerwony przed poprawką:
  `silverCustomerPaysDiscountedPriceAndThresholdUsesBasePrice`, wariant
  „cena bazowa = 5000, oczekiwana = 4000".
- Wynik oczekiwany i otrzymany przed poprawką: oczekiwane 4000, otrzymane 4500.
  Ten sam błąd ujawniły warianty GOLD (oczekiwane 3500, otrzymane 4000)
  i STANDARD (oczekiwane 4500, otrzymane 5000).
- Po poprawce: Tests run: 24, Failures: 0.


## Przegląd propozycji testów

| Propozycja | Oczekiwany wynik ze specyfikacji | Decyzja i uzasadnienie |
| --- | --- | --- |
| 4999 / 5000 / 5001 dla każdego poziomu | patrz tabela wyżej | przyjmuję — trzy ceny wokół progu to jedyny sposób na sprawdzenie, czy próg liczy się od ceny bazowej |
| 101, SILVER i 101, GOLD | 90 i 80 | przyjmuję — dane dają ułamek grosza, wykrywają zaokrąglenie w górę |
| 1000 dla trzech poziomów z abonentem | 0 | przyjmuję — abonent płaci 0 niezależnie od poziomu |
| -1 i 1000001 dla abonenta | IllegalArgumentException | przyjmuję — abonament nie zwalnia z walidacji |
| 0 i 1000000 | 0 i 999500 | przyjmuję — granice przedziału są dozwolone |
| `silverAtThreshold`: 5000, SILVER, false | 4000 (propozycja podaje 4500) | poprawić — wartość oczekiwana w propozycji jest błędna i utrwaliłaby błąd progu; przypadek po korekcie jest już pokryty wariantem „5000, 4000" w `silverCustomerPaysDiscountedPriceAndThresholdUsesBasePrice` |
| `goldGetsDiscount`: 6000, GOLD, false | 4300 | poprawić — `assertTrue(result < 6000)` przepuściłaby każdą cenę poniżej 6000, np. 5999 (brak rabatu), 5400 (rabat 10% zamiast 20%) lub 4800 (brak odjęcia 500); po zamianie na `assertEquals` duplikuje `percentageDiscountIsRoundedDownToWholeGrosz` |
| `subscriberPaysNothing`: 6000, GOLD, true | 0 | pominąć — równoważny wariant „5000, GOLD" istnieje w `subscriberPaysNothingRegardlessOfLevel`; przy abonamencie kwota bazowa nie wpływa na wynik |

- Błędna cena, którą przepuściłaby słaba asercja: 1000 zamiast 900 dla SILVER
  bez abonamentu — oba wyniki są nieujemne.
- Dodany przypadek lub istniejące testy sprawdzające te same zachowania:
  `finalPriceIsNeverNegative` zostaje jako test graniczny, ale nie zastępuje
  porównania kwot.
- Błędna cena, którą przepuściłaby słaba asercja: 5999 dla 6000 GOLD bez
    abonamentu — mniejsza od ceny bazowej, więc `assertTrue(result < 6000)`
    jest zielona, choć rabat w ogóle nie został naliczony.
- Przypadek przeniesiony do własnych testów: `"6000, GOLD, 4300"` dopisany
  do `@CsvSource` w `percentageDiscountIsRoundedDownToWholeGrosz`.

## Mockito

- Co daje `verify` ponad asercję wyniku: asercja mówi, jaki wynik zwróciła
  usługa, ale nie mówi, skąd go wzięła. `verify(catalog).findPrice("book-42")`
  potwierdza, że usługa rzeczywiście odpytała katalog o właściwy identyfikator
  dokładnie raz — wyłapie więc implementację, która ignoruje katalog
  i zwraca zaszyte na sztywno 4900, albo pyta o inny identyfikator.
  W scenariuszu błędnej ceny `verify` dowodzi, że abonament nie pomija
  pobrania i walidacji ceny.
- Czego te testy nie dowodzą o prawdziwym katalogu: mock zwraca dokładnie to,
  co mu kazano. Testy nie sprawdzają, czy prawdziwy katalog zwraca ceny
  w groszach, czy identyfikator `book-42` istnieje, czy baza odpowiada
  w rozsądnym czasie ani czy nie zwraca `null` zamiast wyjątku.
- Propozycja testu integracyjnego: jeden test uderzający w prawdziwy katalog
  (lub kontener z bazą testową) z realnym audiobookiem o znanej cenie bazowej,
  np. `quote("book-42", SILVER, false)`, sprawdzający end-to-end, że kwota
  zwrócona przez usługę zgadza się z ceną zapisaną w bazie po zastosowaniu
  reguł. Taki test wyłapałby niezgodność jednostek (złote vs grosze)
  i brakujący rekord, czego mock nie jest w stanie pokazać.
