package desafio.outsera.springboot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SpringbootApplicationTests {

	private final MockMvc mockMvc;

	SpringbootApplicationTests(MockMvc mockMvc) {
		this.mockMvc = mockMvc;
	}

	@Test
	void intervalsEndpointReturnsExpectedMinAndMax() throws Exception {
		mockMvc.perform(get("/api/awards/intervals"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.min").isArray())
				.andExpect(jsonPath("$.max").isArray())
				.andExpect(jsonPath("$.min[0].interval").value(1))
				.andExpect(jsonPath("$.max[0].interval").value(13))
				.andExpect(jsonPath("$.min[?(@.producer=='Joel Silver' && @.previousWin==1990 && @.followingWin==1991)]").exists())
				.andExpect(jsonPath("$.max[?(@.producer=='Matthew Vaughn' && @.previousWin==2002 && @.followingWin==2015)]").exists());
	}
}
