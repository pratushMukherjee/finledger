package com.finledger.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finledger.dto.AccountCreateDto;
import com.finledger.model.AppUser;
import com.finledger.model.enums.UserRole;
import com.finledger.repository.UserRepository;
import com.finledger.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private String adminToken;

    @BeforeEach
    void setUp() {
        AppUser admin = new AppUser(
                "testadmin",
                passwordEncoder.encode("password"),
                "Test Admin",
                UserRole.ADMIN
        );
        userRepository.save(admin);
        adminToken = jwtUtil.generateToken("testadmin", "ADMIN");
    }

    @Test
    void createAccount_shouldReturn201() throws Exception {
        AccountCreateDto dto = new AccountCreateDto("John Doe", "CHECKING", new BigDecimal("1000.00"));

        mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.holderName").value("John Doe"))
                .andExpect(jsonPath("$.accountType").value("CHECKING"))
                .andExpect(jsonPath("$.balance").value(1000.00))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.accountNumber").exists());
    }

    @Test
    void listAccounts_shouldReturnPagedResult() throws Exception {
        // First create an account
        AccountCreateDto dto = new AccountCreateDto("Jane Smith", "SAVINGS", new BigDecimal("5000.00"));
        mockMvc.perform(post("/api/accounts")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)));

        mockMvc.perform(get("/api/accounts")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").isNumber());
    }

    @Test
    void getAccount_shouldReturnAccount() throws Exception {
        // Create account first
        AccountCreateDto dto = new AccountCreateDto("Bob Brown", "CREDIT", new BigDecimal("0.00"));
        String response = mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andReturn().getResponse().getContentAsString();

        Long accountId = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(get("/api/accounts/" + accountId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.holderName").value("Bob Brown"))
                .andExpect(jsonPath("$.accountType").value("CREDIT"));
    }

    @Test
    void getAccount_notFound_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/accounts/99999")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }
}
