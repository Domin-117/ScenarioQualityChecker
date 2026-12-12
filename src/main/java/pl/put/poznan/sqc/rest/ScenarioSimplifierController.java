package pl.put.poznan.sqc.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import pl.put.poznan.sqc.logic.ScenarioSimplifier;
import pl.put.poznan.sqc.model.Scenario;

import java.util.Collections;


/**
 * Kontroler REST udostępniający funkcjonalność upraszczania scenariuszy
 * do podanego poziomu zagnieżdżenia pod-scenariuszy.
 */
@RestController
@RequestMapping("/api/scenarios")
public class ScenarioSimplifierController {

    /** Logger SLF4J rejestrujący przebieg upraszczania scenariuszy. */
    private static final Logger logger = LoggerFactory.getLogger(ScenarioSimplifierController.class);
    /** Komponent logiki odpowiedzialny za przycinanie scenariusza do zadanego poziomu. */
    private final ScenarioSimplifier scenarioSimplifier;

    /**
     * Tworzy kontroler i inicjalizuje obiekt upraszczający scenariusze.
     */
    public ScenarioSimplifierController() {
        this.scenarioSimplifier = new ScenarioSimplifier();
    }

    /**
     * Zwraca uproszczoną wersję przesłanego scenariusza ograniczoną do podanej głębokości
     * Wartość poziomu 1 oznacza zwrócenie kroków głównego scenariusza.
     * @param scenario obiekt scenariusza przesłany w formacie JSON w treści żądania
     * @param level maksymalny poziom zagnieżdżenia
     * @return odpowiedź HTTP 200 z uproszczonym scenariuszem lub HTTP 400 w przypadku błędu
     */
    @PostMapping("/simplify")
    public ResponseEntity<?> simplifyScenario(
            @RequestBody(required = false) Scenario scenario,
            @RequestParam(name = "level", defaultValue = "1") int level) {
        logger.info("Otrzymano żądanie uproszczenia scenariusza od poziomu: {}", level);
        logger.debug("Szczegóły wejściowego scenariusza: {}", scenario);

        if (scenario == null) {
            logger.warn("Odrzucono żądanie z powodu braku obiektu scenariusza");
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "Treść żądania musi zawierać poprawny obiekt scenariusza"));
        }

        if (level < 1) {
            logger.warn("Odrzucono żądanie z powodu nieprawdiłowego poziomu głębokości: {}", level);
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "Poziom zagnieżdżenia musi wynosić minimum 1"));
        }

        try {
            Scenario simplified = scenarioSimplifier.simplify(scenario, level);
            logger.debug("Zwracany uproszczony scenariusz: {}", simplified);
            return ResponseEntity.ok(simplified);
        } catch (IllegalArgumentException e) {
            logger.error("Błąd walidacji podczas upraszczania scenariusza: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    /**
     * Obsługuje błędy składniowe przesłanego dokumentu JSON.
     * @param ex wyjątek deserializacji JSON
     * @return odpowiedź HTTP 400 w formacie JSON
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleMalformedJson(HttpMessageNotReadableException ex) {
        logger.warn("Otrzymano niepoprawny składniowo JSON: {}", ex.getMessage());
        return ResponseEntity.badRequest()
                .body(Collections.singletonMap("error", "Nieprawidłowy format danych JSON"));
    }

}