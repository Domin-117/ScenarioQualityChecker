package pl.put.poznan.sqc.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ScenarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldValidateCorrectScenario() throws Exception {
        String json = "{"
                + "\"title\":\"Zakup biletu\","
                + "\"actors\":[\"Klient\",\"System\"],"
                + "\"steps\":[{\"text\":\"Klient wybiera trasę\"},{\"text\":\"System oblicza cenę\"}]"
                + "}";

        mockMvc.perform(post("/api/scenarios/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Zakup biletu"))
                .andExpect(jsonPath("$.actorsCount").value(2))
                .andExpect(jsonPath("$.topLevelStepsCount").value(2))
                .andExpect(jsonPath("$.status").value("OK"));
    }

    @Test
    void shouldCountAllStepsIncludingSubScenarios() throws Exception {
        String json = "{"
                + "\"title\":\"Logowanie\","
                + "\"steps\":["
                + "{\"text\":\"Wpisz login\"},"
                + "{\"text\":\"IF: poprawne\",\"subScenarios\":[{\"title\":\"Sukces\",\"steps\":[{\"text\":\"Przekieruj\"}]}]}"
                + "]"
                + "}";

        mockMvc.perform(post("/api/scenarios/steps/count")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Logowanie"))
                .andExpect(jsonPath("$.stepCount").value(3));
    }

    @Test
    void shouldCountKeywordSteps() throws Exception {
        String json = "{"
                + "\"title\":\"Weryfikacja\","
                + "\"steps\":["
                + "{\"text\":\"IF: użytkownik zalogowany\"},"
                + "{\"text\":\"FOR EACH: element listy\"},"
                + "{\"text\":\"Zakończ proces\"}"
                + "]"
                + "}";

        mockMvc.perform(post("/api/scenarios/steps/keywords")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Weryfikacja"))
                .andExpect(jsonPath("$.keywordStepCount").value(2));
    }

    @Test
    void shouldReturnBadRequestWhenTitleIsMissing() throws Exception {
        String json = "{\"steps\":[{\"text\":\"Krok 1\"}]}";

        mockMvc.perform(post("/api/scenarios/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void shouldReturnBadRequestWhenNestedStepTextIsEmpty() throws Exception {
        String json = "{"
                + "\"title\":\"Test\","
                + "\"steps\":[{\"text\":\"Krok główny\",\"subScenarios\":[{\"title\":\"Pod-scenariusz\",\"steps\":[{\"text\":\"   \"}]}]}]"
                + "}";

        mockMvc.perform(post("/api/scenarios/steps/count")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void shouldReturnBadRequestWhenJsonIsMalformed() throws Exception {
        String malformedJson = "{\"title\": \"Urwany JSON\", \"steps\": [";

        mockMvc.perform(post("/api/scenarios/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void shouldReturnZeroForEmptyScenarioWhenCountingStepsAndKeywords() throws Exception {
        String emptyJson = "{\"title\":\"Pusty\",\"steps\":[]}";

        mockMvc.perform(post("/api/scenarios/steps/count")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emptyJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stepCount").value(0));

        mockMvc.perform(post("/api/scenarios/steps/keywords")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emptyJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keywordStepCount").value(0));
    }

    @Test
    void shouldReturnNumberedScenarioAsJson() throws Exception {
        String json = "{"
                + "\"title\":\"Dodanie książki\","
                + "\"actors\":[\"Bibliotekarz\"],"
                + "\"systemActor\":\"System\","
                + "\"steps\":["
                + "{\"text\":\"Bibliotekarz wybiera opcję\"},"
                + "{\"text\":\"IF: egzemplarz\",\"subScenarios\":[{\"steps\":[{\"text\":\"System dodaje\"}]}]}"
                + "]"
                + "}";

        mockMvc.perform(post("/api/scenarios/numbered")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numberedScenario").isString());
    }

    @Test
    void shouldReturnInvalidActorsAsJsonArray() throws Exception {
        String json = "{"
                + "\"title\":\"Logowanie\","
                + "\"actors\":[\"Klient\"],"
                + "\"systemActor\":\"System\","
                + "\"steps\":["
                + "{\"text\":\"Klient wpisuje hasło\"},"
                + "{\"text\":\"Wyświetla się błąd\"}"
                + "]"
                + "}";

        mockMvc.perform(post("/api/scenarios/invalid-actors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Wyświetla się błąd"));
    }

    @Test
    void shouldSimplifyScenarioAndReturnJsonErrorForInvalidLevel() throws Exception {
        String json = "{"
                + "\"title\":\"Logowanie\","
                + "\"actors\":[\"Klient\"],"
                + "\"systemActor\":\"System\","
                + "\"steps\":["
                + "{\"text\":\"Klient otwiera formularz\",\"subScenarios\":[{\"title\":\"Sub\",\"steps\":[{\"text\":\"System waliduje\"}]}]}"
                + "]"
                + "}";

        mockMvc.perform(post("/api/scenarios/simplify?level=1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.steps[0].subScenarios").isEmpty());

        mockMvc.perform(post("/api/scenarios/simplify?level=0")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}