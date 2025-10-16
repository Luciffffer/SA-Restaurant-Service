package be.kdg.sa.restaurantservice.api.restaurant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecuredRestaurantRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Get all restaurants

    @Test
    void shouldGetAllRestaurants() throws Exception {
        mockMvc.perform(get("/api/restaurants"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    // Add a restaurant

    @Test
    void shouldAddRestaurant() throws Exception {
        // Arrange
        String newRestaurantJson = """
                {
                	"name": "Burger King",
                    "logoUrl": "https://logo.test/test",
                    "coverImageUrl": "https://cover.test/test",
                    "contactEmail": "help@burgerking.com",
                    "type": "0",
                    "address": {
                        "street": "Antwerpenstraat",
                        "number": "128",
                        "city": "Antwerp",
                        "postalCode": "6969",
                        "country": "Belgium"
                    },
                    "schedule": {
                        "tuesday": [
                            {
                                "open": "09:00",
                                "close": "12:00"
                            },
                            {
                                "open": "13:00",
                                "close": "18:00"
                            }
                        ],
                        "monday": [
                            {
                                "open": "09:30",
                                "close": "17:00"
                            }
                        ]
                    }
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/api/restaurants")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newRestaurantJson))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Burger King"))
                .andExpect(jsonPath("$.logoUrl").value("https://logo.test/test"))
                .andExpect(jsonPath("$.coverImageUrl").value("https://cover.test/test"))
                .andExpect(jsonPath("$.contactEmail").value("help@burgerking.com"))
                .andExpect(jsonPath("$.type").value("SNACKBAR"))
                .andExpect(jsonPath("$.address.street").value("Antwerpenstraat"))
                .andExpect(jsonPath("$.address.number").value("128"))
                .andExpect(jsonPath("$.address.city").value("Antwerp"))
                .andExpect(jsonPath("$.address.postalCode").value("6969"))
                .andExpect(jsonPath("$.address.country").value("Belgium"))
                .andExpect(jsonPath("$.schedule.MONDAY[0].open").value("09:30"))
                .andExpect(jsonPath("$.schedule.MONDAY[0].close").value("17:00"))
                .andExpect(jsonPath("$.schedule.TUESDAY[0].open").value("09:00"))
                .andExpect(jsonPath("$.schedule.TUESDAY[0].close").value("12:00"))
                .andExpect(jsonPath("$.schedule.TUESDAY[1].open").value("13:00"))
                .andExpect(jsonPath("$.schedule.TUESDAY[1].close").value("18:00"));
    }

    @Test
    void shouldReturnBadRequestWhenAddingInvalidRestaurant() throws Exception {
        // Arrange
        String newRestaurantJson = """
                {
                	"name": "",
                    "logoUrl": "invalid-url",
                    "contactEmail": "not-an-email",
                    "type": "5",
                    "address": {
                        "street": "",
                        "number": "",
                        "city": "",
                        "postalCode": "",
                        "country": ""
                    },
                    "schedule": {}
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/api/restaurants")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newRestaurantJson))
                .andExpect(status().isBadRequest());
    }

    // Get dishes of a restaurant

    @Test
    void shouldGetRestaurantDishes() throws Exception {
        // Arrange
        var restaurantId = createTestRestaurant();

        // Act & Assert
        mockMvc.perform(get("/api/restaurants/{restaurantId}/dishes", restaurantId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.restaurantId").value(restaurantId.toString()))
                .andExpect(jsonPath("$.dishes").isArray())
                .andExpect(jsonPath("$.dishes").isEmpty());
    }

    // Add dish to a restaurant

    @Test
    void shouldAddDishToRestaurant() throws Exception {
        // Arrange
        var restaurantId = createTestRestaurant();

        String newDishJson = """
                {
                    "name": "Cheeseburger",
                    "description": "A delicious cheeseburger with lettuce, tomato, and cheese.",
                    "price": 8.99,
                    "imageUrl": "https://test.com/cheeseburger.jpg"
                }
                """;

        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes", restaurantId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(newDishJson))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.draft.name").value("Cheeseburger"))
                .andExpect(jsonPath("$.draft.description").value("A delicious cheeseburger with lettuce, tomato, and cheese."))
                .andExpect(jsonPath("$.draft.price").value(8.99))
                .andExpect(jsonPath("$.draft.imageUrl").value("https://test.com/cheeseburger.jpg"))
                .andExpect(jsonPath("$.published").isEmpty());
    }

    @Test
    void shouldReturnBadRequestWhenAddingInvalidDish() throws Exception {
        // Arrange
        var restaurantId = createTestRestaurant();

        String newDishJson = """
                {
                    "name": "",
                    "description": "",
                    "price": -5,
                    "imageUrl": "invalid-url"
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes", restaurantId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newDishJson))
                .andExpect(status().isBadRequest());
    }

    // Update dish draft

    @Test
    void shouldUpdateDishDraft() throws Exception {
        // Arrange
        var restaurantId = createTestRestaurant();
        var dishId = createTestDish(restaurantId);

        String updatedDishJson = """
                {
                    "name": "Double Cheeseburger",
                    "description": "A double delicious cheeseburger with extra cheese.",
                    "price": 10.99,
                    "imageUrl": "https://test.com/double_cheeseburger.jpg"
                }
                """;

        // Act & Assert
        mockMvc.perform(patch("/api/restaurants/{restaurantId}/dishes/{dishId}/draft", restaurantId, dishId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedDishJson))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(dishId.toString()))
                .andExpect(jsonPath("$.draft.name").value("Double Cheeseburger"))
                .andExpect(jsonPath("$.draft.description").value("A double delicious cheeseburger with extra cheese."))
                .andExpect(jsonPath("$.draft.price").value(10.99))
                .andExpect(jsonPath("$.draft.imageUrl").value("https://test.com/double_cheeseburger.jpg"));
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingDishWithInvalidData() throws Exception {
        // Arrange
        var restaurantId = createTestRestaurant();
        var dishId = createTestDish(restaurantId);

        String updatedDishJson = """
                {
                    "name": "",
                    "description": "",
                    "price": -10,
                    "imageUrl": "invalid-url"
                }
                """;

        // Act & Assert
        mockMvc.perform(patch("/api/restaurants/{restaurantId}/dishes/{dishId}/draft", restaurantId, dishId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedDishJson))
                .andExpect(status().isBadRequest());
    }

    // Publish dish

    @Test
    void shouldPublishDish() throws Exception {
        // Arrange
        var restaurantId = createTestRestaurant();
        var dishId = createTestDish(restaurantId);

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/{dishId}/publish", restaurantId, dishId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(dishId.toString()))
                .andExpect(jsonPath("$.published").isNotEmpty())
                .andExpect(jsonPath("$.draft").isEmpty());
    }

    // Unpublish dish

    @Test
    void shouldUnpublishDish() throws Exception {
        // Arrange
        var restaurantId = createTestRestaurant();
        var dishId = createTestDish(restaurantId);

        // First, publish the dish
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/{dishId}/publish", restaurantId, dishId))
                .andExpect(status().isOk());

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/{dishId}/unpublish", restaurantId, dishId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(dishId.toString()))
                .andExpect(jsonPath("$.draft").isNotEmpty())
                .andExpect(jsonPath("$.published").isEmpty());
    }

    // Publish all dishes

    @Test
    void shouldPublishAllDishes() throws Exception {
        // Arrange
        var restaurantId = createTestRestaurant();
        var dishId1 = createTestDish(restaurantId);
        var dishId2 = createTestDish(restaurantId);

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/publish-all", restaurantId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.restaurantId").value(restaurantId.toString()))
                .andExpect(jsonPath("$.draftCount").value(0))
                .andExpect(jsonPath("$.dishes").isArray())
                .andExpect(jsonPath("$.dishes[0].id").value(dishId1.toString()))
                .andExpect(jsonPath("$.dishes[0].published").isNotEmpty())
                .andExpect(jsonPath("$.dishes[0].draft").isEmpty())
                .andExpect(jsonPath("$.dishes[1].id").value(dishId2.toString()))
                .andExpect(jsonPath("$.dishes[1].published").isNotEmpty())
                .andExpect(jsonPath("$.dishes[1].draft").isEmpty());
    }

    // Mark dish out of stock

    @Test
    void shouldMarkDishOutOfStock() throws Exception {
        // Arrange
        var restaurantId = createTestRestaurant();
        var dishId = createTestDish(restaurantId);

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/{dishId}/out-of-stock", restaurantId, dishId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(dishId.toString()))
                .andExpect(jsonPath("$.outOfStock").value(true));
    }

    // Mark back in stock

    @Test
    void shouldMarkDishBackInStock() throws Exception {
        // Arrange
        var restaurantId = createTestRestaurant();
        var dishId = createTestDish(restaurantId);

        // First, mark the dish out of stock
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/{dishId}/out-of-stock", restaurantId, dishId))
                .andExpect(status().isOk());

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/{dishId}/back-in-stock", restaurantId, dishId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(dishId.toString()))
                .andExpect(jsonPath("$.outOfStock").value(false));
    }

    // Edge Cases and Error Handling

    @Test
    void shouldReturnNotFoundForNonExistentRestaurant() throws Exception {
        // Arrange
        var nonExistentRestaurantId = UUID.randomUUID();

        // Act & Assert
        mockMvc.perform(get("/api/restaurants/{restaurantId}/dishes", nonExistentRestaurantId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnNotFoundForNonExistentDish() throws Exception {
        // Arrange
        var restaurantId = createTestRestaurant();
        var nonExistentDishId = UUID.randomUUID();

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/{dishId}/publish", restaurantId, nonExistentDishId))
                .andExpect(status().isNotFound());
    }

    // Helpers

    private UUID createTestRestaurant() throws Exception {
        String restaurantJson = """
            {
                "name": "Test Restaurant",
                "logoUrl": "https://test.com/logo",
                "coverImageUrl": "https://test.com/cover",
                "contactEmail": "test@restaurant.com",
                "type": "0",
                "address": {
                    "street": "Test Street",
                    "number": "123",
                    "city": "Test City",
                    "postalCode": "1234",
                    "country": "Belgium"
                },
                "schedule": {
                    "monday": [{"open": "09:00", "close": "17:00"}]
                }
            }
            """;

        var result = mockMvc.perform(post("/api/restaurants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(restaurantJson))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();

        return extractIdFromResponse(response);
    }

    private UUID createTestDish(UUID restaurantId) throws Exception {
        String dishJson = """
                {
                    "name": "Test Dish",
                    "description": "A delicious test dish.",
                    "price": 9.99,
                    "imageUrl": "https://test.com/dish.jpg"
                }
                """;

        var result = mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes", restaurantId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dishJson))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();

        return extractIdFromResponse(response);
    }

    private UUID extractIdFromResponse(String response) {
        String idString = response.split("\"id\":\"")[1].split("\"")[0];
        return UUID.fromString(idString);
    }
}