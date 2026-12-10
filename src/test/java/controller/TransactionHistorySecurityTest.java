package controller;

import com.avvillas.domain.feign.IGoogleAuthFeign;
import com.avvillas.domain.model.GoogleAuthDto;
import com.avvillas.domain.usecase.ITransactionHistoryUseCase;
import com.avvillas.application.service.TransactionHistoryService;
import com.avvillas.infrastructure.feign.GoogleAuthFeign;
import io.quarkus.test.junit.QuarkusMock;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

@QuarkusTest
class TransactionHistorySecurityTest {
    private IGoogleAuthFeign google;
    private ITransactionHistoryUseCase transactions;

    @BeforeEach
    void setUp() {
        google = mock(GoogleAuthFeign.class);
        transactions = mock(TransactionHistoryService.class);
        QuarkusMock.installMockForType(google, IGoogleAuthFeign.class);
        QuarkusMock.installMockForType(transactions, ITransactionHistoryUseCase.class);
    }

    @Test
    void missingTokenCannotReadTransactions() {
        given().when().get("/transactionHistory").then().statusCode(401);
        given().when().get("/transactionHistory/").then().statusCode(401);
        given().queryParam("token-google", "forged").when().get("/transactionHistory")
                .then().statusCode(401);
        verifyNoInteractions(transactions, google);
    }

    @Test
    void emptyTokenCannotReadTransactions() {
        given().header("token-google", "").when().get("/transactionHistory")
                .then().statusCode(401);
        verifyNoInteractions(transactions, google);
    }

    @Test
    void invalidExpiredAndExternalTokensCannotReadTransactions() {
        GoogleAuthDto[] responses = {
                new GoogleAuthDto(null, null, "invalid_token", "Invalid token"),
                new GoogleAuthDto("usuario@unibague.edu.co", 0, null, null),
                new GoogleAuthDto("usuario@unibague.edu.co.evil.com", 3600, null, null)
        };
        for (GoogleAuthDto response : responses) {
            when(google.verifyAccessToken("bad-token")).thenReturn(response);
            given().header("token-google", "bad-token").when().get("/transactionHistory")
                    .then().statusCode(401);
        }
        verifyNoInteractions(transactions);
    }

    @Test
    void googleFailureCannotReadTransactions() {
        when(google.verifyAccessToken("token")).thenThrow(new RuntimeException("unavailable"));
        given().header("token-google", "token").when().get("/transactionHistory")
                .then().statusCode(401);
        verifyNoInteractions(transactions);
    }

    @Test
    void validInstitutionalLoginCanReadTransactions() {
        when(google.verifyAccessToken("valid-token"))
                .thenReturn(new GoogleAuthDto("usuario@unibague.edu.co", 3600, null, null));
        when(transactions.getAll()).thenReturn(Collections.emptyList());
        given().header("token-google", "valid-token").when().get("/transactionHistory")
                .then().statusCode(200).body("size()", is(0));
        verify(transactions).getAll();
    }

    @Test
    void unrelatedRestEndpointRemainsPublic() {
        given().when().get("/restPrueba").then().statusCode(200);
        verifyNoInteractions(google, transactions);
    }
}
