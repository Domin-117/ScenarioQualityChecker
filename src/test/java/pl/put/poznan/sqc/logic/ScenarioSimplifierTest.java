package pl.put.poznan.sqc.logic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class ScenarioSimplifierTest {

    private ScenarioSimplifier simplifier;
    private Scenario sampleScenario;

    @BeforeEach
    void setup() {
        simplifier = new ScenarioSimplifier();

        Step level3Step = new Step("Krok poziomu 3", List.of());
        Scenario level3Scenario = new Scenario("Podscenariusz 2", List.of(), "System", List.of(level3Step));

        Step level2Step = new Step("Krok poziomu 2", List.of(level3Scenario));
        Scenario level2Scenario = new Scenario("Podscenariusz 1", List.of(), "System", List.of(level2Step));

        Step rootStep1 = new Step("Krok główny 1", List.of());
        Step rootStep2 = new Step("Krok główny 2", List.of(level2Scenario));
        sampleScenario = new Scenario(
                "Logowanie",
                List.of("Użytkownik"),
                "System",
                List.of(rootStep1, rootStep2)
        );
    }

    @Test
    void shouldKeepOnlyMainStepsWhenLevelIsOne() {
        Scenario result = simplifier.simplify(sampleScenario, 1);

        assertEquals(2, result.getSteps().size());
        assertTrue(result.getSteps().get(1).getSubScenarios().isEmpty());
    }

    @Test
    void shouldKeepFirstNestedLevelWhenLevelIsTwo() {
        Scenario result = simplifier.simplify(sampleScenario, 2);

        List<Scenario> level2 = result.getSteps().get(1).getSubScenarios();
        assertEquals(1, level2.size());
        assertTrue(level2.get(0).getSteps().get(0).getSubScenarios().isEmpty());
    }

    @Test
    void shouldReturnFullTreeWhenLevelExceedsTreeDepth() {
        Scenario result = simplifier.simplify(sampleScenario, 10);

        Scenario level2 = result.getSteps().get(1).getSubScenarios().get(0);
        Scenario level3 = level2.getSteps().get(0).getSubScenarios().get(0);
        assertEquals("Podscenariusz 2", level3.getTitle());
    }

    @Test
    void shouldReadFieldsFromMockWithoutTraversingSubScenariosWhenLevelIsOne() {
        Scenario mockScenario = mock(Scenario.class);
        Step mockStep = mock(Step.class);

        when(mockScenario.getTitle()).thenReturn("Logowanie");
        when(mockScenario.getActors()).thenReturn(Collections.singletonList("Użytkownik"));
        when(mockScenario.getSystemActor()).thenReturn("System");
        when(mockScenario.getSteps()).thenReturn(Collections.singletonList(mockStep));
        when(mockStep.getText()).thenReturn("Krok główny");

        Scenario result = simplifier.simplify(mockScenario, 1);

        assertEquals("Logowanie", result.getTitle());
        verify(mockScenario).getTitle();
        verify(mockScenario, atLeastOnce()).getActors();
        verify(mockScenario).getSystemActor();
        verify(mockScenario, atLeastOnce()).getSteps();
        verify(mockStep).getText();
        verify(mockStep, never()).getSubScenarios();
    }

    @Test
    void shouldReadSubScenariosFromMockWhenLevelIsTwo() {
        Scenario root = mock(Scenario.class);
        Step rootStep = mock(Step.class);
        Scenario sub = mock(Scenario.class);
        Step subStep = mock(Step.class);

        when(root.getTitle()).thenReturn("Root");
        when(root.getActors()).thenReturn(Collections.singletonList("Bibliotekarz"));
        when(root.getSystemActor()).thenReturn("System");
        when(root.getSteps()).thenReturn(Collections.singletonList(rootStep));

        when(rootStep.getText()).thenReturn("Krok 1");
        when(rootStep.getSubScenarios()).thenReturn(Collections.singletonList(sub));

        when(sub.getTitle()).thenReturn("Sub");
        when(sub.getActors()).thenReturn(Collections.emptyList());
        when(sub.getSystemActor()).thenReturn("System");
        when(sub.getSteps()).thenReturn(Collections.singletonList(subStep));
        when(subStep.getText()).thenReturn("Podkrok 1");

        Scenario result = simplifier.simplify(root, 2);

        assertEquals(1, result.getSteps().get(0).getSubScenarios().size());
        verify(rootStep, atLeastOnce()).getSubScenarios();
        verify(sub).getTitle();
        verify(subStep).getText();
        verify(subStep, never()).getSubScenarios();
    }
}