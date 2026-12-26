package br.com.iraquitantunoda.livrariatunoda.infrastructure.config.logging;

import br.com.iraquitantunoda.livrariatunoda.application.dto.AuthenticationResponse;
import br.com.iraquitantunoda.livrariatunoda.application.dto.LoginRequest;
import br.com.iraquitantunoda.livrariatunoda.application.dto.RefreshTokenRequest;
import br.com.iraquitantunoda.livrariatunoda.domain.model.User;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.Email;
import br.com.iraquitantunoda.livrariatunoda.domain.repository.UserRepository;
import br.com.iraquitantunoda.livrariatunoda.domain.service.PasswordEncoderService;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.cnpja.CnpjaClient;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.melhorenvio.MelhorEnvioClient;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.melhorenvio.dto.MelhorEnvioCalculateRequest;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.mercadopago.MercadoPagoClient;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.mercadopago.dto.MercadoPagoPreferenceRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.client.ExpectedCount.times;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:logtest;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop", "spring.flyway.enabled=false",
    "melhor-envio.base-url=https://frete.invalid", "melhor-envio.token=marker-frete",
    "mercado-pago.base-url=https://pagamento.invalid", "mercado-pago.access-token=marker-pagamento"
})
@ActiveProfiles({"local", "test"})
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
@ExtendWith(OutputCaptureExtension.class)
@DirtiesContext
class SensitiveDataLoggingTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    @Autowired PasswordEncoderService passwords;
    @MockitoBean CnpjaClient cepClient;

    @Test
    @Transactional
    void loginAndRefreshKeepCredentialsOutOfConsole(CapturedOutput output) throws Exception {
        var email = "marker-email@example.invalid";
        var password = "marker-password";
        users.save(User.create("Cliente de teste", Email.of(email), passwords.encode(password)));

        mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                .content(json.writeValueAsBytes(new LoginRequest(email, "marker-wrong"))))
            .andExpect(status().isUnprocessableEntity());

        var login = authenticate("/api/auth/login", new LoginRequest(email, password));
        var refresh = authenticate("/api/auth/refresh", new RefreshTokenRequest(login.refreshToken()));

        assertTrue(output.getAll().contains("Tentativa de login"));
        assertProtected(output, email, password, "marker-wrong", login.accessToken(), login.refreshToken(),
            refresh.accessToken(), refresh.refreshToken());
    }

    private AuthenticationResponse authenticate(String path, Object request) throws Exception {
        var response = mvc.perform(post(path).contentType(APPLICATION_JSON)
                .content(json.writeValueAsBytes(request)))
            .andExpect(status().isOk()).andReturn().getResponse();
        return json.readValue(response.getContentAsByteArray(), AuthenticationResponse.class);
    }

    @Test
    void masksPathQueryAndCorrelationId(CapturedOutput output) throws Exception {
        var cep = "94276518";
        var response = mvc.perform(get("/api/public/cep/{cep}?trace=marker-query", cep)
                .header("X-Request-ID", "marker-header"))
            .andExpect(status().isNotFound()).andReturn().getResponse();
        verify(cepClient).fetchZip(cep);
        assertTrue(response.getContentAsString().contains("/api/public/cep/{cep}"));
        assertFalse(response.getContentAsString().contains("marker-header"));
        assertTrue(output.getAll().contains("Recurso não encontrado"));
        assertProtected(output, cep, "marker-header", "marker-query");
    }

    @Test
    void protectsOutgoingBodiesAndProviderErrors(CapturedOutput output,
            @Autowired @Qualifier("melhorEnvioRestTemplate") RestTemplate shippingHttp,
            @Autowired @Qualifier("mercadoPagoRestTemplate") RestTemplate paymentHttp,
            @Autowired MelhorEnvioClient shipping, @Autowired MercadoPagoClient payments) throws Exception {
        var freight = MockRestServiceServer.bindTo(shippingHttp).build();
        freight.expect(requestTo("https://frete.invalid/api/v2/me/shipment/calculate"))
            .andRespond(withSuccess("[]", APPLICATION_JSON));
        var gateway = MockRestServiceServer.bindTo(paymentHttp).build();
        gateway.expect(requestTo("https://pagamento.invalid/checkout/preferences"))
            .andRespond(withSuccess("""
                {"id":"marker-preference","init_point":"https://example.invalid/marker-url"}
                """, APPLICATION_JSON));
        gateway.expect(times(3), requestTo("https://pagamento.invalid/v1/payments/937452198"))
            .andRespond(withServerError().body("marker-error"));

        shipping.calculate(new MelhorEnvioCalculateRequest(
            new MelhorEnvioCalculateRequest.FromAddress("97452136"),
            new MelhorEnvioCalculateRequest.ToAddress("97652341"), List.of()));
        var preference = payments.createPreference(new MercadoPagoPreferenceRequest(
            List.of(), null, null, "marker-reference", null, null, null));
        assertEquals("marker-preference", preference.id());
        mvc.perform(post("/api/webhooks/mercadopago").contentType(APPLICATION_JSON)
                .content("""
                    {"type":"payment","data":{"id":"937452198"}}
                    """))
            .andExpect(status().isOk());

        freight.verify();
        gateway.verify();
        assertTrue(output.getAll().contains("Melhor Envio request: method=POST"));
        assertTrue(output.getAll().contains("Mercado Pago request: method=POST"));
        assertTrue(output.getAll().contains("status=500"));
        assertTrue(output.getAll().contains("Erro ao processar webhook"));
        assertProtected(output, "marker-", "97452136", "97652341", "937452198");
    }

    private static void assertProtected(CapturedOutput output, String... values) {
        for (String value : values) {
            // O Spring abrevia a representação dos DTOs em DEBUG. Detectar também prefixos.
            assertFalse(output.getAll().contains(value.substring(0, Math.min(16, value.length()))),
                "Um marcador protegido foi encontrado no console");
        }
    }
}
