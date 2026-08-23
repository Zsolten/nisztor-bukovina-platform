package com.bukovina.platform.accommodation.guesthouse.service;

import com.bukovina.platform.accommodation.guesthouse.dao.AdminRoomTypeDao;
import com.bukovina.platform.accommodation.guesthouse.dao.AdminRoomTypeDao.RoomTypeRow;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminRoomTypeOrderUpdateRequest;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminRoomTypeResponse;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminRoomTypeTranslationResponse;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminRoomTypeTranslationUpdateRequest;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminRoomTypeUpdateRequest;
import com.bukovina.platform.accommodation.guesthouse.exception.AdminRoomTypeException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminRoomTypeService {

  private static final List<String> LANGUAGES = List.of("hu", "ro", "en");
  private final AdminRoomTypeDao dao;
  private final GuesthouseExistenceQuery guesthouseExistenceQuery;

  public AdminRoomTypeService(
      AdminRoomTypeDao dao, GuesthouseExistenceQuery guesthouseExistenceQuery) {
    this.dao = dao;
    this.guesthouseExistenceQuery = guesthouseExistenceQuery;
  }

  @Transactional(readOnly = true)
  public List<AdminRoomTypeResponse> list(UUID guesthouseId) {
    ensureGuesthouseExists(guesthouseId);
    return dao.findIds(guesthouseId).stream().map(this::find).toList();
  }

  @Transactional
  public AdminRoomTypeResponse create(UUID guesthouseId, AdminRoomTypeUpdateRequest request) {
    ensureGuesthouseExists(guesthouseId);
    ValidRoomType valid = validate(request);
    if (dao.codeExists(guesthouseId, valid.code(), null)) {
      throw new AdminRoomTypeException("ROOM_TYPE_CODE_ALREADY_EXISTS");
    }
    UUID roomTypeId = UUID.randomUUID();
    dao.insert(
        roomTypeId,
        guesthouseId,
        valid.code(),
        valid.quantity(),
        valid.standardOccupancy(),
        valid.active(),
        dao.nextDisplayOrder(guesthouseId));
    replaceTranslations(roomTypeId, valid.translations());
    return find(roomTypeId);
  }

  @Transactional
  public AdminRoomTypeResponse update(
      UUID guesthouseId, UUID roomTypeId, AdminRoomTypeUpdateRequest request) {
    ensureGuesthouseExists(guesthouseId);
    RoomTypeRow existing = findRow(roomTypeId);
    if (!existing.guesthouseId().equals(guesthouseId)) {
      throw new AdminRoomTypeException("ROOM_TYPE_NOT_FOUND");
    }
    ValidRoomType valid = validate(request);
    if (!existing.code().equals(valid.code())) {
      throw validation("code", "IMMUTABLE");
    }
    dao.update(roomTypeId, valid.quantity(), valid.standardOccupancy(), valid.active());
    replaceTranslations(roomTypeId, valid.translations());
    return find(roomTypeId);
  }

  @Transactional
  public void reorder(UUID guesthouseId, AdminRoomTypeOrderUpdateRequest request) {
    ensureGuesthouseExists(guesthouseId);
    List<UUID> roomTypeIds = request.roomTypeIds();
    if (roomTypeIds.stream().anyMatch(Objects::isNull)
        || roomTypeIds.size() != Set.copyOf(roomTypeIds).size()
        || !Set.copyOf(roomTypeIds).equals(Set.copyOf(dao.findIds(guesthouseId)))) {
      throw new AdminRoomTypeException("INVALID_ROOM_TYPE_ORDER");
    }
    for (int index = 0; index < roomTypeIds.size(); index++) {
      dao.updateDisplayOrder(roomTypeIds.get(index), index);
    }
  }

  private AdminRoomTypeResponse find(UUID roomTypeId) {
    RoomTypeRow roomType = findRow(roomTypeId);
    return new AdminRoomTypeResponse(
        roomType.id(),
        roomType.code(),
        roomType.quantity(),
        roomType.standardOccupancy(),
        roomType.active(),
        roomType.displayOrder(),
        translationsFor(roomTypeId));
  }

  private RoomTypeRow findRow(UUID roomTypeId) {
    return dao.findById(roomTypeId)
        .orElseThrow(() -> new AdminRoomTypeException("ROOM_TYPE_NOT_FOUND"));
  }

  private List<AdminRoomTypeTranslationResponse> translationsFor(UUID roomTypeId) {
    Map<String, AdminRoomTypeTranslationResponse> translations = new LinkedHashMap<>();
    dao.findTranslations(roomTypeId).stream()
        .map(
            translation ->
                new AdminRoomTypeTranslationResponse(
                    translation.language(), translation.name(), translation.shortDescription()))
        .forEach(translation -> translations.put(translation.language(), translation));
    return LANGUAGES.stream()
        .map(
            language ->
                translations.getOrDefault(
                    language, new AdminRoomTypeTranslationResponse(language, "", "")))
        .toList();
  }

  private ValidRoomType validate(AdminRoomTypeUpdateRequest request) {
    Map<String, AdminRoomTypeTranslationUpdateRequest> translations = new LinkedHashMap<>();
    for (AdminRoomTypeTranslationUpdateRequest translation : request.translations()) {
      String language = translation.language().trim();
      if (!LANGUAGES.contains(language)) {
        throw validation("translations", "INVALID_LANGUAGE");
      }
      if (translations.put(language, translation) != null) {
        throw validation("translations", "DUPLICATE_LANGUAGE");
      }
    }
    if (!translations.keySet().equals(Set.copyOf(LANGUAGES))) {
      throw validation("translations", "INCOMPLETE_TRANSLATIONS");
    }
    AdminRoomTypeTranslationUpdateRequest hungarian = translations.get("hu");
    if (blank(hungarian.name())) {
      throw validation("translations.hu.name", "REQUIRED");
    }
    if (blank(hungarian.shortDescription())) {
      throw validation("translations.hu.shortDescription", "REQUIRED");
    }
    return new ValidRoomType(
        request.code().trim(),
        request.quantity(),
        request.standardOccupancy(),
        request.active(),
        translations);
  }

  private void replaceTranslations(
      UUID roomTypeId, Map<String, AdminRoomTypeTranslationUpdateRequest> translations) {
    dao.deleteTranslations(roomTypeId);
    for (String language : LANGUAGES) {
      AdminRoomTypeTranslationUpdateRequest translation = translations.get(language);
      if (!"hu".equals(language) && blank(translation.name())) {
        continue;
      }
      dao.insertTranslation(
          roomTypeId, language, translation.name().trim(), translation.shortDescription().trim());
    }
  }

  private void ensureGuesthouseExists(UUID guesthouseId) {
    if (!guesthouseExistenceQuery.exists(guesthouseId)) {
      throw new AdminRoomTypeException("ADMIN_ROOM_TYPE_GUESTHOUSE_NOT_FOUND");
    }
  }

  private AdminRoomTypeException validation(String field, String rule) {
    return new AdminRoomTypeException("ADMIN_ROOM_TYPE_VALIDATION_FAILED", field, rule);
  }

  private boolean blank(String value) {
    return value == null || value.isBlank();
  }

  private record ValidRoomType(
      String code,
      int quantity,
      int standardOccupancy,
      boolean active,
      Map<String, AdminRoomTypeTranslationUpdateRequest> translations) {}
}
