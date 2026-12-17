package com.team_b.portal;

import com.team_b.portal.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "public-data-api.base-url=http://portal.invalid")
@AutoConfigureMockMvc
class PortalViewTest {
    @Autowired MockMvc mvc;
    @Autowired RestTemplate client;

    @Test
    void homeRendersLoginLink() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
            .andExpect(content().string(containsString("사내업무포털")))
            .andExpect(content().string(containsString("href=\"/login\"")));
    }

    @Test
    void anonymousBoardRequiresLogin() throws Exception {
        mvc.perform(get("/board")).andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login"));
    }

    @Test
    void boardRendersApiResponse() throws Exception {
        var original = client.getRequestFactory();
        var api = MockRestServiceServer.bindTo(client).build();
        try {
            api.expect(requestTo("http://portal.invalid/api/posts?page=0&size=10&searchType=all"))
                .andRespond(withSuccess("""
                    {"page":0,"hasNext":false,"content":[{"id":1,"title":"게시판 이용 안내",
                    "authorId":"demo_writer","createdAt":"2026-07-16T13:30:00"}]}
                    """, MediaType.APPLICATION_JSON));
            User user = new User();
            user.setUsername("reader");
            mvc.perform(get("/board").sessionAttr("user", user))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("게시판 이용 안내")))
                .andExpect(content().string(containsString("demo_writer")))
                .andExpect(content().string(containsString("2026-07-16")));
            api.verify();
        } finally {
            client.setRequestFactory(original);
        }
    }
}
