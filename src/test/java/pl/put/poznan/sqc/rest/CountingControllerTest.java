
package pl.put.poznan.sqc.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

 /**
  * Klasa sprawdzająca działanie endpointów REST
  * odpowiedzialnych za liczenie kroków scenariusza.
  */
 
@WebMvcTest(CountingController.class)
public class CountingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final String scenarioJson = "{"
            + "\"title\":\"Test\","
            + "\"actors\":[],"
            + "\"systemActor\":\"System\","
            + "\"steps\":["
            + "{\"text\":\"IF: Krok 1\",\"subScenarios\":[]},"
            + "{\"text\":\"Krok 2\",\"subScenarios\":[]},"
            + "{\"text\":\"ELSE: Krok 3\",\"subScenarios\":[{"
            + "\"title\":\"Podscenariusz\","
            + "\"actors\":[],"
            + "\"systemActor\":\"System\","
            + "\"steps\":["
            + "{\"text\":\"FOR EACH: Krok 4\",\"subScenarios\":[]},"
            + "{\"text\":\"Krok 5\",\"subScenarios\":[]}"
            + "]}]}"
            + "]}";

    /**
     * Sprawdza, czy endpoint zwraca poprawną liczbę wszystkich kroków.
     * @throws Exception w przypadku błędu podczas testu
     */

    @Test
    public void countStepsReturnsFive() throws Exception {

        mockMvc.perform(post("/api/scenarios/count-steps")
                .contentType(MediaType.APPLICATION_JSON)
                .content(scenarioJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stepCount").value(5));
    }

    /**
     * Sprawdza, czy endpoint poprawnie liczy kroki
     * rozpoczynające się od słów kluczowych.
     * @throws Exception w przypadku błędu podczas testu
     */

    @Test
    public void countKeywordsReturnsThree() throws Exception {

        mockMvc.perform(post("/api/scenarios/count-keywords")
                .contentType(MediaType.APPLICATION_JSON)
                .content(scenarioJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keywordCount").value(3));
    }
}
