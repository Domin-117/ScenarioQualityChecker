package pl.put.poznan.sqc.visitor;

import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

/**
 * Interfejs wzorca Wizytator do analizy struktury scenariusza i jego kroków.
 */
public interface ScenarioVisitor {
    /**
     * Odwiedza obiekt scenariusza (lub pod-scenariusza).
     *
     * @param scenario analizowany scenariusz
     */
    void visit(Scenario scenario);

    /**
     * Odwiedza pojedynczy krok scenariusza.
     *
     * @param step analizowany krok
     */
    void visit(Step step);
}