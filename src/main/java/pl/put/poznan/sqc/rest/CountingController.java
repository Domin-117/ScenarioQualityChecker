
package pl.put.poznan.sqc.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.visitor.StepCountVisitor;
import pl.put.poznan.sqc.visitor.KeywordCountVisitor;

import java.util.Collections;
import java.util.Map;

/**
 * Kontroler REST odpowiedzialny za liczenie kroków scenariusza
 * oraz kroków rozpoczynających się od słów kluczowych.
 */

@RestController
@RequestMapping("/api/scenarios")
public class CountingController {

    private static final Logger logger =
            LoggerFactory.getLogger(CountingController.class);

    /**
     * Zlicza wszystkie kroki scenariusza, również w podscenariuszach.
     * @param scenario scenariusz przesłany w formacie JSON
     * @return liczba wszystkich kroków
     */

    @PostMapping("/count-steps")
    public Map<String, Integer> countSteps(@RequestBody Scenario scenario) {

        logger.info("Rozpoczęto liczenie wszystkich kroków");

        StepCountVisitor visitor = new StepCountVisitor();
        scenario.accept(visitor);

        int count = visitor.getStepCount();

        logger.debug("Liczba wszystkich kroków: {}", count);

        return Collections.singletonMap("stepCount", count);
    }

    /**
     * Zlicza kroki rozpoczynające się od IF, ELSE lub FOR EACH.
     * @param scenario scenariusz przesłany w formacie JSON
     * @return liczba kroków ze słowami kluczowymi
     */

    @PostMapping("/count-keywords")
    public Map<String, Integer> countKeywords(@RequestBody Scenario scenario) {

        logger.info("Rozpoczęto liczenie słów kluczowych");

        KeywordCountVisitor visitor = new KeywordCountVisitor();
        scenario.accept(visitor);

        int count = visitor.getKeywordCount();

        logger.debug("Liczba kroków ze słowami kluczowymi: {}", count);

        return Collections.singletonMap("keywordCount", count);
    }
}
