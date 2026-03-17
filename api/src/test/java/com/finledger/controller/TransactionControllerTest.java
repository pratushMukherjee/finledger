package com.finledger.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finledger.dto.AccountCreateDto;
import com.finledger.dto.TransactionCreateDto;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TransactionControllerTest {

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
    private Long accountId;

    @BeforeEach
    void setUp() throws Exception {
        AppUser admin = new AppUser(
                "txnadmin",
                passwordEncoder.encode("password"),
                "Transaction Admin",
                UserRole.ADMIN
        );
        userRepository.save(admin);
        adminToken = jwtUtil.generateToken("txnadmin", "ADMIN");

        // Create a test account
        AccountCreateDto accountDto = new AccountCreateDto("Test Holder", "CHECKING", new BigDecimal("5000.00"));
        String response = mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(accountDto)))
                .andReturn().getResponse().getContentAsString();

        accountId = objectMapper.readTree(response).get("id").asLong();
    }

    @Test
    void postTransaction_debit_shouldSucceed() throws Exception {
        TransactionCreateDto dto = new TransactionCreateDto(
                null, "DEBIT", new BigDecimal("100.00"),
                "Test debit", "TESTING", "ONLINE"
        );

        mockMvc.perform(post("/api/accounts/" + accountId + "/transactions")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("DEBIT"))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.status").value("POSTED"))
                .andExpect(jsonPath("$.referenceNumber").exists());
    }

    @Test
    void postTransaction_insufficientFunds_shouldReturn400() throws Exception {
        TransactionCreateDto dto = new TransactionCreateDto(
                null, "DEBIT", new BigDecimal("99999.00"),
                "Too large", "TESTING", "ATM"
        );

        mockMvc.perform(post("/api/accounts/" + accountId + "/transactions")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postTransaction_credit_shouldSucceed() throws Exception {
        TransactionCreateDto dto = new TransactionCreateDto(
                null, "CREDIT", new BigDecimal("250.00"),
                "Test credit", "INCOME", "ACH"
        );

        mockMvc.perform(post("/api/accounts/" + accountId + "/transactions")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("CREDIT"))
                .andExpect(jsonPath("$.amount").value(250.00));
    }
}
