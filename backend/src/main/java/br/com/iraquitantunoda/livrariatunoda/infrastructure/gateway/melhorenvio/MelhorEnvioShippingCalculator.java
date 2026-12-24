package br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.melhorenvio;

import br.com.iraquitantunoda.livrariatunoda.domain.exception.BusinessException;
import br.com.iraquitantunoda.livrariatunoda.domain.gateway.ShippingCalculator;
import br.com.iraquitantunoda.livrariatunoda.domain.model.ShippingQuote;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.Money;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.ShippingItem;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.ShippingOption;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.melhorenvio.config.MelhorEnvioProperties;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.melhorenvio.dto.MelhorEnvioCalculateRequest;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.melhorenvio.dto.MelhorEnvioCalculateResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * Adapter que implementa o cálculo de frete usando o Melhor Envio.
 * Converte dados do domínio para o formato da API e vice-versa.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MelhorEnvioShippingCalculator implements ShippingCalculator {

    private final MelhorEnvioClient client;
    private final MelhorEnvioProperties properties;

    @Override
    public ShippingQuote calculate(ShippingQuote quote) {
        log.info("Calculando frete para cotação {} - Destino: {}",
            quote.getId().getValue(), quote.getToPostalCode());

        try {
            var request = buildRequest(quote);
            var responses = client.calculate(request);
            var allowedResponses = filterAllowedResponses(responses);

            if (allowedResponses.isEmpty()) {
                log.warn("Nenhuma opção de frete permitida retornada para cotação {}. Transportadoras: {}, Serviços: {}",
                    quote.getId().getValue(), properties.getAllowedCarriers(), properties.getAllowedServices());
                throw new BusinessException("Nenhuma opção de frete disponível para o CEP informado");
            }

            log.debug("Opções de frete permitidas: {} de {} retornadas", allowedResponses.size(), responses.size());

            var options = normalizeOptions(allowedResponses);

            // Cria nova cotação com as opções calculadas
            return ShippingQuote.create(
                quote.getCartId(),
                quote.getToPostalCode(),
                quote.getItems(),
                options
            );

        } catch (BusinessException e) {
            log.warn("Erro ao calcular frete para cotação {}: {}",
                quote.getId().getValue(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Erro ao calcular frete para cotação {}: {}",
                quote.getId().getValue(), e.getMessage());
            throw new RuntimeException("Falha ao calcular frete", e);
        }
    }

    /**
     * Filtra as opções retornadas pelo Melhor Envio conforme transportadoras e serviços permitidos.
     */
    private List<MelhorEnvioCalculateResponse> filterAllowedResponses(List<MelhorEnvioCalculateResponse> responses) {
        return responses.stream()
            .filter(this::isAllowedCarrier)
            .filter(this::isAllowedService)
            .toList();
    }

    private boolean isAllowedCarrier(MelhorEnvioCalculateResponse response) {
        if (response.company() == null || response.company().name() == null) {
            return false;
        }

        var carrier = response.company().name().trim();
        return properties.getAllowedCarriers() != null && properties.getAllowedCarriers().stream()
            .filter(Objects::nonNull)
            .anyMatch(allowed -> allowed.trim().equalsIgnoreCase(carrier));
    }

    private boolean isAllowedService(MelhorEnvioCalculateResponse response) {
        var serviceCode = extractServiceCode(response.name());
        return properties.getAllowedServices() != null && properties.getAllowedServices().stream()
            .filter(Objects::nonNull)
            .anyMatch(allowed -> allowed.trim().equalsIgnoreCase(serviceCode));
    }

    /**
     * Constrói o request para a API do Melhor Envio a partir da cotação.
     */
    private MelhorEnvioCalculateRequest buildRequest(ShippingQuote quote) {
        var from = new MelhorEnvioCalculateRequest.FromAddress(
            properties.getFromPostalCode()
        );

        // Usa o CEP de destino da cotação (informado pelo cliente)
        var to = new MelhorEnvioCalculateRequest.ToAddress(
            quote.getToPostalCode()
        );

        var products = quote.getItems().stream()
            .map(this::convertToProduct)
            .toList();

        return new MelhorEnvioCalculateRequest(from, to, products);
    }

    /**
     * Converte ShippingItem do domínio para Product da API.
     */
    private MelhorEnvioCalculateRequest.Product convertToProduct(ShippingItem item) {
        // API do Melhor Envio espera peso em QUILOGRAMAS como double
        var weightInKg = item.getWeight().getValue();

        log.debug("Convertendo peso: {} {} para API", weightInKg, item.getWeight().getUnit());

        return new MelhorEnvioCalculateRequest.Product(
            item.getBookId().getValue(),
            properties.getDefaultWidth(),
            properties.getDefaultHeight(),
            properties.getDefaultLength(),
            weightInKg.doubleValue(),
            item.getUnitPrice().getAmount(),
            item.getQuantity()
        );
    }

    /**
     * Normaliza as opções retornadas pela API para o formato do domínio.
     */
    private List<ShippingOption> normalizeOptions(List<MelhorEnvioCalculateResponse> responses) {
        return responses.stream()
            .map(this::convertToShippingOption)
            .toList();
    }

    /**
     * Converte response da API para ShippingOption do domínio.
     */
    private ShippingOption convertToShippingOption(MelhorEnvioCalculateResponse response) {
        return ShippingOption.create(
            extractServiceCode(response.name()),
            response.name(),
            Money.brl(response.getFinalPrice()),
            response.getFinalDeliveryTime(),
            response.company().name(),
            response.id()
        );
    }

    /**
     * Extrai código do serviço a partir do nome.
     * Ex: "PAC" de "PAC - Correios"
     */
    private String extractServiceCode(String name) {
        if (name == null || name.isBlank()) {
            return "UNKNOWN";
        }

        var parts = name.split("-");
        return parts[0].trim().toUpperCase();
    }
}

