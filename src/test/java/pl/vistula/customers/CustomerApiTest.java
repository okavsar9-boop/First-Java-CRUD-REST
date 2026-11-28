package pl.vistula.customers;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** End-to-end tests of the REST API (real application context, in-memory database). */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD) // fresh sample data per test
class CustomerApiTest {

    @Autowired
    MockMvc mvc;

    private static final String NEW_CUSTOMER =
            "{\"firstName\":\"Eva\",\"lastName\":\"Zielinska\",\"email\":\"eva.z@example.com\"}";

    @Test
    void getAll_returns200WithAllCustomers() throws Exception {
        mvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(5)));
    }

    @Test
    void getById_returnsCustomer() throws Exception {
        mvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.firstName", is("John")));
    }

    @Test
    void getById_unknownId_returns404Json() throws Exception {
        mvc.perform(get("/api/customers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", is("Customer with id 999 was not found")));
    }

    @Test
    void getById_nonNumericId_returns400() throws Exception {
        mvc.perform(get("/api/customers/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void filterByName_matchesFirstOrLastNameIgnoringCase() throws Exception {
        mvc.perform(get("/api/customers").param("name", "john"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))           // John Smith, Johnny Walker
                .andExpect(jsonPath("$[0].firstName", is("John")));
        mvc.perform(get("/api/customers").param("name", "kowal"))
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/customers").param("name", "nobody"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void create_returns201WithLocationAndBody() throws Exception {
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(NEW_CUSTOMER))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("http://localhost/api/customers/")))
                .andExpect(jsonPath("$.id", is(6)))
                .andExpect(jsonPath("$.email", is("eva.z@example.com")));
        mvc.perform(get("/api/customers")).andExpect(jsonPath("$", hasSize(6)));
    }

    @Test
    void create_invalidBody_returns400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"\",\"lastName\":\"X\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.firstName", is("First name is required")))
                .andExpect(jsonPath("$.fieldErrors.email", is("Email must be a valid address")));
    }

    @Test
    void create_malformedJson_returns400() throws Exception {
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_duplicateEmail_returns409() throws Exception {
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"A\",\"lastName\":\"B\",\"email\":\"JOHN.SMITH@example.com\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void update_returns200AndPersists() throws Exception {
        mvc.perform(put("/api/customers/2").contentType(MediaType.APPLICATION_JSON).content(NEW_CUSTOMER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(2)))
                .andExpect(jsonPath("$.firstName", is("Eva")));
        mvc.perform(get("/api/customers/2")).andExpect(jsonPath("$.lastName", is("Zielinska")));
    }

    @Test
    void update_keepingOwnEmail_isAllowed() throws Exception {
        mvc.perform(put("/api/customers/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Jon\",\"lastName\":\"Smith\",\"email\":\"john.smith@example.com\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void update_unknownId_returns404() throws Exception {
        mvc.perform(put("/api/customers/999").contentType(MediaType.APPLICATION_JSON).content(NEW_CUSTOMER))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_invalidBody_returns400() throws Exception {
        mvc.perform(put("/api/customers/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"A\",\"lastName\":\"\",\"email\":\"a@b.co\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void delete_returns204ThenCustomerIsGone() throws Exception {
        mvc.perform(delete("/api/customers/3")).andExpect(status().isNoContent());
        mvc.perform(get("/api/customers/3")).andExpect(status().isNotFound());
        mvc.perform(get("/api/customers")).andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    void delete_unknownId_returns404() throws Exception {
        mvc.perform(delete("/api/customers/999")).andExpect(status().isNotFound());
    }

    @Test
    void info_isPublicAndReturnsRequiredFields() throws Exception {
        mvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId", is("74026")))
                .andExpect(jsonPath("$.applicationName", is("First Java CRUD REST")))
                .andExpect(jsonPath("$.version", is("1.0.0")));
    }
}
