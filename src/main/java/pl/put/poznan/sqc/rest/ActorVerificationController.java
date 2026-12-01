package pl.put.poznan.sqc.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.visitor.ActorVerificationVisitor;

import java.util.List;

/**
 * Kontroler REST udostępniający funkcjonalność weryfikacji aktorów w krokach scenariusza.
 */
@RestController
@RequestMapping("/api/scenarios")
public class ActorVerificationController {

    private static final Logger logger = LoggerFactory.getLogger(ActorVerificationController.class);

    /**
     * Zwraca listę kroków, które nie rozpoczynają się od nazwy prawidłowego aktora.
     *
     * @param scenario obiekt scenariusza przesłany w formacie JSON
     * @return odpowiedź HTTP 200 z listą błędnych kroków w JSON lub HTTP 400 w przypadku błędu
     */
    @PostMapping("/invalid-actors")
    public ResponseEntity<?> findStepsWithoutActor(@RequestBody(required = false) Scenario scenario) {
        logger.info("Otrzymano żądanie weryfikacji aktorów w scenariuszu");
        logger.debug("Szczegóły wejściowego scenariusza: {}", scenario);

        if (scenario == null) {
            logger.warn("Odrzucono żądanie z powodu braku obiektu scenariusza");
            return ResponseEntity.badRequest().body("Treść żądania musi zawierać poprawny obiekt scenariusza");
        }

        ActorVerificationVisitor visitor = new ActorVerificationVisitor();
        scenario.accept(visitor);
        List<String> invalidSteps = visitor.getInvalidSteps();

        logger.debug("Znaleziono {} kroków bez prawidłowego aktora", invalidSteps.size());
        return ResponseEntity.ok(invalidSteps);
    }
}