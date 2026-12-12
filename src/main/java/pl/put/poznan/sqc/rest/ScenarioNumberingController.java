package pl.put.poznan.sqc.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.visitor.ScenarioNumberingVisitor;

import java.util.Collections;

/**
 * Kontroler REST udostępniający funkcjonalność eksportu scenariusza
 * w postaci tekstu z hierarchiczną numeracją kroków.
 */
@RestController
@RequestMapping("/api/scenarios")
public class ScenarioNumberingController {

    /** Logger SLF4J rejestrujący przebieg generowania numerowanego scenariusza. */
    private static final Logger logger = LoggerFactory.getLogger(ScenarioNumberingController.class);

    /**
     * Zwraca sformatowany tekst scenariusza z hierarchiczną numeracją kroków i pod-scenariuszy w formacie JSON.
     *
     * @param scenario obiekt scenariusza przesłany w formacie JSON
     * @return odpowiedź HTTP 200 ze sformatowanym tekstem w formacie JSON lub HTTP 400 w przypadku błędu
     */
    @PostMapping(value = "/numbered", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getNumberedScenario(@RequestBody(required = false) Scenario scenario) {
        logger.info("Otrzymano żądanie wygenerowania numerowanego scenariusza");
        logger.debug("Szczegóły wejściowego scenariusza: {}", scenario);

        if (scenario == null) {
            logger.warn("Odrzucono żądanie z powodu braku obiektu scenariusza");
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "Treść żądania musi zawierać poprawny obiekt scenariusza"));
        }

        ScenarioNumberingVisitor visitor = new ScenarioNumberingVisitor();
        scenario.accept(visitor);
        String formatted = visitor.getFormattedScenario();

        logger.debug("Wygenerowano numerowany scenariusz o długości {} znaków", formatted.length());
        return ResponseEntity.ok(Collections.singletonMap("numberedScenario", formatted));
    }

    /**
     * Obsługuje błędy składniowe przesłanego dokumentu JSON.
     *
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