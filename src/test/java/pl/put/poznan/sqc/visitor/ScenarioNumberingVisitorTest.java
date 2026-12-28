package pl.put.poznan.sqc.visitor;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class ScenarioNumberingVisitorTest {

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

    @Test
    public void shouldReadHeaderAndStepsFromMocksDuringNumbering() {
        Scenario mockScenario = mock(Scenario.class);
        Step mockStep = mock(Step.class);

        when(mockScenario.getTitle()).thenReturn("Dodanie książki");
        when(mockScenario.getActors()).thenReturn(Collections.singletonList("Bibliotekarz"));
        when(mockScenario.getSystemActor()).thenReturn("System");
        when(mockScenario.getSteps()).thenReturn(Collections.singletonList(mockStep));
        when(mockStep.getText()).thenReturn("Bibliotekarz wybiera opcję dodania");
        when(mockStep.getSubScenarios()).thenReturn(Collections.emptyList());

        ScenarioNumberingVisitor visitor = new ScenarioNumberingVisitor();
        doCallRealMethod().when(mockStep).accept(visitor);

        visitor.visit(mockScenario);

        verify(mockScenario, atLeastOnce()).getTitle();
        verify(mockScenario, atLeastOnce()).getActors();
        verify(mockScenario, atLeastOnce()).getSystemActor();
        verify(mockScenario).getSteps();
        verify(mockStep).accept(visitor);
        verify(mockStep, times(2)).getText();
        verify(mockStep).getSubScenarios();
    }

    @Test
    public void shouldTraverseSubScenarioMocksDuringNumbering() {
        Scenario root = mock(Scenario.class);
        Step rootStep = mock(Step.class);
        Scenario subScenario = mock(Scenario.class);
        Step subStep = mock(Step.class);

        when(root.getTitle()).thenReturn("Test");
        when(root.getActors()).thenReturn(Collections.emptyList());
        when(root.getSystemActor()).thenReturn("System");
        when(root.getSteps()).thenReturn(Collections.singletonList(rootStep));

        when(rootStep.getText()).thenReturn("IF: warunek");
        when(rootStep.getSubScenarios()).thenReturn(Collections.singletonList(subScenario));

        when(subScenario.getSteps()).thenReturn(Collections.singletonList(subStep));
        when(subStep.getText()).thenReturn("System reaguje");
        when(subStep.getSubScenarios()).thenReturn(Collections.emptyList());

        ScenarioNumberingVisitor visitor = new ScenarioNumberingVisitor();
        doCallRealMethod().when(rootStep).accept(visitor);
        doCallRealMethod().when(subScenario).accept(visitor);
        doCallRealMethod().when(subStep).accept(visitor);

        visitor.visit(root);

        verify(rootStep).getSubScenarios();
        verify(subScenario).accept(visitor);
        verify(subScenario).getSteps();
        verify(subStep, times(2)).getText();
    }
}