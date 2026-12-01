package pl.put.poznan.sqc.visitor;

import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.List;

/**
 * Wizytator generujący tekstową reprezentację scenariusza
 * z nagłówkiem, listą aktorów oraz hierarchiczną numeracją kroków
 * i pod-scenariuszy (np. 1., 2., 2.1., 2.1.1.).
 */
public class ScenarioNumberingVisitor implements ScenarioVisitor {

    private final StringBuilder result = new StringBuilder();
    private boolean isRootScenario = true;
    private String currentPrefix = "";
    private int currentDepth = 0;

    /**
     * Formatuje nagłówek głównego scenariusza (tytuł, aktorzy, aktor systemowy)
     * oraz rekurencyjnie numeruje wszystkie jego kroki.
     *
     * @param scenario scenariusz do sformatowania
     */
    @Override
    public void visit(Scenario scenario) {
        if (scenario == null) {
            return;
        }

        if (isRootScenario) {
            isRootScenario = false;
            appendHeader(scenario);
        }

        List<Step> steps = scenario.getSteps();
        String savedPrefix = currentPrefix;

        for (int i = 0; i < steps.size(); i++) {
            int stepNumber = i + 1;
            if (savedPrefix.isEmpty()) {
                currentPrefix = stepNumber + ".";
            } else {
                currentPrefix = savedPrefix + stepNumber + ".";
            }

            steps.get(i).accept(this);
        }

        currentPrefix = savedPrefix;
    }

    /**
     * Dopisuje pojedynczy krok z odpowiednim wcięciem i numerem,
     * a następnie rekurencyjnie przetwarza jego pod-scenariusze.
     *
     * @param step aktualnie przetwarzany krok
     */
    @Override
    public void visit(Step step) {
        if (step == null) {
            return;
        }

        appendIndentation(currentDepth);
        result.append(currentPrefix).append(" ");
        if (step.getText() != null) {
            result.append(step.getText());
        }
        result.append("\n");

        List<Scenario> subScenarios = step.getSubScenarios();
        if (subScenarios != null && !subScenarios.isEmpty()) {
            currentDepth++;
            for (Scenario subScenario : subScenarios) {
                subScenario.accept(this);
            }
            currentDepth--;
        }
    }

    /**
     * Dopisuje nagłówek scenariusza (tytuł, aktorów i aktora systemowego).
     *
     * @param scenario główny scenariusz
     */
    private void appendHeader(Scenario scenario) {
        if (scenario.getTitle() != null && !scenario.getTitle().isEmpty()) {
            result.append("Tytuł: ").append(scenario.getTitle()).append("\n");
        }
        if (scenario.getActors() != null && !scenario.getActors().isEmpty()) {
            result.append("Aktorzy: ").append(String.join(", ", scenario.getActors())).append("\n");
        }
        if (scenario.getSystemActor() != null && !scenario.getSystemActor().isEmpty()) {
            result.append("Aktor systemowy: ").append(scenario.getSystemActor()).append("\n");
        }
        result.append("\n");
    }

    /**
     * Dopisuje wcięcie odpowiadające aktualnemu poziomowi zagnieżdżenia.
     *
     * @param depth poziom zagnieżdżenia (0 dla kroków głównych)
     */
    private void appendIndentation(int depth) {
        for (int i = 0; i < depth; i++) {
            result.append("    ");
        }
    }

    /**
     * Zwraca wygenerowany tekst scenariusza z hierarchiczną numeracją.
     *
     * @return sformatowany tekst scenariusza
     */
    public String getFormattedScenario() {
        return result.toString();
    }
}