# Retrospektywa Sprintu 1 – Scenario Quality Checker

## Co zrobiliśmy?

W pierwszym sprincie przygotowaliśmy we czwórkę aplikację do analizy scenariuszy. Zrealizowaliśmy sześć zadań z Product Backlogu o łącznej wartości 6,5 BV.

- Przygotowaliśmy wspólny model scenariusza i jego kroków. Aplikacja przyjmuje scenariusze w formacie JSON przez REST API i sprawdza poprawność danych ([#1](https://github.com/Domin-117/ScenarioQualityChecker/issues/1)).
- Aplikacja liczy wszystkie kroki, również te w podscenariuszach. Osobno liczy kroki zaczynające się od `IF`, `ELSE` lub `FOR EACH` ([#5](https://github.com/Domin-117/ScenarioQualityChecker/issues/5), [#6](https://github.com/Domin-117/ScenarioQualityChecker/issues/6)).
- Aplikacja wskazuje kroki, które po pominięciu słów kluczowych nie zaczynają się od nazwy aktora ze scenariusza. Potrafi też ponumerować kroki i podkroki, np. `1.`, `1.1.`, `1.2.` ([#7](https://github.com/Domin-117/ScenarioQualityChecker/issues/7), [#8](https://github.com/Domin-117/ScenarioQualityChecker/issues/8)).
- Umożliwiliśmy skracanie scenariusza do wybranego poziomu. Dzięki temu można wyświetlić np. same główne kroki ([#41](https://github.com/Domin-117/ScenarioQualityChecker/issues/41)).

Zadania zapisywaliśmy w GitHub Issues. Przygotowaliśmy też testy i dokumentację Javadoc. Do zapisywania informacji o działaniu aplikacji użyliśmy biblioteki SLF4J.

Pod koniec sprintu dodaliśmy do repozytorium [diagram klas UML](https://github.com/Domin-117/ScenarioQualityChecker/blob/main/diagram_uml.png). Widać na nim, że scenariusz (`Scenario`) składa się z kroków (`Step`), a każdy krok może zawierać kolejne podscenariusze. W naszym przykładzie z biblioteką dodanie egzemplarza to jeden krok. Można go rozbić na mniejsze czynności, np. wpisanie danych i ich zatwierdzenie. Diagram pokazuje też, które klasy odpowiadają za liczenie kroków, ich numerowanie i sprawdzanie aktorów.

## Co się sprawdziło?

- **Podział pracy.** Każdy odpowiadał za swoją część aplikacji, od napisania kodu po sprawdzenie wyniku. Dzięki temu mogliśmy pracować równolegle.
- **Wspólny model danych.** Wszyscy korzystaliśmy z tych samych klas `Scenario` i `Step`. Dzięki wzorcowi Visitor jedna osoba mogła pracować nad liczeniem kroków, a druga nad ich numerowaniem. Obie funkcje korzystały z tych samych danych.
- **Przegląd zmian i automatyczne testy.** Pracowaliśmy na osobnych gałęziach i sprawdzaliśmy nawzajem swój kod. Testy uruchamiały się automatycznie w GitHub Actions. [15 grudnia](https://github.com/Domin-117/ScenarioQualityChecker/actions/runs/49645466747) wszystkie 28 testów zakończyło się sukcesem. Maven utworzył też plik JAR z aplikacją i paczkę z dokumentacją.

## Co możemy poprawić?

- **Szybszy start pracy.** W pierwszym sprincie część z nas czekała na wspólny model scenariusza. W tym czasie mogliśmy już przygotować przykładowe dane i rozpisać, jakie wyniki powinna zwrócić aplikacja.
- **Porządek w zadaniach.** Na GitHubie kilka zgłoszeń dotyczyło tej samej rzeczy, np. konfiguracji GitHub Actions ([#38](https://github.com/Domin-117/ScenarioQualityChecker/issues/38), [#39](https://github.com/Domin-117/ScenarioQualityChecker/issues/39), [#40](https://github.com/Domin-117/ScenarioQualityChecker/issues/40)). W części zamkniętych zadań nie zaznaczyliśmy też, które kryteria sprawdziliśmy.

## Co zmienimy w drugim sprincie?

- Od razu zaczniemy pracę nad interfejsem graficznym (GUI). Równolegle przygotujemy formularz do wpisywania scenariusza, widok wyników i przykłady do testów.
- Połączymy GUI z działającym REST API. Na przykładzie dodawania książki sprawdzimy, czy po wpisaniu scenariusza w formularzu na ekranie pojawiają się poprawne wyniki.
- W README dopiszemy, z których adresów korzysta GUI i jak odczytać wyniki. Na przykład liczba kroków ze słowami kluczowymi jest dostępna pod dwoma adresami. Dla `/api/scenarios/count-keywords` wynik znajdziemy w polu `keywordCount`, a dla `/api/scenarios/steps/keywords` w polu `keywordStepCount`. Oba adresy zostawiamy.
- Przed dodaniem zadania na GitHubie sprawdzimy, czy już jest na liście. Przy zamykaniu zadania zaznaczymy sprawdzone kryteria.
