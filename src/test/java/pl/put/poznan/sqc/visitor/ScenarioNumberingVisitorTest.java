package pl.put.poznan.sqc.visitor;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Testy jednostkowe dla klasy ScenarioNumberingVisitor.
 */
public class ScenarioNumberingVisitorTest {

    /**
     * Sprawdza numerowanie prostego scenariusza bez pod-scenariuszy.
     */
    @Test
    public void formatsFlatScenarioWithHeader() {
        Scenario scenario = new Scenario(
                "Dodanie książki",
                Collections.singletonList("Bibliotekarz"),
                "System",
                Arrays.asList(
                        new Step("Bibliotekarz wybiera opcję dodania", Collections.emptyList()),
                        new Step("System wyświetla formularz", Collections.emptyList())
                )
        );

        ScenarioNumberingVisitor visitor = new ScenarioNumberingVisitor();
        scenario.accept(visitor);

        String expected = "Tytuł: Dodanie książki\n"
                + "Aktorzy: Bibliotekarz\n"
                + "Aktor systemowy: System\n"
                + "\n"
                + "1. Bibliotekarz wybiera opcję dodania\n"
                + "2. System wyświetla formularz\n";

        assertEquals(expected, visitor.getFormattedScenario());
    }

    /**
     * Sprawdza wielopoziomową numerację zagnieżdżonych pod-scenariuszy (np. 1., 1.1., 1.1.1.).
     */
    @Test
    public void formatsMultiLevelNestedScenario() {
        Scenario level3 = new Scenario(
                null,
                Collections.emptyList(),
                null,
                Collections.singletonList(
                        new Step("System zapisuje błąd w logach", Collections.emptyList())
                )
        );

        Scenario level2 = new Scenario(
                null,
                Collections.emptyList(),
                null,
                Arrays.asList(
                        new Step("IF: Dane są niepoprawne", Collections.singletonList(level3)),
                        new Step("System wyświetla komunikat", Collections.emptyList())
                )
        );

        Scenario root = new Scenario(
                "Walidacja",
                Collections.singletonList("Użytkownik"),
                "System",
                Arrays.asList(
                        new Step("Użytkownik wysyła formularz", Collections.singletonList(level2)),
                        new Step("System kończy proces", Collections.emptyList())
                )
        );

        ScenarioNumberingVisitor visitor = new ScenarioNumberingVisitor();
        root.accept(visitor);

        String expected = "Tytuł: Walidacja\n"
                + "Aktorzy: Użytkownik\n"
                + "Aktor systemowy: System\n"
                + "\n"
                + "1. Użytkownik wysyła formularz\n"
                + "    1.1. IF: Dane są niepoprawne\n"
                + "        1.1.1. System zapisuje błąd w logach\n"
                + "    1.2. System wyświetla komunikat\n"
                + "2. System kończy proces\n";

        assertEquals(expected, visitor.getFormattedScenario());
    }
}