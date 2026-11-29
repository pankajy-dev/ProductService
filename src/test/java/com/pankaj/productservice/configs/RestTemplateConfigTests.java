package com.pankaj.productservice.configs;

import com.pankaj.productservice.dtos.FakeStoreProductDto;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class RestTemplateConfigTests {
    @Test
    void readsFakeStoreProductJson() {
        RestTemplate restTemplate = new RestTemplateConfig().getRestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        server.expect(requestTo("https://example.test/products/1"))
                .andRespond(withSuccess("""
                        {"id":1,"title":"Product","price":12.5}
                        """, MediaType.APPLICATION_JSON));

        FakeStoreProductDto product = restTemplate.getForObject(
                "https://example.test/products/1", FakeStoreProductDto.class);

        assertThat(product).isNotNull();
        assertThat(product.getTitle()).isEqualTo("Product");
        assertThat(product.getPrice()).isEqualTo(12.5);
        server.verify();
    }
}
