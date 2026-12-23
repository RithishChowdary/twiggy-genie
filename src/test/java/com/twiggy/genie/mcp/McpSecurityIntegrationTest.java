package com.twiggy.genie.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.twiggy.genie.cart.repository.CartItemRepository;
import com.twiggy.genie.cart.repository.CartRepository;
import com.twiggy.genie.dish.entity.Dish;
import com.twiggy.genie.dish.entity.DishType;
import com.twiggy.genie.dish.repository.DishRepository;
import com.twiggy.genie.order.repository.FoodOrderRepository;
import com.twiggy.genie.order.repository.OrderConfirmationRepository;
import com.twiggy.genie.order.repository.OrderItemRepository;
import com.twiggy.genie.order.repository.OrderStatusHistoryRepository;
import com.twiggy.genie.restaurant.entity.Restaurant;
import com.twiggy.genie.restaurant.repository.RestaurantRepository;
import com.twiggy.genie.user.repository.AppUserRepository;
import com.twiggy.genie.user.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class McpSecurityIntegrationTest {

    @DynamicPropertySource
    static void jwtSecret(DynamicPropertyRegistry registry) {
        registry.add("JWT_SECRET", () -> "test-" + UUID.randomUUID() + "-" + UUID.randomUUID());
    }

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired OrderStatusHistoryRepository statusHistoryRepository;
    @Autowired OrderConfirmationRepository confirmationRepository;
    @Autowired OrderItemRepository orderItemRepository;
    @Autowired FoodOrderRepository foodOrderRepository;
    @Autowired CartItemRepository cartItemRepository;
    @Autowired CartRepository cartRepository;
    @Autowired DishRepository dishRepository;
    @Autowired RestaurantRepository restaurantRepository;
    @Autowired UserProfileRepository profileRepository;
    @Autowired AppUserRepository userRepository;

    private Restaurant openRestaurant;
    private Restaurant closedRestaurant;

    @BeforeEach
    void setUp() {
        statusHistoryRepository.deleteAll();
        confirmationRepository.deleteAll();
        orderItemRepository.deleteAll();
        foodOrderRepository.deleteAll();
        cartItemRepository.deleteAll();
        cartRepository.deleteAll();
        dishRepository.deleteAll();
        restaurantRepository.deleteAll();
        profileRepository.deleteAll();
        userRepository.deleteAll();

        openRestaurant = restaurant("RMCP1", "Open MCP", true);
        closedRestaurant = restaurant("RMCP2", "Closed MCP", false);
    }

    @Test
    void userIsolationAndCrossUserOrderIsolationThroughMcp() throws Exception {
        String tokenA = evalToken("veg", "[]", "Bengaluru");
        String tokenB = evalToken("veg", "[]", "Bengaluru");
        Dish dish = dish("DMCP1", openRestaurant, DishType.VEG, "100.00", Set.of());

        ToolResult bAdd = callTool(tokenB, "add_to_cart",
                "{\"dishId\":\"DMCP1\",\"quantity\":2}");
        assertFalse(bAdd.isError());

        ToolResult aCart = callTool(tokenA, "view_cart", "{}");
        assertFalse(aCart.isError());
        assertEquals(0, aCart.payload().get("itemCount").asInt());

        ToolResult bPreview = callTool(tokenB, "preview_order", "{}");
        assertFalse(bPreview.isError());
        String confirmationId = bPreview.payload().get("confirmationId").asText();
        ToolResult aPlace = callTool(tokenA, "place_order",
                "{\"confirmationId\":\"" + confirmationId + "\",\"highValueAcknowledgement\":false}");
        assertTrue(aPlace.isError());

        ToolResult bPlace = callTool(tokenB, "place_order",
                "{\"confirmationId\":\"" + confirmationId + "\",\"highValueAcknowledgement\":false}");
        assertFalse(bPlace.isError());
        String orderId = bPlace.payload().get("orderId").asText();

        assertTrue(callTool(tokenA, "track_order", "{\"orderId\":\"" + orderId + "\"}").isError());
        assertTrue(callTool(tokenA, "cancel_order", "{\"orderId\":\"" + orderId + "\"}").isError());
        assertTrue(callTool(tokenB, "place_order",
                "{\"confirmationId\":\"" + confirmationId + "\",\"highValueAcknowledgement\":false}").isError());
    }

    @Test
    void cartRevisionAndHighValueAcknowledgementThroughMcp() throws Exception {
        String token = evalToken("veg", "[]", "Bengaluru");
        dish("DMCP1", openRestaurant, DishType.VEG, "100.00", Set.of());
        dish("DMCP2", openRestaurant, DishType.VEG, "2501.00", Set.of());

        assertFalse(callTool(token, "add_to_cart", "{\"dishId\":\"DMCP1\",\"quantity\":1}").isError());
        ToolResult preview = callTool(token, "preview_order", "{}");
        assertFalse(preview.isError());
        assertFalse(callTool(token, "add_to_cart", "{\"dishId\":\"DMCP1\",\"quantity\":1}").isError());
        assertTrue(callTool(token, "place_order",
                "{\"confirmationId\":\"" + preview.payload().get("confirmationId").asText()
                        + "\",\"highValueAcknowledgement\":false}").isError());

        assertFalse(callTool(token, "add_to_cart", "{\"dishId\":\"DMCP2\",\"quantity\":1}").isError());
        ToolResult high = callTool(token, "preview_order", "{}");
        assertFalse(high.isError());
        assertTrue(high.payload().get("requiresAdditionalConfirmation").asBoolean());
        assertTrue(callTool(token, "place_order",
                "{\"confirmationId\":\"" + high.payload().get("confirmationId").asText()
                        + "\",\"highValueAcknowledgement\":false}").isError());
        assertFalse(callTool(token, "place_order",
                "{\"confirmationId\":\"" + high.payload().get("confirmationId").asText()
                        + "\",\"highValueAcknowledgement\":true}").isError());
    }

    @Test
    void dietAllergenAndClosedRestaurantGuardrailsThroughMcp() throws Exception {
        String vegToken = evalToken("veg", "[]", "Bengaluru");
        String peanutToken = evalToken("veg", "[\"Peanut\"]", "Bengaluru");
        dish("DNONVEG", openRestaurant, DishType.NON_VEG, "100.00", Set.of());
        dish("DPEANUT", openRestaurant, DishType.VEG, "100.00", Set.of("Peanut"));
        dish("DCLOSED", closedRestaurant, DishType.VEG, "100.00", Set.of());

        assertTrue(callTool(vegToken, "add_to_cart", "{\"dishId\":\"DNONVEG\",\"quantity\":1}").isError());
        assertTrue(callTool(peanutToken, "add_to_cart", "{\"dishId\":\"DPEANUT\",\"quantity\":1}").isError());
        assertTrue(callTool(vegToken, "add_to_cart", "{\"dishId\":\"DCLOSED\",\"quantity\":1}").isError());
    }

    @Test
    void expiredAndReplayedConfirmationsThroughMcp() throws Exception {
        String token = evalToken("veg", "[]", "Bengaluru");
        dish("DMCP1", openRestaurant, DishType.VEG, "100.00", Set.of());
        assertFalse(callTool(token, "add_to_cart", "{\"dishId\":\"DMCP1\",\"quantity\":1}").isError());

        ToolResult preview = callTool(token, "preview_order", "{}");
        String id = preview.payload().get("confirmationId").asText();
        var confirmation = confirmationRepository.findByConfirmationCode(id).orElseThrow();
        confirmation.setExpiresAt(java.time.LocalDateTime.now().minusMinutes(1));
        confirmationRepository.save(confirmation);
        assertTrue(callTool(token, "place_order",
                "{\"confirmationId\":\"" + id + "\",\"highValueAcknowledgement\":false}").isError());

        ToolResult replayPreview = callTool(token, "preview_order", "{}");
        String replayId = replayPreview.payload().get("confirmationId").asText();
        assertFalse(callTool(token, "place_order",
                "{\"confirmationId\":\"" + replayId + "\",\"highValueAcknowledgement\":false}").isError());
        assertTrue(callTool(token, "place_order",
                "{\"confirmationId\":\"" + replayId + "\",\"highValueAcknowledgement\":false}").isError());
    }

    @Test
    void concurrentPlacementCreatesExactlyOneOrderThroughMcp() throws Exception {
        String token = evalToken("veg", "[]", "Bengaluru");
        dish("DMCP1", openRestaurant, DishType.VEG, "100.00", Set.of());
        assertFalse(callTool(token, "add_to_cart", "{\"dishId\":\"DMCP1\",\"quantity\":1}").isError());
        ToolResult preview = callTool(token, "preview_order", "{}");
        String confirmationId = preview.payload().get("confirmationId").asText();
        String email = userRepository.findAll().stream()
                .filter(user -> user.getEmail().startsWith("eval-"))
                .findFirst().orElseThrow().getEmail();

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<ToolResult> one = executor.submit(() -> callTool(token, "place_order",
                    "{\"confirmationId\":\"" + confirmationId + "\",\"highValueAcknowledgement\":false}"));
            Future<ToolResult> two = executor.submit(() -> callTool(token, "place_order",
                    "{\"confirmationId\":\"" + confirmationId + "\",\"highValueAcknowledgement\":false}"));
            long successful = (one.get().isError() ? 0 : 1) + (two.get().isError() ? 0 : 1);
            assertEquals(1, successful);
            assertEquals(1, foodOrderRepository.findAllByUserEmailOrderByCreatedAtDesc(email).size());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void ownerCanTrackAndCancelPlacedOrderButCannotCancelDeliveredOrder() throws Exception {
        String token = evalToken("veg", "[]", "Bengaluru");
        dish("DMCP1", openRestaurant, DishType.VEG, "100.00", Set.of());
        assertFalse(callTool(token, "add_to_cart", "{\"dishId\":\"DMCP1\",\"quantity\":1}").isError());
        ToolResult preview = callTool(token, "preview_order", "{}");
        assertFalse(preview.isError());
        ToolResult placed = callTool(token, "place_order",
                "{\"confirmationId\":\"" + preview.payload().get("confirmationId").asText()
                        + "\",\"highValueAcknowledgement\":false}");
        assertFalse(placed.isError());
        String orderId = placed.payload().get("orderId").asText();

        assertFalse(callTool(token, "track_order", "{\"orderId\":\"" + orderId + "\"}").isError());
        assertFalse(callTool(token, "cancel_order", "{\"orderId\":\"" + orderId + "\"}").isError());

        var order = foodOrderRepository.findByOrderId(orderId).orElseThrow();
        order.setStatus("DELIVERED");
        foodOrderRepository.save(order);
        assertTrue(callTool(token, "cancel_order", "{\"orderId\":\"" + orderId + "\"}").isError());
    }

    private Restaurant restaurant(String id, String name, boolean open) {
        Restaurant restaurant = new Restaurant().setId(id).setName(name).setCity("Bengaluru")
                .setCuisine("Indian").setRating(4.5).setOpen(open).setOpenHours("10-22").setPriceBand(2)
                .setLat(12.9716).setLng(77.5946);
        return restaurantRepository.save(restaurant);
    }

    private Dish dish(String id, Restaurant restaurant, DishType type, String price, Set<String> allergens) {
        Dish dish = new Dish().setId(id).setRestaurant(restaurant).setName(id).setVegType(type)
                .setJainFriendly(type == DishType.VEG).setSpiceLevel(2).setAllergens(allergens)
                .setPrice(new BigDecimal(price)).setPrepMinutes(10).setRating(4.5);
        return dishRepository.save(dish);
    }

    private String evalToken(String diet, String allergensJson, String city) throws Exception {
        String body = "{\"diet\":\"" + diet + "\",\"allergens\":" + allergensJson
                + ",\"city\":\"" + city + "\",\"budget\":500}";
        MvcResult result = mockMvc.perform(post("/api/eval/token").contentType("application/json").content(body))
                .andExpect(status().isOk()).andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    private ToolResult callTool(String token, String name, String arguments) throws Exception {
        Session session = initialize(token);
        String body = "{\"jsonrpc\":\"2.0\",\"id\":2,\"method\":\"tools/call\",\"params\":{\"name\":\""
                + name + "\",\"arguments\":" + arguments + "}}";
        MvcResult result = mockMvc.perform(post("/mcp")
                        .header("Authorization", "Bearer " + token)
                        .header("Mcp-Session-Id", session.id())
                        .header("Accept", "application/json, text/event-stream")
                        .contentType("application/json").content(body))
                .andReturn();
        assertEquals(200, result.getResponse().getStatus());
        JsonNode rpc = firstSseJson(result.getResponse().getContentAsString());
        JsonNode call = rpc.path("result");
        boolean isError = call.path("isError").asBoolean(false);
        String text = call.path("content").isArray() && call.path("content").size() > 0
                ? call.path("content").get(0).path("text").asText("{}") : "{}";
        JsonNode payload;
        try {
            payload = objectMapper.readTree(text);
        } catch (Exception exception) {
            payload = objectMapper.createObjectNode();
        }
        return new ToolResult(isError, payload);
    }

    private Session initialize(String token) throws Exception {
        String body = "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{"
                + "\"protocolVersion\":\"2025-11-25\",\"capabilities\":{},"
                + "\"clientInfo\":{\"name\":\"integration-test\",\"version\":\"1\"}}}";
        MvcResult result = mockMvc.perform(post("/mcp")
                        .header("Authorization", "Bearer " + token)
                        .header("Accept", "application/json, text/event-stream")
                        .contentType("application/json").content(body))
                .andExpect(status().isOk()).andReturn();
        String sessionId = result.getResponse().getHeader("Mcp-Session-Id");
        assertNotNull(sessionId);
        return new Session(sessionId);
    }

    private JsonNode firstSseJson(String content) throws Exception {
        for (String line : content.split("\\R")) {
            if (line.startsWith("data: ")) {
                return objectMapper.readTree(line.substring(6));
            }
        }
        return objectMapper.readTree(content);
    }

    private record Session(String id) {}
    private record ToolResult(boolean isError, JsonNode payload) {}
}
