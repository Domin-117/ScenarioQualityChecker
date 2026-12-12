
package pl.put.poznan.sqc.visitor;

import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

/**
 * Klasa odpowiedzialna za liczenie kroków scenariusza
 * rozpoczynających się od IF, ELSE lub FOR EACH.
 */

public class KeywordCountVisitor implements ScenarioVisitor {

    /** Licznik kroków rozpoczynających się od słów kluczowych (IF, ELSE, FOR EACH). */
    private int keywordCount = 0;

    /**
     * Przechodzi przez wszystkie kroki danego scenariusza.
     * @param scenario scenariusz do przeanalizowania
     */

    @Override
    public void visit(Scenario scenario) {
        if (scenario == null || scenario.getSteps() == null) {
            return;
        }
        for (Step step : scenario.getSteps()) {
            if (step != null) {
                step.accept(this);
            }
        }
    }

    /**
     * Sprawdza, czy krok zaczyna się od słowa kluczowego,
     * zwiększa licznik i analizuje podscenariusze.
     * @param step aktualnie analizowany krok
     */

    @Override
    public void visit(Step step) {
        if (step == null) {
            return;
        }
        String text = step.getText();

        if (text != null) {
            text = text.trim();

            if (text.matches("(?s)^(IF|ELSE|FOR EACH)(:|\\s|$).*")) {
                keywordCount++;
            }
        }

        if (step.getSubScenarios() != null) {
            for (Scenario subScenario : step.getSubScenarios()) {
                if (subScenario != null) {
                    subScenario.accept(this);
                }
            }
        }
    }

    /**
     * Zwraca liczbę kroków rozpoczynających się od słów kluczowych.
     * @return liczba znalezionych kroków
     */

    public int getKeywordCount() {
        return keywordCount;
    }
}
