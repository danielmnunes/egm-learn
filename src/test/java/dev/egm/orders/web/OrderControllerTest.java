package dev.egm.orders.web;

import dev.egm.orders.domain.Order;
import dev.egm.orders.service.OrderNotFoundException;
import dev.egm.orders.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void rejectsInvalidCreateOrderPayload() throws Exception {
        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "",
                                  "amountCents": -10,
                                  "currency": "BR"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    void returnsProblemDetailWhenOrderNotFound() throws Exception {
        UUID missingId = UUID.randomUUID();
        when(orderService.getOrder(missingId)).thenThrow(new OrderNotFoundException(missingId));

        mockMvc.perform(get("/api/v1/orders/{id}", missingId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Order Not Found"));
    }

    @Test
    void confirmsOrder() throws Exception {
        UUID orderId = UUID.randomUUID();
        var confirmed = new Order("cust-42", 2500L, "BRL");
        confirmed.confirm();
        when(orderService.confirmOrder(orderId)).thenReturn(confirmed);

        mockMvc.perform(post("/api/v1/orders/{id}/confirm", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value("cust-42"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }
}
