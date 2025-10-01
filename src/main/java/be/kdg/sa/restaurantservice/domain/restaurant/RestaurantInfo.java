package be.kdg.sa.restaurantservice.domain.restaurant;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

@ValueObject
public record RestaurantInfo(
        String name,
        Address address,
        String contactEmail,
        String logoUrl,
        String coverImageUrl,
        RestaurantType type
) {
    public static class Builder {
        private String name;
        private Address address;
        private String contactEmail;
        private String logoUrl;
        private String coverImageUrl;
        private RestaurantType type;

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        public Builder setAddress(Address address) {
            this.address = address;
            return this;
        }

        public Builder setContactEmail(String contactEmail) {
            this.contactEmail = contactEmail;
            return this;
        }

        public Builder setLogoUrl(String logoUrl) {
            this.logoUrl = logoUrl;
            return this;
        }

        public Builder setType(RestaurantType type) {
            this.type = type;
            return this;
        }

        public Builder setCoverImageUrl(String coverImageUrl) {
            this.coverImageUrl = coverImageUrl;
            return this;
        }

        public RestaurantInfo build() {
            // Validation
            Assert.hasText(name, "Name is required");
            Assert.notNull(address, "Address is required");
            Assert.hasText(contactEmail, "Contact email is required");
            Assert.notNull(type, "Restaurant type is required");
            Assert.hasText(logoUrl, "Logo url is required");
            Assert.hasText(coverImageUrl, "Cover image url is required");

            return new RestaurantInfo(name, address, contactEmail, logoUrl, coverImageUrl, type);
        }
    }
}
