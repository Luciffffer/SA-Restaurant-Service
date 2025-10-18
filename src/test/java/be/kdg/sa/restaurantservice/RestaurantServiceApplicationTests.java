package be.kdg.sa.restaurantservice;

import be.kdg.sa.restaurantservice.config.TestSecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestSecurityConfig.class)
class RestaurantServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
