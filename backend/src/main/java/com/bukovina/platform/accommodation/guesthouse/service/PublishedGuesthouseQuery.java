package com.bukovina.platform.accommodation.guesthouse.service;

import com.bukovina.platform.accommodation.guesthouse.dto.GuesthouseAddressResponse;
import com.bukovina.platform.accommodation.guesthouse.dto.GuesthouseContactResponse;
import com.bukovina.platform.accommodation.guesthouse.dto.GuesthouseHistoryResponse;
import com.bukovina.platform.accommodation.guesthouse.dto.GuesthouseImageResponse;
import com.bukovina.platform.accommodation.guesthouse.dto.GuesthousePageTextResponse;
import java.util.List;
import java.util.UUID;

/** Read port exposing only guesthouse-owned data needed by the public catalog. */
public interface PublishedGuesthouseQuery {

  List<Summary> listActive(String language);

  Detail getActive(String slug, String language);

  record Summary(
      UUID id,
      String slug,
      String name,
      String shortDescription,
      int roomCount,
      GuesthouseImageResponse coverImage) {}

  record Detail(
      UUID id,
      String slug,
      String name,
      String shortDescription,
      int roomCount,
      GuesthouseImageResponse coverImage,
      String description,
      String roomDescription,
      GuesthousePageTextResponse pageText,
      List<GuesthouseImageResponse> images,
      GuesthouseHistoryResponse history,
      List<GuesthouseContactResponse> contacts,
      GuesthouseAddressResponse address) {}
}
