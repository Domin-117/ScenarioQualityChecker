package pl.put.poznan.sqc.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;
import pl.put.poznan.sqc.visitor.KeywordCountVisitor;
import pl.put.poznan.sqc.visitor.StepCountVisitor;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Kontroler REST udostępniający punkty końcowe do walidacji scenariuszy
 * oraz analizy ich kroków w formacie JSON.
 */
@RestController
@RequestMapping("/api/scenarios")
public class ScenarioController {

    /** Logger SLF4J rejestrujący przebieg obsługi żądań kontrolera. */
    private static final Logger logger = LoggerFactory.getLogger(ScenarioController.class);

    /**
     * Weryfikuje poprawność struktury przesłanego scenariusza oraz zwraca jego podstawowe podsumowanie.
     *
     * @param scenario obiekt scenariusza zdeserializowany z formatu JSON
     * @return odpowiedź HTTP 200 z podsumowaniem scenariusza lub HTTP 400 w przypadku błędnych danych
     */
    @PostMapping("/validate")
    public ResponseEntity<?> validateScenarioEndpoint(@RequestBody(required = false) Scenario scenario) {
        logger.info("Otrzymano żądanie walidacji scenariusza");

        String validationError = validateScenario(scenario);
        if (validationError != null) {
            logger.warn("Odrzucono scenariusz podczas walidacji: {}", validationError);
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", validationError));
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("title", scenario.getTitle());
        response.put("actorsCount", scenario.getActors() != null ? scenario.getActors().size() : 0);
        response.put("systemActor", scenario.getSystemActor());
        response.put("topLevelStepsCount", scenario.getSteps().size());
        response.put("status", "OK");

        return ResponseEntity.ok(response);
    }

    /**
     * Zlicza wszystkie kroki w scenariuszu wraz z zagnieżdżonymi pod-scenariuszami.
     *
     * @param scenario obiekt scenariusza zdeserializowany z formatu JSON
     * @return odpowiedź HTTP 200 z tytułem i łączną liczbą kroków lub HTTP 400 w przypadku błędnych danych
     */
    @PostMapping("/steps/count")
    public ResponseEntity<?> countSteps(@RequestBody(required = false) Scenario scenario) {
        logger.info("Otrzymano żądanie zliczenia wszystkich kroków scenariusza");

        String validationError = validateScenarioForCounting(scenario);
        if (validationError != null) {
            logger.warn("Odrzucono żądanie zliczania kroków: {}", validationError);
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", validationError));
        }

        StepCountVisitor visitor = new StepCountVisitor();
        scenario.accept(visitor);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("title", scenario.getTitle());
        response.put("stepCount", visitor.getStepCount());

        logger.debug("Zliczono {} kroków dla scenariusza '{}'", visitor.getStepCount(), scenario.getTitle());
        return ResponseEntity.ok(response);
    }

    /**
     * Zlicza kroki rozpoczynające się od słów kluczowych (IF, ELSE, FOR EACH)
     * w całym scenariuszu wraz z pod-scenariuszami.
     *
     * @param scenario obiekt scenariusza zdeserializowany z formatu JSON
     * @return odpowiedź HTTP 200 z tytułem i liczbą kroków ze słowami kluczowymi lub HTTP 400 przy błędzie
     */
    @PostMapping("/steps/keywords")
    public ResponseEntity<?> countKeywordSteps(@RequestBody(required = false) Scenario scenario) {
        logger.info("Otrzymano żądanie zliczenia kroków ze słowami kluczowymi");

        String validationError = validateScenarioForCounting(scenario);
        if (validationError != null) {
            logger.warn("Odrzucono żądanie zliczania słów kluczowych: {}", validationError);
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", validationError));
        }

        KeywordCountVisitor visitor = new KeywordCountVisitor();
        scenario.accept(visitor);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("title", scenario.getTitle());
        response.put("keywordStepCount", visitor.getKeywordCount());

        logger.debug("Zliczono {} kroków ze słowami kluczowymi dla scenariusza '{}'",
                visitor.getKeywordCount(), scenario.getTitle());
        return ResponseEntity.ok(response);
    }

    /**
     * Przechwytuje błędy składniowe przesłanego dokumentu JSON i zwraca kontrolowany kod HTTP 400.
     *
     * @param ex wyjątek zgłaszany podczas nieudanej deserializacji treści żądania
     * @return odpowiedź HTTP 400 z komunikatem o nieprawidłowym formacie JSON
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleMalformedJson(HttpMessageNotReadableException ex) {        logger.warn("Otrzymano niepoprawny składniowo JSON: {}", ex.getMessage());
        return ResponseEntity.badRequest()
                .body(Collections.singletonMap("error", "Nieprawidłowy format danych JSON"));
    }

    /**
     * Sprawdza poprawność struktury scenariusza wymaganą przy walidacji nagłówka i kroków.
     *
     * @param scenario obiekt scenariusza do sprawdzenia
     * @return komunikat błędu lub {@code null}, jeśli scenariusz jest poprawny
     */
    private String validateScenario(Scenario scenario) {
        if (scenario == null) {
            return "Brak obiektu scenariusza w treści żądania";
        }
        if (scenario.getTitle() == null || scenario.getTitle().trim().isEmpty()) {
            return "Tytuł scenariusza nie może być pusty";
        }
        if (scenario.getSteps() == null || scenario.getSteps().isEmpty()) {
            return "Scenariusz musi zawierać co najmniej jeden krok";
        }
        if (hasEmptyStepText(scenario.getSteps(), true)) {
            return "Tekst żadnego kroku ani pod-scenariusza nie może być pusty";
        }
        return null;
    }

    /**
     * Sprawdza poprawność scenariusza dla operacji zliczania, dopuszczając scenariusz pusty (0 kroków).
     *
     * @param scenario obiekt scenariusza do sprawdzenia
     * @return komunikat błędu lub {@code null}, jeśli scenariusz jest poprawny
     */
    private String validateScenarioForCounting(Scenario scenario) {
        if (scenario == null) {
            return "Brak obiektu scenariusza w treści żądania";
        }
        if (scenario.getSteps() != null && hasEmptyStepText(scenario.getSteps(), false)) {
            return "Tekst żadnego kroku ani pod-scenariusza nie może być pusty";
        }
        return null;
    }

    /**
     * Rekurencyjnie sprawdza, czy którykolwiek krok zawiera pustą treść.
     *
     * @param steps lista kroków do weryfikacji
     * @param requireNonEmptySubScenarios czy pod-scenariusze muszą posiadać co najmniej jeden krok
     * @return {@code true}, jeśli znaleziono niepoprawny krok; {@code false} w przeciwnym razie
     */
    private boolean hasEmptyStepText(List<Step> steps, boolean requireNonEmptySubScenarios) {
        for (Step step : steps) {
            if (step == null || step.getText() == null || step.getText().trim().isEmpty()) {
                return true;
            }
            if (step.getSubScenarios() != null) {
                for (Scenario subScenario : step.getSubScenarios()) {
                    if (subScenario == null) {
                        return true;
                    }
                    if (requireNonEmptySubScenarios
                            && (subScenario.getSteps() == null || subScenario.getSteps().isEmpty())) {
                        return true;
                    }
                    if (subScenario.getSteps() != null
                            && hasEmptyStepText(subScenario.getSteps(), requireNonEmptySubScenarios)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}