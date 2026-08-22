package com.bukovina.platform.accommodation.guesthouse.service;

import com.bukovina.platform.accommodation.guesthouse.dao.GuesthouseContentQueryDao;
import com.bukovina.platform.accommodation.guesthouse.dao.GuesthouseRepository;
import com.bukovina.platform.accommodation.guesthouse.dto.GuesthouseHistoryResponse;
import com.bukovina.platform.accommodation.guesthouse.dto.GuesthouseImageResponse;
import com.bukovina.platform.accommodation.guesthouse.dto.GuesthousePageTextResponse;
import com.bukovina.platform.accommodation.guesthouse.model.Guesthouse;
import com.bukovina.platform.accommodation.guesthouse.model.GuesthouseTranslation;
import com.bukovina.platform.accommodation.guesthouse.service.PublishedGuesthouseQuery.Detail;
import com.bukovina.platform.accommodation.guesthouse.service.PublishedGuesthouseQuery.Summary;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GuesthouseQueryService
    implements GuesthouseBookingQuery, GuesthouseExistenceQuery, PublishedGuesthouseQuery {

  private static final String DEFAULT_LANGUAGE = "hu";

  private final GuesthouseRepository guesthouseRepository;
  private final GuesthouseContentQueryDao contentQueryDao;

  public GuesthouseQueryService(
      GuesthouseRepository guesthouseRepository, GuesthouseContentQueryDao contentQueryDao) {
    this.guesthouseRepository = guesthouseRepository;
    this.contentQueryDao = contentQueryDao;
  }

  @Override
  @Transactional(readOnly = true)
  public List<Summary> listActive(String language) {
    return guesthouseRepository.findAllByActiveTrueOrderByDisplayOrderAsc().stream()
        .map(guesthouse -> toSummary(guesthouse, language))
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public boolean existsActive(java.util.UUID guesthouseId) {
    return guesthouseRepository.existsByIdAndActiveTrue(guesthouseId);
  }

  @Override
  @Transactional(readOnly = true)
  public boolean exists(java.util.UUID guesthouseId) {
    return guesthouseRepository.existsById(guesthouseId);
  }

  @Override
  @Transactional(readOnly = true)
  public Detail getActive(String slug, String language) {
    Guesthouse guesthouse =
        guesthouseRepository
            .findBySlugAndActiveTrue(slug)
            .orElseThrow(() -> new GuesthouseNotFoundException(slug));
    GuesthouseTranslation translation = translationFor(guesthouse, language);
    List<GuesthouseImageResponse> images = contentQueryDao.findImages(guesthouse.getId(), language);

    return new Detail(
        guesthouse.getId(),
        guesthouse.getSlug(),
        translation.getName(),
        translation.getShortDescription(),
        guesthouse.getRoomCount(),
        coverImage(images),
        translation.getDescription(),
        translation.getRoomDescription(),
        new GuesthousePageTextResponse(
            translation.getStoryEyebrow(),
            translation.getStoryTitle(),
            translation.getDiningEyebrow(),
            translation.getDiningTitle(),
            translation.getDiningDescription(),
            translation.getAmenitiesTitle(),
            translation.getRoomTypesTitle(),
            translation.getPricingTitle(),
            translation.getHistoryEyebrow(),
            translation.getGalleryTitle(),
            translation.getGalleryHint()),
        images,
        new GuesthouseHistoryResponse(translation.getHistoryTitle(), translation.getHistoryText()),
        contentQueryDao.findContacts(guesthouse.getId(), language),
        contentQueryDao.findAddress(guesthouse.getId(), language));
  }

  private Summary toSummary(Guesthouse guesthouse, String language) {
    GuesthouseTranslation translation = translationFor(guesthouse, language);
    return new Summary(
        guesthouse.getId(),
        guesthouse.getSlug(),
        translation.getName(),
        translation.getShortDescription(),
        guesthouse.getRoomCount(),
        coverImage(contentQueryDao.findImages(guesthouse.getId(), language)));
  }

  private GuesthouseTranslation translationFor(Guesthouse guesthouse, String language) {
    return guesthouse.getTranslations().stream()
        .filter(translation -> translation.getLanguageCode().equals(language))
        .findFirst()
        .or(
            () ->
                guesthouse.getTranslations().stream()
                    .filter(translation -> translation.getLanguageCode().equals(DEFAULT_LANGUAGE))
                    .findFirst())
        .orElseThrow(() -> new IllegalStateException("Guesthouse has no Hungarian translation"));
  }

  private GuesthouseImageResponse coverImage(List<GuesthouseImageResponse> images) {
    return images.stream()
        .filter(GuesthouseImageResponse::cover)
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("Guesthouse has no cover image"));
  }
}
