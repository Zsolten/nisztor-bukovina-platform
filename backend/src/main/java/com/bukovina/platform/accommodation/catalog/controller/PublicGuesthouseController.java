package com.bukovina.platform.accommodation.catalog.controller;

import com.bukovina.platform.accommodation.catalog.dto.GuesthouseDetailResponse;
import com.bukovina.platform.accommodation.catalog.dto.GuesthouseSummaryResponse;
import com.bukovina.platform.accommodation.catalog.service.AccommodationCatalogService;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/guesthouses")
public class PublicGuesthouseController {

  private static final String LANGUAGE_PATTERN = "hu|ro|en";

  private final AccommodationCatalogService catalogService;

  public PublicGuesthouseController(AccommodationCatalogService catalogService) {
    this.catalogService = catalogService;
  }

  @GetMapping
  public List<GuesthouseSummaryResponse> list(
      @RequestParam(defaultValue = "hu") @Pattern(regexp = LANGUAGE_PATTERN) String lang) {
    return catalogService.listActive(lang);
  }

  @GetMapping("/{slug}")
  public GuesthouseDetailResponse get(
      @PathVariable @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$") String slug,
      @RequestParam(defaultValue = "hu") @Pattern(regexp = LANGUAGE_PATTERN) String lang) {
    return catalogService.getActive(slug, lang);
  }
}
