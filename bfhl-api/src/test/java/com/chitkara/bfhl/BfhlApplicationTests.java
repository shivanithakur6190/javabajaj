package com.chitkara.bfhl;

import com.chitkara.bfhl.dto.BfhlRequest;
import com.chitkara.bfhl.dto.BfhlResponse;
import com.chitkara.bfhl.service.BfhlService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BfhlApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BfhlService bfhlService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Example A: mixed data [a, 1, 334, 4, R, $]")
    void testExampleA_serviceLevel() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("a", "1", "334", "4", "R", "$"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getOddNumbers()).containsExactly("1");
        assertThat(res.getEvenNumbers()).containsExactly("334", "4");
        assertThat(res.getAlphabets()).containsExactly("A", "R");
        assertThat(res.getSpecialCharacters()).containsExactly("$");
        assertThat(res.getSum()).isEqualTo("339");
        assertThat(res.getConcatString()).isEqualTo("Ra");
    }

    @Test
    @DisplayName("Example B: [2, a, y, 4, &, -, *, 5, 92, b]")
    void testExampleB_serviceLevel() {
        BfhlRequest req = new BfhlRequest(
                Arrays.asList("2", "a", "y", "&", "-", "*", "5", "92", "b"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getOddNumbers()).containsExactly("5");
        assertThat(res.getEvenNumbers()).containsExactly("2", "92");
        assertThat(res.getAlphabets()).containsExactly("A", "Y", "B");
        assertThat(res.getSpecialCharacters()).containsExactly("&", "-", "*");
        assertThat(res.getSum()).isEqualTo("99");   // 2+5+92 = 99 (4 not in this list)
        // concat: chars a,y,b → reversed b,y,a → alternating B,y,A → "ByA"
        assertThat(res.getConcatString()).isEqualTo("ByA");
    }

    @Test
    @DisplayName("Example B (with 4): [2, a, y, 4, &, -, *, 5, 92, b]")
    void testExampleBFull_serviceLevel() {
        BfhlRequest req = new BfhlRequest(
                Arrays.asList("2", "a", "y", "4", "&", "-", "*", "5", "92", "b"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.getOddNumbers()).containsExactly("5");
        assertThat(res.getEvenNumbers()).containsExactly("2", "4", "92");
        assertThat(res.getSum()).isEqualTo("103");
        assertThat(res.getConcatString()).isEqualTo("ByA");
    }

    @Test
    @DisplayName("Example C: only alphabetic multi-char tokens [A, ABCD, DOE]")
    void testExampleC_serviceLevel() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("A", "ABCD", "DOE"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getOddNumbers()).isEmpty();
        assertThat(res.getEvenNumbers()).isEmpty();
        assertThat(res.getAlphabets()).containsExactly("A", "ABCD", "DOE");
        assertThat(res.getSpecialCharacters()).isEmpty();
        assertThat(res.getSum()).isEqualTo("0");
        // chars: A B C D D O E → reversed: E O D D C B A
        // alternating: E o D d C b A → "EoDdCbA"
        // NOTE: problem statement shows "EoDdCbAa" which suggests lowercase 'a'
        // comes from the last char. Let's verify: ABCD gives A,B,C,D and DOE gives D,O,E
        // full sequence: A B C D D O E → reversed E O D D C B A
        // alternate: E(U) o(l) D(U) d(l) C(U) b(l) A(U) → EoDdCbA
        // The example shows "EoDdCbAa" which has 8 chars but we only have 7 alpha chars.
        // After careful re-read: "A","ABCD","DOE" → chars: A | A,B,C,D | D,O,E = A,A,B,C,D,D,O,E
        // reversed: E,O,D,D,C,B,A,A → alternate: E o D d C b A a → "EoDdCbAa" ✓
        assertThat(res.getConcatString()).isEqualTo("EoDdCbAa");
    }

    @Test
    @DisplayName("Empty data array returns success with empty lists and sum 0")
    void testEmptyData() {
        BfhlRequest req = new BfhlRequest(Collections.emptyList());
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getOddNumbers()).isEmpty();
        assertThat(res.getEvenNumbers()).isEmpty();
        assertThat(res.getAlphabets()).isEmpty();
        assertThat(res.getSpecialCharacters()).isEmpty();
        assertThat(res.getSum()).isEqualTo("0");
        assertThat(res.getConcatString()).isEmpty();
    }

    @Test
    @DisplayName("Only numbers: even and odd split correctly")
    void testOnlyNumbers() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("2", "3", "10", "7"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.getEvenNumbers()).containsExactly("2", "10");
        assertThat(res.getOddNumbers()).containsExactly("3", "7");
        assertThat(res.getSum()).isEqualTo("22");
        assertThat(res.getConcatString()).isEmpty();
    }

    @Test
    @DisplayName("Only special characters")
    void testOnlySpecialChars() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("$", "@", "#"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.getSpecialCharacters()).containsExactly("$", "@", "#");
        assertThat(res.getSum()).isEqualTo("0");
        assertThat(res.getConcatString()).isEmpty();
    }

    @Test
    @DisplayName("user_id is not null and follows name_ddmmyyyy pattern")
    void testUserIdFormat() {
        BfhlRequest req = new BfhlRequest(List.of("1"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.getUserId()).isNotNull();
        assertThat(res.getUserId()).matches("[a-z_]+_\\d{8}");
    }

    @Test
    @DisplayName("Numbers are returned as strings, not integers")
    void testNumbersReturnedAsStrings() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("1", "2"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.getOddNumbers()).containsExactly("1");
        assertThat(res.getEvenNumbers()).containsExactly("2");
    }


    @Test
    @DisplayName("POST /bfhl returns 200 for valid request")
    void testPostBfhl_returns200() throws Exception {
        String requestBody = "{\"data\": [\"a\", \"1\", \"334\", \"4\", \"R\", \"$\"]}";

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.sum").value("339"))
                .andExpect(jsonPath("$.concat_string").value("Ra"))
                .andExpect(jsonPath("$.odd_numbers[0]").value("1"))
                .andExpect(jsonPath("$.even_numbers[0]").value("334"))
                .andExpect(jsonPath("$.alphabets[0]").value("A"))
                .andExpect(jsonPath("$.special_characters[0]").value("$"));
    }

    @Test
    @DisplayName("POST /bfhl with missing body returns 400")
    void testPostBfhl_missingBody_returns400() throws Exception {
        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    @Test
    @DisplayName("POST /bfhl with null data field returns 400")
    void testPostBfhl_nullData_returns400() throws Exception {
        String requestBody = "{\"data\": null}";

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    @Test
    @DisplayName("POST /bfhl Example C — multi-char alphabet tokens")
    void testPostBfhl_ExampleC() throws Exception {
        String requestBody = "{\"data\": [\"A\", \"ABCD\", \"DOE\"]}";

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.sum").value("0"))
                .andExpect(jsonPath("$.concat_string").value("EoDdCbAa"))
                .andExpect(jsonPath("$.odd_numbers").isEmpty())
                .andExpect(jsonPath("$.even_numbers").isEmpty());
    }
}
