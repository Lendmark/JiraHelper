package pl.piotrzelasko.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;

@Configuration
public class JiraConfig {

    @Value("${jira.email}")
    private String email;
    @Value("${jira.token.api}")
    private String token;
    @Value("${jira.domain.url}")
    private String domain;

    @Bean
    public String getBaseUrl(){
        return "https://" + domain + "/rest/api/3";
    }

    @Bean
    public HttpHeaders auth(){
        HttpHeaders httpHeaders = new HttpHeaders();
        String auth = email + ":" + token;
        String encoded = Base64.getEncoder().encodeToString(auth.getBytes());
        httpHeaders.set("Authorization", "Basic " + encoded);
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return httpHeaders;
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
