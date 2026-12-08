import apiClient from './api'

const incidentService = {
  getIncidents: async (status = null, page = 0, size = 50) => {
    const params = { page, size }
    if (status) {
      params.status = status
    }
    const response = await apiClient.get('/incidents', { params })
    return response.data
  },

  getIncidentById: async (id) => {
    const response = await apiClient.get(`/incidents/${id}`)
    return response.data
  },

  getIncidentsByMonitor: async (monitorId, page = 0, size = 50) => {
    const response = await apiClient.get(`/incidents/monitors/${monitorId}`, {
      params: { page, size }
    })
    return response.data
  },
}

export default incidentService
