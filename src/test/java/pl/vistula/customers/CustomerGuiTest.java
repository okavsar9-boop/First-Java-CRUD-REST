package pl.vistula.customers;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** The graphical interface keeps working and shares its data with the REST API. */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CustomerGuiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void listPage_showsCustomers() throws Exception {
        mvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kowalska")));
    }

    @Test
    void searchFiltersTheList() throws Exception {
        mvc.perform(get("/customers").param("name", "anna"))
                .andExpect(content().string(containsString("Kowalska")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Walker"))));
    }

    @Test
    void customerAddedInGui_isVisibleInApi() throws Exception {
        mvc.perform(post("/customers").param("firstName", "Zoe").param("lastName", "Gui")
                        .param("email", "zoe@example.com"))
                .andExpect(redirectedUrl("/customers"));
        mvc.perform(get("/api/customers").param("name", "zoe"))
                .andExpect(content().string(containsString("zoe@example.com")));
    }

    @Test
    void invalidForm_staysOnFormWithErrors() throws Exception {
        mvc.perform(post("/customers").param("firstName", "").param("lastName", "L").param("email", "bad"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("First name is required")));
    }

    @Test
    void editAndDeleteWork() throws Exception {
        mvc.perform(get("/customers/1/edit")).andExpect(status().isOk());
        mvc.perform(post("/customers/1").param("firstName", "Jon").param("lastName", "Smith")
                        .param("email", "john.smith@example.com"))
                .andExpect(redirectedUrl("/customers"));
        mvc.perform(post("/customers/2/delete")).andExpect(redirectedUrl("/customers"));
        mvc.perform(get("/api/customers/2")).andExpect(status().isNotFound());
    }
}
