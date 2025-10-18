package be.kdg.sa.restaurantservice.api.publicationschedule;

import be.kdg.sa.restaurantservice.config.TestSecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import static be.kdg.sa.restaurantservice.util.TestHelper.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSecurityConfig.class)
public class PublicationScheduleRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Get all publication schedules for a specific restaurant

    @Test
    void shouldGetAllPublicationSchedulesForRestaurant() throws Exception {
        // Arrange
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);

        // Act & Assert
        mockMvc.perform(get("/api/restaurants/{restaurantId}/publication-schedules", restaurantId)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(() -> "ROLE_owner")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldReturnForbiddenWhenUserIsNotOwner() throws Exception {
        // Arrange
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);
        var otherUserId = generateRandomUserId();

        // Act & Assert
        mockMvc.perform(get("/api/restaurants/{restaurantId}/publication-schedules", restaurantId)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", otherUserId))
                                .authorities(() -> "ROLE_owner")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnUnauthorizedWhenNoJwtProvided() throws Exception {
        // Arrange
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);

        // Act & Assert
        mockMvc.perform(get("/api/restaurants/{restaurantId}/publication-schedules", restaurantId))
                .andExpect(status().isUnauthorized());
    }

    // Add publication schedule

    @Test
    void shouldAddPublicationScheduleForRestaurant() throws Exception {
        // Arrange
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);
        var dishId2 = createTestDish(mockMvc, restaurantId, ownerId);
        var dishId = createTestDish(mockMvc, restaurantId, ownerId);

        var futureDate = LocalDateTime.now().plusDays(1);
        var formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        var formattedFutureDate = futureDate.format(formatter);

        var publicationScheduleJson = """
                {
                    "dishIds": ["%s", "%s"],
                    "publishAt": "%s"
                }
                """.formatted(dishId.toString(), dishId2.toString(), formattedFutureDate);

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/publication-schedules", restaurantId)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(() -> "ROLE_owner"))
                        .contentType("application/json")
                        .content(publicationScheduleJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publishAt").value(formattedFutureDate))
                .andExpect(jsonPath("$.restaurantId").value(restaurantId.toString()))
                .andExpect(jsonPath("$.dishIds").isArray())
                .andExpect(jsonPath("$.dishIds[0]").value(dishId.toString()))
                .andExpect(jsonPath("$.dishIds[1]").value(dishId2.toString()));
    }

    @Test
    void shouldReturnBadRequestWhenPublishAtIsInThePast() throws Exception {
        // Arrange
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);
        var dishId = createTestDish(mockMvc, restaurantId, ownerId);

        var pastDate = LocalDateTime.now().minusDays(1);
        var formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        var formattedPastDate = pastDate.format(formatter);

        var publicationScheduleJson = """
                {
                    "dishIds": ["%s"],
                    "publishAt": "%s"
                }
                """.formatted(dishId.toString(), formattedPastDate);

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/publication-schedules", restaurantId)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(() -> "ROLE_owner"))
                        .contentType("application/json")
                        .content(publicationScheduleJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnForbiddenWhenAddingScheduleByNonOwner() throws Exception {
        // Arrange
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);
        var otherUserId = generateRandomUserId();
        var dishId = createTestDish(mockMvc, restaurantId, ownerId);

        var futureDate = LocalDateTime.now().plusDays(1);
        var formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        var formattedFutureDate = futureDate.format(formatter);

        var publicationScheduleJson = """
                {
                    "dishIds": ["%s"],
                    "publishAt": "%s"
                }
                """.formatted(dishId.toString(), formattedFutureDate);

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/publication-schedules", restaurantId)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", otherUserId))
                                .authorities(() -> "ROLE_owner"))
                        .contentType("application/json")
                        .content(publicationScheduleJson))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnNotFoundWhenAddingScheduleForNonExistentDish() throws Exception {
        // Arrange
        var ownerId = generateRandomUserId();
        var restaurantId = createTestRestaurant(mockMvc, ownerId);
        var nonExistentDishId = UUID.randomUUID();

        var futureDate = LocalDateTime.now().plusDays(1);
        var formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        var formattedFutureDate = futureDate.format(formatter);

        var publicationScheduleJson = """
                {
                    "dishIds": ["%s"],
                    "publishAt": "%s"
                }
                """.formatted(nonExistentDishId.toString(), formattedFutureDate);

        // Act & Assert
        mockMvc.perform(post("/api/restaurants/{restaurantId}/publication-schedules", restaurantId)
                        .with(jwt().jwt(jwt -> jwt.claim("sub", ownerId))
                                .authorities(() -> "ROLE_owner"))
                        .contentType("application/json")
                        .content(publicationScheduleJson))
                .andExpect(status().isNotFound());
    }

}
