package com.bookmytrip.booking.controller;

import com.bookmytrip.booking.dto.SearchRequest;
import com.bookmytrip.booking.model.Schedule;
import com.bookmytrip.booking.service.SearchService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class HomeController {

    private final SearchService searchService;

    public HomeController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("searchRequest", new SearchRequest());
        return "common/home";
    }

    @GetMapping("/login")
    public String login() {
        return "common/login";
    }

    @GetMapping("/register")
    public String register() {
        return "common/register";
    }

    @PostMapping("/search")
    public String search(SearchRequest searchRequest, Model model) {
        List<Schedule> results = searchService.search(searchRequest);
        model.addAttribute("results", results);
        model.addAttribute("searchRequest", searchRequest);
        return "user/search-results";
    }

    @GetMapping("/available-trips")
    public String availableTrips(Model model) {
        model.addAttribute("results", searchService.getAvailableSchedulesFromToday());
        return "user/search-results";
    }

    @GetMapping("/post-login")
    public String postLogin(Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ADMIN"));

        if (isAdmin) {
            return "redirect:/admin/dashboard";
        }

        return "redirect:/user/dashboard";
    }
    @GetMapping("/about")
    public String about() {
        return "common/about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "common/contact";
    }

    @GetMapping("/error-page")
    public String errorPage() {
        return "common/error";
    }
}