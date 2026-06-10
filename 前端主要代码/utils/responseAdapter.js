export function adaptResponse(response) {
  if (!response || typeof response !== 'object') {
    return []
  }
  
  if (Array.isArray(response)) {
    return response
  }
  
  if (response.data !== undefined) {
    return Array.isArray(response.data) ? response.data : []
  }
  
  return []
}

export async function fetchAndAdapt(url, config = {}) {
  const response = await fetch(url, config)
  const data = await response.json()
  return adaptResponse(data)
}
