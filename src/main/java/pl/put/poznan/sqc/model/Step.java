package pl.put.poznan.sqc.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import pl.put.poznan.sqc.visitor.ScenarioVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * Reprezentuje pojedynczy krok scenariusza oraz ewentualne zagnieżdżone pod-scenariusze.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Step {
    /** Treść pojedynczego kroku scenariusza. */
    private String text;
    /** Lista zagnieżdżonych pod-scenariuszy przypisanych do tego kroku. */
    private List<Scenario> subScenarios = new ArrayList<>();

    /**
     * Tworzy pusty obiekt kroku (wymagany m.in. do deserializacji JSON).
     */
    public Step() {
    }

    /**
     * Tworzy obiekt kroku z podaną treścią oraz listą pod-scenariuszy.
     *
     * @param text treść kroku
     * @param subScenarios lista pod-scenariuszy powiązanych z krokiem
     */
    public Step(String text, List<Scenario> subScenarios) {
        this.text = text;
        setSubScenarios(subScenarios);
    }

    /**
     * Akceptuje wizytatora analizującego krok oraz jego pod-scenariusze (wzorzec Wizytator).
     *
     * @param visitor wizytator wykonujący operację na kroku
     */
    public void accept(ScenarioVisitor visitor) {
        visitor.visit(this);
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<Scenario> getSubScenarios() {
        return subScenarios;
    }

    public void setSubScenarios(List<Scenario> subScenarios) {
        this.subScenarios = (subScenarios != null) ? subScenarios : new ArrayList<>();
    }
}