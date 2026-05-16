package com.example.cardsmbb.Service;

import com.example.cardsmbb.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ExternalApiService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${thirdparty.api.url}")
    private String thirdPartyExchangeRateApiUrl;

    public Object getExchangeRates(String baseCurrency) {
        log.info("Calling exchange rate API for: {}", baseCurrency);

        try {
//            String url = String.format("https://api.exchangerate-api.com/v4/latest/%s", baseCurrency);
            String url = thirdPartyExchangeRateApiUrl + baseCurrency;
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            log.info("Real exchange rate API called successfully");
            return response;

        } catch (RestClientException e) {
            log.error("Failed to call exchange rate API: {}", e.getMessage());
            throw new RuntimeException("Exchange rate service unavailable: " + e.getMessage());
        }
    }
}
