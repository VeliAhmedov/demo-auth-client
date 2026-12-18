package io.github.valiahmedov.demo_auth_client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
public class DashboardController {

    private record NoteDto(UUID id, String text){}

    private final RestClient restClient;

    public DashboardController(@Value("${api.base-url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    @GetMapping("/")
    String loading(){
        return "index";
    }

    @GetMapping("/dashboard")
    String dashboard(@AuthenticationPrincipal OidcUser user,
                     @RegisteredOAuth2AuthorizedClient("demo-client") OAuth2AuthorizedClient client,
                     Model model){
        model.addAttribute("user", user);
        try {
            List<NoteDto> notes = restClient.get().uri("/api/notes")
                    .headers(h -> h.setBearerAuth(client.getAccessToken().getTokenValue()))
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<NoteDto>>() {
                    });
            model.addAttribute("notes", notes);
        }catch (Exception e){
            model.addAttribute("error", "API call failed: " + e.getMessage());
        }
        return "dashboard";
    }

    @PostMapping("/notes")
    String add(@RequestParam String text,
               @RegisteredOAuth2AuthorizedClient("demo-client") OAuth2AuthorizedClient client) {
        restClient.post().uri("/api/notes")
                .headers(h -> h.setBearerAuth(client.getAccessToken().getTokenValue()))
                .body(Map.of("text", text))
                .retrieve()
                .toBodilessEntity();
        return "redirect:/dashboard";
    }
}
