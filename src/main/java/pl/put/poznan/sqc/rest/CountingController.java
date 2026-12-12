
package pl.put.poznan.sqc.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.visitor.StepCountVisitor;
import pl.put.poznan.sqc.visitor.KeywordCountVisitor;

import java.util.Collections;

/**
 * Kontroler REST odpowiedzialny za liczenie kroków scenariusza
 * oraz kroków rozpoczynających się od słów kluczowych.
 */

@RestController
@RequestMapping("/api/scenarios")
public class CountingController {

    /** Logger SLF4J rejestrujący przebieg operacji zliczania. */
    private static final Logger logger =
            LoggerFactory.getLogger(CountingController.class);

    /**
     * Zlicza wszystkie kroki scenariusza, również w podscenariuszach.
     * @param scenario scenariusz przesłany w formacie JSON
     * @return liczba wszystkich kroków w formacie JSON
     */

    @PostMapping("/count-steps")
    public ResponseEntity<?> countSteps(@RequestBody(required = false) Scenario scenario) {

        logger.info("Rozpoczęto liczenie wszystkich kroków");

        if (scenario == null) {
            logger.warn("Odrzucono żądanie z powodu braku obiektu scenariusza");
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "Treść żądania musi zawierać poprawny obiekt scenariusza"));
        }

        StepCountVisitor visitor = new StepCountVisitor();
        scenario.accept(visitor);

        int count = visitor.getStepCount();

        logger.debug("Liczba wszystkich kroków: {}", count);

        return ResponseEntity.ok(Collections.singletonMap("stepCount", count));
    }

    /**
     * Zlicza kroki rozpoczynające się od IF, ELSE lub FOR EACH.
     * @param scenario scenariusz przesłany w formacie JSON
     * @return liczba kroków ze słowami kluczowymi w formacie JSON
     */

    @PostMapping("/count-keywords")
    public ResponseEntity<?> countKeywords(@RequestBody(required = false) Scenario scenario) {

        logger.info("Rozpoczęto liczenie słów kluczowych");

        if (scenario == null) {
            logger.warn("Odrzucono żądanie z powodu braku obiektu scenariusza");
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "Treść żądania musi zawierać poprawny obiekt scenariusza"));
        }

        KeywordCountVisitor visitor = new KeywordCountVisitor();
        scenario.accept(visitor);

        int count = visitor.getKeywordCount();

        logger.debug("Liczba kroków ze słowami kluczowymi: {}", count);

        return ResponseEntity.ok(Collections.singletonMap("keywordCount", count));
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
