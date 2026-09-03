import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { AppProviders } from '@/app/providers'
import ProgramRecommendationModal from './ProgramRecommendationModal'

const recommendation = {
  routeBase: {
    slug: 'nisztor-bukovina-panziok',
    name: 'Nisztor–Bukovina Panziók',
    latitude: 45.82361,
    longitude: 22.93869,
  },
  alternatives: [
    {
      id: 'program-1',
      title: 'Kulturális délelőtt',
      summary: 'Kényelmes helyi program ellenőrzött látnivalókkal.',
      stops: [
        {
          slug: 'csernakereszturi-tajhaz',
          name: 'Csernakeresztúri tájház',
          shortDescription: 'A helyi közösség emlékeit bemutató tájház.',
          googleMapsUrl: 'https://maps.example/tajhaz',
          visitDurationMinutes: 30,
          physicalLoad: 'EASY',
          aiPreferenceScore: 94,
          aiPreferenceReason: 'Jól illik a rövid, családbarát kéréshez.',
        },
      ],
      travelDistanceMeters: 1200,
      travelDurationMinutes: 8,
      visitDurationMinutes: 30,
      breakDurationMinutes: 0,
      totalDurationMinutes: 38,
      exactRoute: true,
    },
  ],
  aiEnhanced: true,
}

describe('ProgramRecommendationModal', () => {
  beforeEach(() => {
    vi.stubGlobal(
      'fetch',
      vi.fn(() =>
        Promise.resolve({
          ok: true,
          status: 200,
          json: async () => recommendation,
        } as Response),
      ),
    )
  })

  it('collects preferences and displays the generated program', async () => {
    const user = userEvent.setup()
    render(
      <AppProviders>
        <ProgramRecommendationModal
          show
          language="hu"
          immersiveMap={false}
          onHide={vi.fn()}
        />
      </AppProviders>,
    )

    await user.type(
      screen.getByLabelText('Van valamilyen külön kérésed?'),
      'Kisgyermekkel utazunk.',
    )
    await user.click(screen.getByRole('button', { name: 'Programok összeállítása' }))

    expect(await screen.findByText('Kulturális délelőtt')).toBeVisible()
    expect(screen.getByText('Csernakeresztúri tájház')).toBeVisible()
    expect(screen.getByText('Gemini-illeszkedés: 94/100')).toBeVisible()
    expect(screen.getByText('Jól illik a rövid, családbarát kéréshez.')).toBeVisible()
    expect(screen.getByText(/Gemini a saját kérésed alapján pontozta/)).toBeVisible()
    expect(fetch).toHaveBeenCalledWith(
      '/api/tourism/program-recommendations',
      expect.objectContaining({
        method: 'POST',
        body: expect.stringContaining('Kisgyermekkel utazunk.'),
      }),
    )
  })
})
