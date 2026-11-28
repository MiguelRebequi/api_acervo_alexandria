package com.MMR.api_acervo_alexandria.security;

import com.MMR.api_acervo_alexandria.exception.TooManyRequestsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RateLimitServiceTest {

    private RateLimitService rateLimitService;

    @BeforeEach
    public void setUp(){
        rateLimitService = new RateLimitService();
    }

    @Test
    @DisplayName("Deve Permitir até 5 tentativas consecutivas para o mesmo IP")
    void devePermitirAteCincoTentativas() {
        String chave = "login:192.168.0.10";

        for (int i = 0; i < 5; i++) {
            assertDoesNotThrow(() -> rateLimitService.verificarLimite(chave));
        }
    }

    @Test
    @DisplayName("Deve bloquear a 6ª tentativa consecutiva lançando TooManyRequestsException")
    void deveBloquearSextaTentativa(){
        String chave = "login:192.168.0.20";

        for (int i = 0; i < 5; i++) {
            rateLimitService.verificarLimite(chave);
        }

        assertThrows(TooManyRequestsException.class, () -> rateLimitService.verificarLimite(chave));
    }

    @Test
    @DisplayName("Deve liberar novas tentativas após limpar o histórico de um login bem-sucedido")
    void deveLimparTentativasAposLoginComSucesso() {
        String chave = "login:192.168.0.30";

        for (int i = 0; i < 5; i++) {
            rateLimitService.verificarLimite(chave);
        }

        rateLimitService.limparTentativas(chave);

        assertDoesNotThrow(() -> rateLimitService.verificarLimite(chave));
    }
}

