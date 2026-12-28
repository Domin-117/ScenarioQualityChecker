package pl.put.poznan.sqc.visitor;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class ActorVerificationVisitorTest {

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

    @Test
    public void shouldReadActorsAndStepsFromMocksDuringVerification() {
        Scenario mockScenario = mock(Scenario.class);
        Step mockStep = mock(Step.class);

        when(mockScenario.getActors()).thenReturn(Collections.singletonList("Bibliotekarz"));
        when(mockScenario.getSystemActor()).thenReturn("System");
        when(mockScenario.getSteps()).thenReturn(Collections.singletonList(mockStep));
        when(mockStep.getText()).thenReturn("Wyświetla się formularz");
        when(mockStep.getSubScenarios()).thenReturn(Collections.emptyList());

        ActorVerificationVisitor visitor = new ActorVerificationVisitor();
        doCallRealMethod().when(mockStep).accept(visitor);

        visitor.visit(mockScenario);

        assertEquals(1, visitor.getInvalidSteps().size());
        verify(mockScenario, atLeastOnce()).getActors();
        verify(mockScenario, atLeastOnce()).getSystemActor();
        verify(mockScenario).getSteps();
        verify(mockStep).accept(visitor);
        verify(mockStep).getText();
        verify(mockStep).getSubScenarios();
    }

    @Test
    public void shouldVerifyNestedSubScenarioUsingMocks() {
        Scenario root = mock(Scenario.class);
        Step rootStep = mock(Step.class);
        Scenario sub = mock(Scenario.class);
        Step subStep = mock(Step.class);

        when(root.getActors()).thenReturn(Collections.singletonList("Bibliotekarz"));
        when(root.getSystemActor()).thenReturn("System");
        when(root.getSteps()).thenReturn(Collections.singletonList(rootStep));

        when(rootStep.getText()).thenReturn("IF: Bibliotekarz dodaje");
        when(rootStep.getSubScenarios()).thenReturn(Collections.singletonList(sub));

        when(sub.getActors()).thenReturn(Collections.emptyList());
        when(sub.getSystemActor()).thenReturn(null);
        when(sub.getSteps()).thenReturn(Collections.singletonList(subStep));
        when(subStep.getText()).thenReturn("System zapisuje");
        when(subStep.getSubScenarios()).thenReturn(Collections.emptyList());

        ActorVerificationVisitor visitor = new ActorVerificationVisitor();
        doCallRealMethod().when(rootStep).accept(visitor);
        doCallRealMethod().when(sub).accept(visitor);
        doCallRealMethod().when(subStep).accept(visitor);

        visitor.visit(root);

        assertTrue(visitor.getInvalidSteps().isEmpty());
        verify(rootStep).getSubScenarios();
        verify(sub).accept(visitor);
        verify(sub).getSteps();
        verify(subStep).getText();
    }
}