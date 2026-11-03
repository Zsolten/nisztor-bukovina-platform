export default {
  async fetch(request, env) {
    const url = new URL(request.url)

    if (url.pathname !== '/api' && !url.pathname.startsWith('/api/')) {
      return env.ASSETS.fetch(request)
    }

    // Keep the path and query, but only forward to the configured backend.
    const upstream = new URL(env.API_ORIGIN)
    url.protocol = upstream.protocol
    url.host = upstream.host

    const proxyRequest = new Request(url, request)
    // Return redirects to the caller rather than forwarding credentials elsewhere.
    const upstreamResponse = await fetch(new Request(proxyRequest, { redirect: 'manual' }))
    const response = new Response(upstreamResponse.body, upstreamResponse)
    response.headers.set('Cache-Control', 'no-store')
    response.headers.set('Referrer-Policy', 'strict-origin-when-cross-origin')
    response.headers.set('X-Content-Type-Options', 'nosniff')
    response.headers.set('X-Frame-Options', 'DENY')
    return response
  },
}
