package pl.put.poznan.sqc.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import pl.put.poznan.sqc.visitor.ScenarioVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * Reprezentuje scenariusz lub pod-scenariusz wraz z nagłówkiem i listą kroków.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Scenario {
    /** Tytuł scenariusza. */
    private String title;
    /** Lista aktorów zewnętrznych biorących udział w scenariuszu. */
    private List<String> actors = new ArrayList<>();
    /** Nazwa aktora systemowego. */
    private String systemActor;
    /** Lista kroków składających się na scenariusz. */
    private List<Step> steps = new ArrayList<>();

    /**
     * Tworzy pusty obiekt scenariusza (wymagany m.in. do deserializacji JSON).
     */
    public Scenario() {
    }

    /**
     * Tworzy obiekt scenariusza z podanym nagłówkiem oraz listą kroków.
     *
     * @param title tytuł scenariusza
     * @param actors lista aktorów zewnętrznych
     * @param systemActor nazwa aktora systemowego
     * @param steps lista kroków scenariusza
     */
    public Scenario(String title, List<String> actors, String systemActor, List<Step> steps) {
        this.title = title;
        setActors(actors);
        this.systemActor = systemActor;
        setSteps(steps);
    }

    /**
     * Akceptuje wizytatora analizującego strukturę scenariusza (wzorzec Wizytator).
     *
     * @param visitor wizytator wykonujący operację na scenariuszu
     */
    public void accept(ScenarioVisitor visitor) {
        visitor.visit(this);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getActors() {
        return actors;
    }

    public void setActors(List<String> actors) {
        this.actors = (actors != null) ? actors : new ArrayList<>();
    }

    public String getSystemActor() {
        return systemActor;
    }

    public void setSystemActor(String systemActor) {
        this.systemActor = systemActor;
    }

    public List<Step> getSteps() {
        return steps;
    }

    public void setSteps(List<Step> steps) {
        this.steps = (steps != null) ? steps : new ArrayList<>();
    }
}