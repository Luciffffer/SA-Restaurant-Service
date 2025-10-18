package be.kdg.sa.restaurantservice.util;

import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public abstract class TestHelper {

    public static UUID createTestRestaurant(MockMvc mockMvc, String ownerId) throws Exception {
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
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(restaurantJson))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();

        return extractIdFromResponse(response);
    }

    public static UUID createTestDish(MockMvc mockMvc, UUID restaurantId, String ownerId) throws Exception {
        String dishJson = """
                {
                    "name": "Test Dish",
                    "description": "A delicious test dish.",
                    "price": 9.99,
                    "imageUrl": "https://test.com/dish.jpg"
                }
                """;

        var result = mockMvc.perform(post("/api/restaurants/{restaurantId}/dishes", restaurantId)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(new SimpleGrantedAuthority("ROLE_owner")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dishJson))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();

        return extractIdFromResponse(response);
    }

    private static UUID extractIdFromResponse(String response) {
        String idString = response.split("\"id\":\"")[1].split("\"")[0];
        return UUID.fromString(idString);
    }

    public static String generateRandomUserId() {
        return UUID.randomUUID().toString();
    }

}
