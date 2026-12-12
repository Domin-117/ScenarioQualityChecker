package pl.put.poznan.sqc.visitor;

import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Wizytator odpowiedzialny za wyszukiwanie kroków scenariusza,
 * które nie rozpoczynają się od nazwy prawidłowego aktora
 * (ze zbioru aktorów scenariusza lub aktora systemowego).
 * Przed weryfikacją pomija początkowe słowa kluczowe IF, ELSE oraz FOR EACH.
 */
public class ActorVerificationVisitor implements ScenarioVisitor {

    /** Zbiór prawidłowych nazw aktorów (zewnętrznych oraz aktora systemowego). */
    private final Set<String> validActors = new HashSet<>();
    /** Lista kroków, które nie rozpoczynają się od prawidłowego aktora. */
    private final List<String> invalidSteps = new ArrayList<>();

    /**
     * Zbiera zdefiniowanych aktorów scenariusza (w tym aktora systemowego)
     * i przechodzi przez wszystkie jego kroki.
     *
     * @param scenario scenariusz do przeanalizowania
     */
    @Override
    public void visit(Scenario scenario) {
        if (scenario == null) {
            return;
        }

        if (scenario.getActors() != null) {
            for (String actor : scenario.getActors()) {
                if (actor != null && !actor.trim().isEmpty()) {
                    validActors.add(actor.trim());
                }
            }
        }

        if (scenario.getSystemActor() != null && !scenario.getSystemActor().trim().isEmpty()) {
            validActors.add(scenario.getSystemActor().trim());
        }

        for (Step step : scenario.getSteps()) {
            step.accept(this);
        }
    }

    /**
     * Weryfikuje, czy krok rozpoczyna się od prawidłowego aktora
     * po pominięciu ewentualnych początkowych słów kluczowych,
     * a następnie analizuje pod-scenariusze.
     *
     * @param step aktualnie analizowany krok
     */
    @Override
    public void visit(Step step) {
        if (step == null) {
            return;
        }

        String text = step.getText();
        if (text == null || text.trim().isEmpty()) {
            invalidSteps.add(text == null ? "" : text);
        } else {
            String cleanedText = removeLeadingKeyword(text.trim());
            if (!startsWithValidActor(cleanedText)) {
                invalidSteps.add(text);
            }
        }

        for (Scenario subScenario : step.getSubScenarios()) {
            subScenario.accept(this);
        }
    }

    /**
     * Usuwa początkowe słowo kluczowe (IF, ELSE, FOR EACH) wraz z opcjonalnym dwukropkiem
     * oraz białymi znakami bezpośrednio po nim.
     *
     * @param text treść kroku
     * @return treść kroku bez początkowego słowa kluczowego
     */
    private String removeLeadingKeyword(String text) {
        String result = text;
        while (true) {
            String next = result.replaceFirst("^(IF|ELSE|FOR EACH)(:|\\s|$)\\s*", "").trim();
            if (next.equals(result)) {
                return result;
            }
            result = next;
        }
    }

    /**
     * Sprawdza, czy podany tekst rozpoczyna się od nazwy jednego z prawidłowych aktorów.
     *
     * @param text oczyszczona treść kroku
     * @return true, jeśli krok zaczyna się od prawidłowego aktora; false w przeciwnym razie
     */
    private boolean startsWithValidActor(String text) {
        for (String actor : validActors) {
            if (text.startsWith(actor)) {
                if (text.length() == actor.length()) {
                    return true;
                }
                char nextChar = text.charAt(actor.length());
                if (Character.isWhitespace(nextChar) || nextChar == ':' || nextChar == ',') {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Zwraca listę kroków, które nie rozpoczynają się od prawidłowego aktora.
     *
     * @return lista treści błędnych kroków (pusta lista dla poprawnego scenariusza)
     */
    public List<String> getInvalidSteps() {
        return invalidSteps;
    }
}