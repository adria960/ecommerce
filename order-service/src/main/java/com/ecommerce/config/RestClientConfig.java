package com.ecommerce.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean("productRestClient")
    public RestClient productRestClient(
            RestClient.Builder builder,
            @Value("${product.service.url}") String baseUrl) {

        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory())
                .build();
    }

    @Bean("inventoryRestClient")
    public RestClient inventoryRestClient(
            RestClient.Builder builder,
            @Value("${inventory.service.url}") String baseUrl) {

        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory())
                .build();
    }

    /**
     *
     * @return SimpleClientHttpRequestFactory
     */
    private SimpleClientHttpRequestFactory requestFactory() {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);

        return factory;
    }
}