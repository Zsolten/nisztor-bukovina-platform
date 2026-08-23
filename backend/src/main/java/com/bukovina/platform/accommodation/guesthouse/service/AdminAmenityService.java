package com.bukovina.platform.accommodation.guesthouse.service;

import com.bukovina.platform.accommodation.guesthouse.dao.AdminAmenityDao;
import com.bukovina.platform.accommodation.guesthouse.dao.AdminAmenityDao.AmenityRow;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminAmenityAssignmentResponse;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminAmenityAssignmentUpdateRequest;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminAmenityOrderUpdateRequest;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminAmenityResponse;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminAmenityTranslationResponse;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminAmenityTranslationUpdateRequest;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminAmenityUpdateRequest;
import com.bukovina.platform.accommodation.guesthouse.exception.AdminAmenityException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminAmenityService {

  private static final List<String> LANGUAGES = List.of("hu", "ro", "en");
  private static final Set<String> CATEGORIES =
      Set.of("ROOM_COMFORT", "FOOD_KITCHEN", "OUTDOOR_WELLNESS", "PROGRAM_GROUP");
  private static final Set<String> PRICING_TYPES = Set.of("FREE", "PAID");

  private final AdminAmenityDao dao;
  private final GuesthouseExistenceQuery guesthouseExistenceQuery;

  public AdminAmenityService(
      AdminAmenityDao dao, GuesthouseExistenceQuery guesthouseExistenceQuery) {
    this.dao = dao;
    this.guesthouseExistenceQuery = guesthouseExistenceQuery;
  }

  @Transactional(readOnly = true)
  public List<AdminAmenityResponse> list() {
    return dao.findAllIds().stream().map(this::find).toList();
  }

  @Transactional
  public AdminAmenityResponse create(AdminAmenityUpdateRequest request) {
    ValidAmenity valid = validate(request, null);
    if (dao.codeExists(valid.code(), null)) {
      throw new AdminAmenityException("AMENITY_CODE_ALREADY_EXISTS");
    }

    UUID amenityId = UUID.randomUUID();
    dao.insert(amenityId, valid.code(), valid.category(), valid.pricingType());
    replaceTranslations(amenityId, valid.translations());
    replaceAssignments(amenityId, valid.assignments());
    return find(amenityId);
  }

  @Transactional
  public AdminAmenityResponse update(UUID amenityId, AdminAmenityUpdateRequest request) {
    ensureAmenityExists(amenityId);
    ValidAmenity valid = validate(request, amenityId);
    if (dao.codeExists(valid.code(), amenityId)) {
      throw new AdminAmenityException("AMENITY_CODE_ALREADY_EXISTS");
    }

    dao.update(amenityId, valid.code(), valid.category(), valid.pricingType());
    replaceTranslations(amenityId, valid.translations());
    replaceAssignments(amenityId, valid.assignments());
    return find(amenityId);
  }

  @Transactional
  public void reorder(UUID guesthouseId, AdminAmenityOrderUpdateRequest request) {
    ensureGuesthouseExists(guesthouseId);
    List<UUID> ids = request.amenityIds();
    if (ids.size() != Set.copyOf(ids).size()) {
      throw new AdminAmenityException("INVALID_AMENITY_ORDER");
    }
    List<UUID> assignedIds = dao.findAssignedIds(guesthouseId);
    if (!Set.copyOf(ids).equals(Set.copyOf(assignedIds))) {
      throw new AdminAmenityException("INVALID_AMENITY_ORDER");
    }
    for (int index = 0; index < ids.size(); index++) {
      dao.updateDisplayOrder(guesthouseId, ids.get(index), index);
    }
  }

  private AdminAmenityResponse find(UUID amenityId) {
    AmenityRow amenity =
        dao.findById(amenityId)
            .orElseThrow(() -> new AdminAmenityException("ADMIN_AMENITY_NOT_FOUND"));
    return new AdminAmenityResponse(
        amenity.id(),
        amenity.code(),
        amenity.category(),
        amenity.pricingType(),
        translationsFor(amenityId),
        assignmentsFor(amenityId));
  }

  private List<AdminAmenityTranslationResponse> translationsFor(UUID amenityId) {
    Map<String, AdminAmenityTranslationResponse> translations = new LinkedHashMap<>();
    dao.findTranslations(amenityId).stream()
        .map(
            translation ->
                new AdminAmenityTranslationResponse(
                    translation.language(),
                    translation.name(),
                    nullToEmpty(translation.description()),
                    nullToEmpty(translation.detailedDescription())))
        .forEach(translation -> translations.put(translation.language(), translation));
    return LANGUAGES.stream()
        .map(
            language ->
                translations.getOrDefault(
                    language, new AdminAmenityTranslationResponse(language, "", "", "")))
        .toList();
  }

  private List<AdminAmenityAssignmentResponse> assignmentsFor(UUID amenityId) {
    return dao.findAssignments(amenityId).stream()
        .map(
            assignment ->
                new AdminAmenityAssignmentResponse(
                    assignment.guesthouseId(), assignment.active(), assignment.displayOrder()))
        .toList();
  }

  private ValidAmenity validate(AdminAmenityUpdateRequest request, UUID amenityId) {
    String code = request.code().trim();
    if (!CATEGORIES.contains(request.category())) {
      throw validation("category", "INVALID_CATEGORY");
    }
    if (!PRICING_TYPES.contains(request.pricingType())) {
      throw validation("pricingType", "INVALID_PRICING_TYPE");
    }

    Map<String, AdminAmenityTranslationUpdateRequest> translations = new LinkedHashMap<>();
    for (AdminAmenityTranslationUpdateRequest translation : request.translations()) {
      if (translation.language() == null || !LANGUAGES.contains(translation.language())) {
        throw validation("translations", "INVALID_LANGUAGE");
      }
      if (translations.put(translation.language(), translation) != null) {
        throw validation("translations", "DUPLICATE_LANGUAGE");
      }
    }
    if (!translations.keySet().equals(Set.copyOf(LANGUAGES))) {
      throw validation("translations", "INCOMPLETE_TRANSLATIONS");
    }
    if (isBlank(translations.get("hu").name())) {
      throw validation("translations.hu.name", "REQUIRED");
    }

    Map<UUID, AdminAmenityAssignmentUpdateRequest> assignments = new LinkedHashMap<>();
    for (AdminAmenityAssignmentUpdateRequest assignment : request.assignments()) {
      if (assignments.put(assignment.guesthouseId(), assignment) != null) {
        throw validation("assignments", "DUPLICATE_GUESTHOUSE");
      }
      ensureGuesthouseExists(assignment.guesthouseId());
    }
    validateDisplayOrders(assignments, amenityId);
    return new ValidAmenity(
        code, request.category(), request.pricingType(), translations, assignments);
  }

  private void validateDisplayOrders(
      Map<UUID, AdminAmenityAssignmentUpdateRequest> assignments, UUID amenityId) {
    for (AdminAmenityAssignmentUpdateRequest assignment : assignments.values()) {
      if (dao.displayOrderExists(assignment.guesthouseId(), assignment.displayOrder(), amenityId)) {
        throw validation("assignments", "DUPLICATE_DISPLAY_ORDER");
      }
    }
  }

  private void replaceTranslations(
      UUID amenityId, Map<String, AdminAmenityTranslationUpdateRequest> translations) {
    dao.deleteTranslations(amenityId);
    for (String language : LANGUAGES) {
      AdminAmenityTranslationUpdateRequest translation = translations.get(language);
      if (!"hu".equals(language) && isBlank(translation.name())) {
        continue;
      }
      dao.insertTranslation(
          amenityId,
          language,
          translation.name().trim(),
          nullIfBlank(translation.description()),
          nullIfBlank(translation.detailedDescription()));
    }
  }

  private void replaceAssignments(
      UUID amenityId, Map<UUID, AdminAmenityAssignmentUpdateRequest> assignments) {
    dao.deleteAssignments(amenityId);
    for (AdminAmenityAssignmentUpdateRequest assignment : assignments.values()) {
      dao.insertAssignment(
          amenityId, assignment.guesthouseId(), assignment.active(), assignment.displayOrder());
    }
  }

  private void ensureAmenityExists(UUID amenityId) {
    if (!dao.exists(amenityId)) {
      throw new AdminAmenityException("ADMIN_AMENITY_NOT_FOUND");
    }
  }

  private void ensureGuesthouseExists(UUID guesthouseId) {
    if (!guesthouseExistenceQuery.exists(guesthouseId)) {
      throw new AdminAmenityException("ADMIN_AMENITY_GUESTHOUSE_NOT_FOUND");
    }
  }

  private AdminAmenityException validation(String field, String error) {
    return new AdminAmenityException("ADMIN_AMENITY_VALIDATION_FAILED", field, error);
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }

  private static String nullIfBlank(String value) {
    return isBlank(value) ? null : value.trim();
  }

  private static String nullToEmpty(String value) {
    return value == null ? "" : value;
  }

  private record ValidAmenity(
      String code,
      String category,
      String pricingType,
      Map<String, AdminAmenityTranslationUpdateRequest> translations,
      Map<UUID, AdminAmenityAssignmentUpdateRequest> assignments) {}
}
