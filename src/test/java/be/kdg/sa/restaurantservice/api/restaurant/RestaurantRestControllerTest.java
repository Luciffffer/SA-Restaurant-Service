package be.kdg.sa.restaurantservice.api.restaurant;

import be.kdg.sa.restaurantservice.config.TestSecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static be.kdg.sa.restaurantservice.util.TestHelper.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSecurityConfig.class)
class RestaurantRestControllerTest {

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
        var ownerId = generateRandomUserId();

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
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner")))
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
        var ownerId = generateRandomUserId();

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
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner")))
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newRestaurantJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnUnauthorizedWhenAddingRestaurantWithoutAuth() throws Exception {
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
                .andExpect(status().isUnauthorized());
    }

    // Get dishes of a restaurant

    @Test
    void shouldGetRestaurantDishes() throws Exception {
        // Arrange
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);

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
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);

        String newDishJson = """
                {
                    "name": "Cheeseburger",
                    "description": "A delicious cheeseburger with lettuce, tomato, and cheese.",
                    "price": 8.99,
                    "imageUrl": "https://test.com/cheeseburger.jpg"
                }
                """;

        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes", restaurantId)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner")))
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
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);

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
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newDishJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnUnauthorizedWhenAddingDishWithNonOwnerAuth() throws Exception {
        // Arrange
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);

        String newDishJson = """
                {
                    "name": "Cheeseburger",
                    "description": "A delicious cheeseburger with lettuce, tomato, and cheese.",
                    "price": 8.99,
                    "imageUrl": "https://test.com/cheeseburger.jpg"
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes", restaurantId)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", "3abb7eed-5133-4d8e-b490-d9795f90678b"))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newDishJson))
                .andExpect(status().isForbidden());
    }

    // Update dish draft

    @Test
    void shouldUpdateDishDraft() throws Exception {
        // Arrange
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);
        var dishId = createTestDish(mockMvc, restaurantId, ownerId);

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
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner")))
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
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);
        var dishId = createTestDish(mockMvc, restaurantId, ownerId);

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
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedDishJson))
                .andExpect(status().isBadRequest());
    }

    // Publish dish

    @Test
    void shouldPublishDish() throws Exception {
        // Arrange
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);
        var dishId = createTestDish(mockMvc, restaurantId, ownerId);

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/{dishId}/publish", restaurantId, dishId)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                            .authorities(new SimpleGrantedAuthority("ROLE_owner"))))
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
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);
        var dishId = createTestDish(mockMvc, restaurantId, ownerId);

        // First, publish the dish
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/{dishId}/publish", restaurantId, dishId)
                .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner"))))
                .andExpect(status().isOk());

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/{dishId}/unpublish", restaurantId, dishId)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner"))))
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
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);
        var dishId1 = createTestDish(mockMvc, restaurantId, ownerId);
        var dishId2 = createTestDish(mockMvc, restaurantId, ownerId);

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/publish-all", restaurantId)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner"))))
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
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);
        var dishId = createTestDish(mockMvc, restaurantId, ownerId);

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/{dishId}/out-of-stock", restaurantId, dishId)
                .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner"))))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(dishId.toString()))
                .andExpect(jsonPath("$.outOfStock").value(true));
    }

    // Mark back in stock

    @Test
    void shouldMarkDishBackInStock() throws Exception {
        // Arrange
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);
        var dishId = createTestDish(mockMvc, restaurantId, ownerId);

        // First, mark the dish out of stock
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/{dishId}/out-of-stock", restaurantId, dishId)
                .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner"))))
                .andExpect(status().isOk());

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/{dishId}/back-in-stock", restaurantId, dishId)
                .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner"))))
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
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);
        var nonExistentDishId = UUID.randomUUID();

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes/{dishId}/publish", restaurantId, nonExistentDishId)
                .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner"))))
                .andExpect(status().isNotFound());
    }

}