package com.shop1c.service;

import com.shop1c.entity.Users;
import com.shop1c.entity.dto.ProductDto;
import com.shop1c.repository.ProductRepository;
import com.shop1c.repository.UsersRepository;
import com.shop1c.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private RestClient oneCRestClient;

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private RestClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private RestClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    @InjectMocks
    private ProductServiceImpl productService;


    @Test
    void getProductsFrom1C_shouldReturnProductsForCustomer() {

        Long userId = 1L;

        Users user = Users.builder()
                .id(userId)
                .code1C("CUST001")
                .name1C("Customer")
                .build();

        ProductDto product1 = ProductDto.builder()
                .productCode("P001")
                .productName("Product 1")
                .price(new BigDecimal("100.00"))
                .stock(new BigDecimal("10"))
                .build();

        ProductDto product2 = ProductDto.builder()
                .productCode("P002")
                .productName("Product 2")
                .price(new BigDecimal("200.00"))
                .stock(new BigDecimal("5"))
                .build();

        when(usersRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(oneCRestClient.get())
                .thenReturn(requestHeadersUriSpec);

        when(requestHeadersUriSpec.uri(any(Function.class)))
                .thenReturn(requestHeadersSpec);

        when(requestHeadersSpec.retrieve())
                .thenReturn(responseSpec);

        when(responseSpec.body(ProductDto[].class))
                .thenReturn(new ProductDto[]{
                        product1,
                        product2
                });

        List<ProductDto> result =
                productService.getProductsFrom1C(userId);

        assertThat(result)
                .hasSize(2);

        assertThat(result.get(0).getProductCode())
                .isEqualTo("P001");

        assertThat(result.get(0).getProductName())
                .isEqualTo("Product 1");

        assertThat(result.get(0).getPrice())
                .isEqualByComparingTo("100.00");

        assertThat(result.get(0).getStock())
                .isEqualByComparingTo("10");

        assertThat(result.get(1).getProductCode())
                .isEqualTo("P002");

        verify(usersRepository)
                .findById(userId);

        verify(oneCRestClient)
                .get();
    }


    @Test
    void getProductsFrom1C_shouldReturnEmptyListWhen1CReturnsNull() {

        Long userId = 1L;

        Users user = Users.builder()
                .id(userId)
                .code1C("CUST001")
                .name1C("Customer")
                .build();

        when(usersRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(oneCRestClient.get())
                .thenReturn(requestHeadersUriSpec);

        when(requestHeadersUriSpec.uri(any(Function.class)))
                .thenReturn(requestHeadersSpec);

        when(requestHeadersSpec.retrieve())
                .thenReturn(responseSpec);

        when(responseSpec.body(ProductDto[].class))
                .thenReturn(null);

        List<ProductDto> result =
                productService.getProductsFrom1C(userId);

        assertThat(result)
                .isEmpty();

        verify(usersRepository)
                .findById(userId);

        verify(oneCRestClient)
                .get();
    }


    @Test
    void getProductsFrom1C_shouldThrowExceptionWhenUserNotFound() {

        Long userId = 999L;

        when(usersRepository.findById(userId))
                .thenReturn(Optional.empty());

        RuntimeException exception =
                assertThrows(
                        RuntimeException.class,
                        () -> productService.getProductsFrom1C(userId)
                );

        assertThat(exception.getMessage())
                .isEqualTo("User not found");

        verify(usersRepository)
                .findById(userId);

        verifyNoInteractions(oneCRestClient);
    }

}
