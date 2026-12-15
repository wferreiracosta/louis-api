package br.com.wferreiracosta.louis.controllers;

import br.com.wferreiracosta.louis.models.parameters.LoginRequest;
import br.com.wferreiracosta.louis.models.parameters.UserParameter;
import br.com.wferreiracosta.louis.services.UserService;
import br.com.wferreiracosta.louis.utils.ControllerTestAnnotations;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static br.com.wferreiracosta.louis.models.enums.UserType.COMMON;
import static br.com.wferreiracosta.louis.models.enums.UserType.MERCHANT;
import static br.com.wferreiracosta.louis.utils.Generator.cnpj;
import static br.com.wferreiracosta.louis.utils.Generator.cpf;
import static br.com.wferreiracosta.louis.utils.Generator.email;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest extends ControllerTestAnnotations {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserService users;

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/auth/login").contentType(APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(new LoginRequest(email, password))));
    }

    @Test
    void loginAndAccessOnlyOwnedResources() throws Exception {
        var owner = users.save(new UserParameter("A", "B", cpf(), email(), "test-password"), COMMON);
        var other = users.save(new UserParameter("C", "D", cpf(), email(), "another-password"), COMMON);
        var merchant = users.save(new UserParameter("E", "F", cnpj(), email(), "merchant-password"), MERCHANT);
        login(owner.getEmail(), "incorrect").andExpect(status().isUnauthorized());
        login("missing@example.com", "incorrect").andExpect(status().isUnauthorized());
        var response = login(owner.getEmail(), "test-password").andExpect(status().isOk())
                .andExpect(jsonPath("$.expiresIn").value(3600)).andReturn().getResponse();
        String bearer = "Bearer " + mapper.readTree(response.getContentAsByteArray()).get("token").asText();
        mvc.perform(get("/users/common/page").header(AUTHORIZATION, bearer))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(owner.getId()));
        mvc.perform(get("/users/common/{id}", other.getId()).header(AUTHORIZATION, bearer))
                .andExpect(status().isForbidden());
        mvc.perform(get("/users/merchants/{id}", merchant.getId()).header(AUTHORIZATION, bearer))
                .andExpect(status().isForbidden());
        mvc.perform(get("/users/merchants/page").header(AUTHORIZATION, bearer))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(get("/wallets/{id}", other.getWallet().getId()).header(AUTHORIZATION, bearer))
                .andExpect(status().isForbidden());
        mvc.perform(get("/wallets/users/{id}", other.getId()).header(AUTHORIZATION, bearer))
                .andExpect(status().isForbidden());
        mvc.perform(post("/transaction").header(AUTHORIZATION, bearer).contentType(APPLICATION_JSON)
                .content("""
                        {"amount":-1,"payer":%d,"payee":%d}
                        """.formatted(owner.getId(), other.getId()))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].fieldName").value("amount"));
        mvc.perform(post("/transaction").header(AUTHORIZATION, bearer).contentType(APPLICATION_JSON)
                .content("""
                        {"amount":1,"payer":%d,"payee":%d}
                        """.formatted(other.getId(), owner.getId()))).andExpect(status().isForbidden());
    }

    @Test
    void protectsTransfersButAllowsSwagger() throws Exception {
        mvc.perform(post("/transaction")).andExpect(status().isUnauthorized());
        mvc.perform(post("/transaction").header(AUTHORIZATION, bearer(1L) + "x"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }
}
