package dev.pp.historyweb.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    @Value("${google.maps.api.key}")
    String apiKey;

    @GetMapping("/map")
    public String getMap(Model model) {
        model.addAttribute("apiKey", apiKey);
        return "map";
    }

    @GetMapping("/test")
    public String showTestPage() {
        return "test";
    }
}
