package pl.put.poznan.sqc.visitor;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testy jednostkowe dla klasy ActorVerificationVisitor.
 */
public class ActorVerificationVisitorTest {

    /**
     * Sprawdza, czy poprawny scenariusz zwraca pustą listę błędnych kroków.
     */
    @Test
    public void validScenarioReturnsEmptyList() {
        Scenario scenario = new Scenario(
                "Logowanie",
                Arrays.asList("Użytkownik", "Administrator"),
                "System",
                Arrays.asList(
                        new Step("Użytkownik otwiera stronę logowania", Collections.emptyList()),
                        new Step("System wyświetla formularz", Collections.emptyList()),
                        new Step("Administrator sprawdza logi", Collections.emptyList())
                )
        );

        ActorVerificationVisitor visitor = new ActorVerificationVisitor();
        scenario.accept(visitor);

        assertTrue(visitor.getInvalidSteps().isEmpty());
    }

    /**
     * Sprawdza pomijanie słów kluczowych IF, ELSE i FOR EACH przed weryfikacją aktora.
     */
    @Test
    public void ignoresLeadingKeywordsBeforeActor() {
        Scenario scenario = new Scenario(
                "Zakupy",
                Collections.singletonList("Klient"),
                "System",
                Arrays.asList(
                        new Step("IF: Klient ma kartę stałego klienta", Collections.emptyList()),
                        new Step("ELSE: System nalicza standardową cenę", Collections.emptyList()),
                        new Step("FOR EACH: System sprawdza dostępność produktu", Collections.emptyList()),
                        new Step("IF: Produkt jest niedostępny", Collections.emptyList())
                )
        );

        ActorVerificationVisitor visitor = new ActorVerificationVisitor();
        scenario.accept(visitor);

        List<String> invalid = visitor.getInvalidSteps();
        assertEquals(1, invalid.size());
        assertEquals("IF: Produkt jest niedostępny", invalid.get(0));
    }

    /**
     * Sprawdza wykrywanie błędnych kroków w zagnieżdżonych pod-scenariuszach.
     */
    @Test
    public void detectsInvalidStepsInSubScenarios() {
        Scenario subScenario = new Scenario(
                "Pod-scenariusz",
                Collections.emptyList(),
                null,
                Arrays.asList(
                        new Step("System wysyła potwierdzenie", Collections.emptyList()),
                        new Step("Wysłanie wiadomości e-mail", Collections.emptyList())
                )
        );

        Scenario scenario = new Scenario(
                "Rejestracja",
                Collections.singletonList("Bibliotekarz"),
                "System",
                Arrays.asList(
                        new Step("Bibliotekarz dodaje czytelnika", Collections.singletonList(subScenario)),
                        new Step("Sprawdzenie danych w bazie", Collections.emptyList())
                )
        );

        ActorVerificationVisitor visitor = new ActorVerificationVisitor();
        scenario.accept(visitor);

        List<String> invalid = visitor.getInvalidSteps();
        assertEquals(2, invalid.size());
        assertEquals("Wysłanie wiadomości e-mail", invalid.get(0));
        assertEquals("Sprawdzenie danych w bazie", invalid.get(1));
    }
}