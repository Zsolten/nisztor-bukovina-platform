# Nisztor–Bukovina Guesthouse Platform

The Nisztor–Bukovina Guesthouse Platform helps travellers answer two questions before visiting southern Transylvania: **Where should we stay, and what can we explore while we’re there?** I built it as my master’s dissertation, drawing on my family’s experience running guesthouses near Deva and Hunedoara and my own experience guiding visitors through the region.

The project brings the Nisztor and Bukovina guesthouses together on one website in Hungarian, Romanian and English. Each property has its own story, rooms, services and prices. Visitors can explore both before deciding where to stay, or go straight to the map to plan a day out.

**[Live demo](https://nisztor-bukovina-platform.vercel.app) · [Project wiki](https://github.com/Zsolten/nisztor-bukovina-platform/wiki)**

## Requesting a stay

Visitors choose a guesthouse, enter their dates and party size, and select the room types they need. The platform checks whether the selected rooms can accommodate the group and shows an itemised price estimate before they submit their request.

The hosts review availability and confirm the stay personally. Guests receive a booking reference and a private email link where they can review, amend or cancel a pending request without creating an account. The hosts manage requests for both properties from a shared administration area.

## Exploring the region

The tourism section grew out of questions guests regularly ask in person: *Can we visit both places in one day? How long is the drive? Is there anything we should know about the road?*

An interactive map connects local attractions into self-drive day trips. Selecting a marker opens the attraction’s description, photos, admission details and practical advice. Selecting a route opens the full itinerary, with its stops in order, total driving distance, estimated driving time and notes for individual road segments. Visitors can browse without booking a stay and save favourite trips in their browser.

## How it works

The platform uses a **React and TypeScript frontend**, a **Spring Boot backend** and **PostgreSQL**. The backend is organised as a modular monolith, with separate responsibilities for accommodation, pricing, booking, notifications and tourism.

Two design decisions reflect how people use the platform. The backend recalculates booking estimates so guests and hosts work from the same pricing rules. For day trips, the platform stores driving distances, times and road geometry so visitors can open an itinerary without waiting for an external routing service. Attractions can appear in several itineraries, allowing the hosts to update practical advice in one place.

The [project wiki](https://github.com/Zsolten/nisztor-bukovina-platform/wiki) covers the product vision, requirements, architecture and testing strategy.
