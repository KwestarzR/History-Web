package dev.pp.historyweb.web;

import dev.pp.historyweb.api.location.LocationService;
import dev.pp.historyweb.api.location.dto.LocationSubpageDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class WebController {

    @Value("${google.maps.api.key}")
    String apiKey;

    @Autowired
    private LocationService locationService;

    @GetMapping("/map")
    public String getMap(Model model) {
        model.addAttribute("apiKey", apiKey);
        return "map";
    }

    @GetMapping("/locations/{idUrl}")
    public String getLocationSubpage(@PathVariable String idUrl, Model model) {
        LocationSubpageDto location = locationService.getLocationInfo(idUrl);
        model.addAttribute("apiKey", apiKey);
        model.addAttribute("location", location);
        return "location";
    }

    @GetMapping("/test")
    public String showTestPage() {
        return "test";
    }
}
