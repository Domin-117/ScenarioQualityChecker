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
}