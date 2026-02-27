package com.koerber.order.service;

import com.koerber.order.client.InventoryClient;
import com.koerber.order.dto.OrderRequest;
import com.koerber.order.dto.OrderResponse;
import com.koerber.order.entity.Order;
import com.koerber.order.repository.OrderRepository;
import com.koerber.order.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private InventoryClient inventoryClient;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private OrderServiceImpl service;

    @Test
    public void testPlaceOrder() {
        OrderRequest request = new OrderRequest();
        request.setProductId(1002L);
        request.setQuantity(3);

        Order savedOrder = new Order();
        savedOrder.setOrderId(1L);
        savedOrder.setProductId(1002L);
        savedOrder.setProductName("Smartphone");
        savedOrder.setQuantity(3);
        savedOrder.setStatus("PLACED");

        when(restTemplate.getForObject(anyString(), any())).thenReturn(new Object());
        when(orderRepository.save(any())).thenReturn(savedOrder);

        OrderResponse response = service.placeOrder(request);

        assertNotNull(response);
        assertEquals(1002L, response.getProductId());
        assertEquals(3, response.getQuantity());
        assertEquals("PLACED", response.getStatus());
        assertNotNull(response.getReservedFromBatchIds());
        verify(inventoryClient, times(1)).reserveInventory(1L, 3);
    }
}

