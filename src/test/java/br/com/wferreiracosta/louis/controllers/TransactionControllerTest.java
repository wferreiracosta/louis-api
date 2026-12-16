package br.com.wferreiracosta.louis.controllers;

import br.com.wferreiracosta.louis.models.entities.UserEntity;
import br.com.wferreiracosta.louis.models.entities.WalletEntity;
import br.com.wferreiracosta.louis.models.parameters.TransactionParameter;
import br.com.wferreiracosta.louis.repositories.TransactionRepository;
import br.com.wferreiracosta.louis.repositories.UserRepository;
import br.com.wferreiracosta.louis.utils.ControllerTestAnnotations;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.math.BigDecimal;

import static br.com.wferreiracosta.louis.models.enums.UserType.COMMON;
import static br.com.wferreiracosta.louis.models.enums.UserType.MERCHANT;
import static br.com.wferreiracosta.louis.utils.Generator.*;
import static java.lang.String.format;
import static java.time.LocalDateTime.now;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TransactionControllerTest extends ControllerTestAnnotations {

    private final String urlTransaction = "/transaction";

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository repository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void rejectInvalidAmountsAndParticipantsBeforeTransfer() throws Exception {
        var token = bearer(1L);
        for (var input : java.util.List.of(
                new TransactionParameter(new BigDecimal("0.005"), 1L, 2L),
                new TransactionParameter(BigDecimal.ONE, null, 2L),
                new TransactionParameter(BigDecimal.ONE, 1L, null),
                new TransactionParameter(BigDecimal.ONE, 0L, 2L),
                new TransactionParameter(BigDecimal.ONE, 1L, -1L))) {
            mvc.perform(MockMvcRequestBuilders.post(urlTransaction)
                            .header("Authorization", token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(input)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].fieldName").value(
                            input.payer() == null || input.payer() == 0 ? "payer" :
                                    input.payee() == null || input.payee() < 0 ? "payee" : "amount"));
        }
    }

    @Test
    void transferWithErrorBecauseUserPayerNotExists() throws Exception {
        final var payee = UserEntity.builder()
                .name("Marcos")
                .surname("Silva")
                .document(cpf())
                .email(email())
                .build();
        final var payeeSaved = repository.save(payee);

        final var parameter = new TransactionParameter(new BigDecimal(5), 2L, payeeSaved.getId());

        final var request = MockMvcRequestBuilders
                .post(urlTransaction)
                .header("Authorization", bearer(parameter.payer()))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(parameter));

        this.mvc.perform(request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(BAD_REQUEST.value()))
                .andExpect(jsonPath("$.message").value("Errors"))
                .andExpect(jsonPath("$.errors[0].fieldName").value("payer"))
                .andExpect(jsonPath("$.errors[0].message").value(format("User payer with id %s not exists", parameter.payer())));
    }

    @Test
    void transferWithErrorBecauseUserPayeeNotExists() throws Exception {
        final var walletPayer = WalletEntity.builder()
                .amount(new BigDecimal(10))
                .createdDate(now())
                .build();

        final var payer = UserEntity.builder()
                .name("Marcos")
                .surname("Silva")
                .document(cpf())
                .email(email())
                .type(COMMON)
                .wallet(walletPayer)
                .build();
        walletPayer.setUser(payer);
        final var payerSaved = repository.save(payer);

        final var parameter = new TransactionParameter(new BigDecimal(5), payerSaved.getId(), 2L);

        final var request = MockMvcRequestBuilders
                .post(urlTransaction)
                .header("Authorization", bearer(parameter.payer()))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(parameter));

        this.mvc.perform(request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(BAD_REQUEST.value()))
                .andExpect(jsonPath("$.message").value("Errors"))
                .andExpect(jsonPath("$.errors[0].fieldName").value("payee"))
                .andExpect(jsonPath("$.errors[0].message").value(format("User payee with id %s not exists", parameter.payee())));
    }

    @Test
    void transferWithErrorBecauseUserMerchantNotSendMoneyToAnyone() throws Exception {
        final var walletPayer = WalletEntity.builder()
                .amount(new BigDecimal(10))
                .createdDate(now())
                .build();

        final var payer = UserEntity.builder()
                .name("Marcos")
                .surname("Silva")
                .document(cnpj())
                .email(email())
                .type(MERCHANT)
                .wallet(walletPayer)
                .build();
        walletPayer.setUser(payer);
        final var payerSaved = repository.save(payer);

        final var walletPayee = WalletEntity.builder()
                .amount(new BigDecimal(10))
                .createdDate(now())
                .build();

        final var payee = UserEntity.builder()
                .name("Carlos")
                .surname("Perreira")
                .document(cpf())
                .email(email())
                .type(COMMON)
                .wallet(walletPayee)
                .build();
        walletPayee.setUser(payee);
        final var payeeSaved = repository.save(payee);

        final var parameter = new TransactionParameter(new BigDecimal(5), payerSaved.getId(), payeeSaved.getId());

        final var request = MockMvcRequestBuilders
                .post(urlTransaction)
                .header("Authorization", bearer(parameter.payer()))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(parameter));

        this.mvc.perform(request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(BAD_REQUEST.value()))
                .andExpect(jsonPath("$.message").value("Errors"))
                .andExpect(jsonPath("$.errors[0].fieldName").value("payer"))
                .andExpect(jsonPath("$.errors[0].message").value("Merchants users only receive transfers, they do not send money to anyone"));
    }

    @Test
    void transferWithErrorBecauseUserPayerDoesNotHaveABalanceToTransfer() throws Exception {
        final var walletPayer = WalletEntity.builder()
                .amount(new BigDecimal(3))
                .createdDate(now())
                .build();

        final var payer = UserEntity.builder()
                .name("Marcos")
                .surname("Silva")
                .document(cpf())
                .email(email())
                .type(COMMON)
                .wallet(walletPayer)
                .build();
        walletPayer.setUser(payer);
        final var payerSaved = repository.save(payer);

        final var walletPayee = WalletEntity.builder()
                .amount(new BigDecimal(3))
                .createdDate(now())
                .build();

        final var payee = UserEntity.builder()
                .name("Carlos")
                .surname("Perreira")
                .document(cpf())
                .email(email())
                .type(COMMON)
                .wallet(walletPayee)
                .build();
        walletPayee.setUser(payee);
        final var payeeSaved = repository.save(payee);

        final var parameter = new TransactionParameter(new BigDecimal(5), payerSaved.getId(), payeeSaved.getId());

        final var request = MockMvcRequestBuilders
                .post(urlTransaction)
                .header("Authorization", bearer(parameter.payer()))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(parameter));

        this.mvc.perform(request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(BAD_REQUEST.value()))
                .andExpect(jsonPath("$.message").value("Errors"))
                .andExpect(jsonPath("$.errors[0].fieldName").value("payer"))
                .andExpect(jsonPath("$.errors[0].message").value("Payer does not have a balance in their wallet"));
    }

    @Test
    void transferWithSuccess() throws Exception {
        final var walletPayer = WalletEntity.builder()
                .amount(new BigDecimal(1000))
                .createdDate(now())
                .build();
        final var payer = UserEntity.builder()
                .name("Marcos")
                .surname("Silva")
                .document(cpf())
                .email(email())
                .type(COMMON)
                .wallet(walletPayer)
                .build();
        walletPayer.setUser(payer);
        final var payerSaved = repository.save(payer);

        final var walletPayee = WalletEntity.builder()
                .amount(new BigDecimal(500))
                .createdDate(now())
                .build();
        final var payee = UserEntity.builder()
                .name("Carlos")
                .surname("Perreira")
                .document(cpf())
                .email(email())
                .type(COMMON)
                .wallet(walletPayee)
                .build();
        walletPayee.setUser(payee);
        final var payeeSaved = repository.save(payee);

        final var parameter = new TransactionParameter(new BigDecimal(500), payerSaved.getId(), payeeSaved.getId());

        final var request = MockMvcRequestBuilders
                .post(urlTransaction)
                .header("Authorization", bearer(parameter.payer()))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(parameter));

        this.mvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(parameter.amount()))
                .andExpect(jsonPath("$.payer.name").value(payerSaved.getName()))
                .andExpect(jsonPath("$.payer.surname").value(payerSaved.getSurname()))
                .andExpect(jsonPath("$.payer.email").value(payerSaved.getEmail()))
                .andExpect(jsonPath("$.payee.name").value(payeeSaved.getName()))
                .andExpect(jsonPath("$.payee.surname").value(payeeSaved.getSurname()))
                .andExpect(jsonPath("$.payee.email").value(payeeSaved.getEmail()));

        final var payerResult = repository.findById(payerSaved.getId()).get();
        final var payerAmountExpected = walletPayer.getAmount().subtract(parameter.amount());
        assertEquals(0, payerAmountExpected.compareTo(payerResult.getWallet().getAmount()));


        final var payeeResult = repository.findById(payeeSaved.getId()).get();
        final var payeeAmountExpected = walletPayee.getAmount().add(parameter.amount());
        assertEquals(0, payeeAmountExpected.compareTo(payeeResult.getWallet().getAmount()));
    }

    @Test
    void transferWithErrorBecauseSelfTransferNotAllowed() throws Exception {
        final var wallet = WalletEntity.builder()
                .amount(new BigDecimal(10))
                .createdDate(now())
                .build();

        final var user = UserEntity.builder()
                .name("Marcos")
                .surname("Silva")
                .document(cpf())
                .email(email())
                .type(COMMON)
                .wallet(wallet)
                .build();
        wallet.setUser(user);
        final var userSaved = repository.save(user);

        final var initialTransactionsCount = transactionRepository.count();

        final var parameter = new TransactionParameter(new BigDecimal(5), userSaved.getId(), userSaved.getId());

        final var request = MockMvcRequestBuilders
                .post(urlTransaction)
                .header("Authorization", bearer(parameter.payer()))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(parameter));

        this.mvc.perform(request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(BAD_REQUEST.value()))
                .andExpect(jsonPath("$.message").value("Errors"))
                .andExpect(jsonPath("$.errors[0].fieldName").value("payer"))
                .andExpect(jsonPath("$.errors[0].message").value("Self-transfer is not allowed"));

        assertEquals(initialTransactionsCount, transactionRepository.count());
    }

}
