package com.tenpo.challenge.infrastructure.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tenpo.challenge.application.TransactionService;
import com.tenpo.challenge.domain.model.Transaction;
import com.tenpo.challenge.infrastructure.config.GlobalExceptionHandler;
import com.tenpo.challenge.infrastructure.persistence.TransactionEntity;
import com.tenpo.challenge.infrastructure.persistence.TransactionJpaRepository;
import com.tenpo.challenge.infrastructure.web.dto.TransactionRequestDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebMvcTest(controllers = TransactionController.class)
@Import(GlobalExceptionHandler.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TransactionService transactionService;

    @MockBean
    private TransactionJpaRepository transactionJpaRepository;

    @Test
    void createShouldReturn201AndTransactionResponse() throws Exception {
        LocalDateTime txDate = LocalDateTime.now().minusMinutes(1);

        TransactionRequestDto requestDto = new TransactionRequestDto(
                100,
                new BigDecimal("500.25"),
                "Supermercado",
                "Manuel",
                txDate
        );

        Transaction domainCreated = new Transaction(
                requestDto.transactionId(),
                requestDto.amount(),
                requestDto.merchant(),
                requestDto.tenpistaName(),
                requestDto.transactionDate()
        );

        TransactionEntity entity = new TransactionEntity();
        entity.setId(1L);
        entity.setTransactionId(100);
        entity.setAmount(new BigDecimal("500.25"));
        entity.setMerchant("Supermercado");
        entity.setTenpistaName("Manuel");
        entity.setTransactionDate(txDate);
        entity.setCreatedAt(LocalDateTime.now().minusSeconds(10));

        when(transactionService.create(any(Transaction.class))).thenReturn(domainCreated);
        when(transactionJpaRepository.findAll()).thenReturn(List.of(entity));

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.transactionId", is(100)))
                .andExpect(jsonPath("$.amount", is(500.25)))
                .andExpect(jsonPath("$.merchant", is("Supermercado")))
                .andExpect(jsonPath("$.tenpistaName", is("Manuel")));
    }

    @Test
    void createShouldReturn400WhenAmountIsNegative_validationError() throws Exception {
        LocalDateTime txDate = LocalDateTime.now().minusMinutes(1);

        String json = """
                {
                  "transactionId": 100,
                  "amount": -10,
                  "merchant": "Supermercado",
                  "tenpistaName": "Manuel",
                  "transactionDate": "%s"
                }
                """.formatted(txDate);

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("Amount must be positive")));
    }

    @Test
    void createShouldReturn400WhenRequiredFieldsAreMissing() throws Exception {
        LocalDateTime txDate = LocalDateTime.now().minusMinutes(1);

        String json = """
                {
                  "transactionId": 100,
                  "amount": 100,
                  "transactionDate": "%s"
                }
                """.formatted(txDate);

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("must not be blank")));
    }

    @Test
    void createShouldReturn400WhenTransactionDateIsInTheFuture_businessError() throws Exception {
        LocalDateTime future = LocalDateTime.now().plusMinutes(5);

        String json = """
                {
                  "transactionId": 100,
                  "amount": 100,
                  "merchant": "Supermercado",
                  "tenpistaName": "Manuel",
                  "transactionDate": "%s"
                }
                """.formatted(future);

        when(transactionService.create(any(Transaction.class)))
                .thenThrow(new IllegalArgumentException("Transaction date cannot be in the future"));

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", is("Transaction date cannot be in the future")));
    }

    @Test
    void createShouldReturn500WhenUnexpectedErrorOccurs() throws Exception {
        LocalDateTime txDate = LocalDateTime.now().minusMinutes(1);

        String json = """
                {
                  "transactionId": 100,
                  "amount": 100,
                  "merchant": "Supermercado",
                  "tenpistaName": "Manuel",
                  "transactionDate": "%s"
                }
                """.formatted(txDate);

        when(transactionService.create(any(Transaction.class)))
                .thenThrow(new RuntimeException("Unexpected"));

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status", is(500)))
                .andExpect(jsonPath("$.message", is("Internal error")));
    }

    @Test
    void listAllShouldReturnListOfTransactions() throws Exception {
        LocalDateTime txDate1 = LocalDateTime.now().minusMinutes(1);
        LocalDateTime txDate2 = LocalDateTime.now().minusMinutes(2);

        TransactionEntity e1 = new TransactionEntity();
        e1.setId(1L);
        e1.setTransactionId(10);
        e1.setAmount(new BigDecimal("100.00"));
        e1.setMerchant("Supermercado");
        e1.setTenpistaName("Manuel");
        e1.setTransactionDate(txDate1);
        e1.setCreatedAt(LocalDateTime.now().minusSeconds(30));

        TransactionEntity e2 = new TransactionEntity();
        e2.setId(2L);
        e2.setTransactionId(11);
        e2.setAmount(new BigDecimal("200.50"));
        e2.setMerchant("Restaurante");
        e2.setTenpistaName("Ana");
        e2.setTransactionDate(txDate2);
        e2.setCreatedAt(LocalDateTime.now().minusSeconds(40));

        when(transactionJpaRepository.findAll()).thenReturn(List.of(e1, e2));

        mockMvc.perform(get("/api/v1/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].transactionId", is(10)))
                .andExpect(jsonPath("$[0].amount", is(100.00)))
                .andExpect(jsonPath("$[0].merchant", is("Supermercado")))
                .andExpect(jsonPath("$[0].tenpistaName", is("Manuel")))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].transactionId", is(11)))
                .andExpect(jsonPath("$[1].amount", is(200.50)))
                .andExpect(jsonPath("$[1].merchant", is("Restaurante")))
                .andExpect(jsonPath("$[1].tenpistaName", is("Ana")));
    }
}
