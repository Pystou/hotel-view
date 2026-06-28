package com.alexpustoshila.hotel_view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.hamcrest.Matchers.hasItems;

@SpringBootTest
@AutoConfigureMockMvc
class HotelViewApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void shouldReturnAllHotelsShortInfo() throws Exception {
		mockMvc.perform(get("/property-view/hotels"))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].name").value("DoubleTree by Hilton Minsk"))
				.andExpect(jsonPath("$[0].description").value("The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms in the Belorussian capital and stunning views of Minsk city from the hotel's 20th floor ..."))
				.andExpect(jsonPath("$[0].address").value("9 Pobediteley Avenue, Minsk, 220004, Belarus"))
				.andExpect(jsonPath("$[0].phone").value("+375 17 309-80-00"));
	}

	@Test
	void shouldReturnDetailedHotelInfoById() throws Exception {
		mockMvc.perform(get("/property-view/hotels/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("DoubleTree by Hilton Minsk"))
				.andExpect(jsonPath("$.description").value("The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms in the Belorussian capital and stunning views of Minsk city from the hotel's 20th floor ..."))
				.andExpect(jsonPath("$.brand").value("Hilton"))

				.andExpect(jsonPath("$.address.houseNumber").value(9))
				.andExpect(jsonPath("$.address.street").value("Pobediteley Avenue"))
				.andExpect(jsonPath("$.address.city").value("Minsk"))
				.andExpect(jsonPath("$.address.country").value("Belarus"))
				.andExpect(jsonPath("$.address.postCode").value("220004"))

				.andExpect(jsonPath("$.contacts.phone").value("+375 17 309-80-00"))
				.andExpect(jsonPath("$.contacts.email").value("doubletreeminsk.info@hilton.com"))

				.andExpect(jsonPath("$.arrivalTime.checkIn").value("14:00"))
				.andExpect(jsonPath("$.arrivalTime.checkOut").value("12:00"))

				.andExpect(jsonPath("$.amenities").isArray())
				.andExpect(jsonPath("$.amenities", hasItems("Free parking", "Free WiFi")));
	}

	@Test
	void shouldReturn404WhenHotelNotFound() throws Exception {
		mockMvc.perform(get("/property-view/hotels/999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("Hotel not found with id: 999"));
	}

	@Test
	void shouldSearchHotelsByParams() throws Exception {
		mockMvc.perform(get("/property-view/search").param("city", "minsk"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].name").value("DoubleTree by Hilton Minsk"));
	}

	@Test
	void shouldCreateNewHotel() throws Exception {
		String newHotelJson = """
                {
                    "name": "Minsk Luxury Hotel",
                    "description": "Brand new hotel in the center",
                    "brand": "Marriott",
                    "address": {
                        "houseNumber": 12,
                        "street": "Main Street",
                        "city": "Minsk",
                        "country": "Belarus",
                        "postCode": "220000"
                    },
                    "contacts": {
                        "phone": "+375 17 111-22-33",
                        "email": "minsk@marriott.com"
                    },
                    "arrivalTime": {
                        "checkIn": "15:00",
                        "checkOut": "11:00"
                    }
                }
                """;

		mockMvc.perform(post("/property-view/hotels")
						.contentType(MediaType.APPLICATION_JSON)
						.content(newHotelJson))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.name").value("Minsk Luxury Hotel"))
				.andExpect(jsonPath("$.description").value("Brand new hotel in the center"))
				.andExpect(jsonPath("$.address").value("12 Main Street, Minsk, 220000, Belarus"))
				.andExpect(jsonPath("$.phone").value("+375 17 111-22-33"));
	}

	@Test
	void shouldAddAmenitiesToHotel() throws Exception {
		String amenitiesJson = "[\"Concierge\", \"Fitness center\"]";

		mockMvc.perform(post("/property-view/hotels/1/amenities")
						.contentType(MediaType.APPLICATION_JSON)
						.content(amenitiesJson))
				.andExpect(status().isOk());
	}

	@Test
	void shouldReturnHistogramByParam() throws Exception {
		mockMvc.perform(get("/property-view/histogram/city"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.Minsk").value(1));
	}
}
