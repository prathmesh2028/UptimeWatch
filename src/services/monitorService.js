import apiClient from './api'

const monitorService = {
  createMonitor: async (monitorData) => {
    const response = await apiClient.post('/monitors', monitorData)
    return response.data
  },

  getMonitors: async () => {
    const response = await apiClient.get('/monitors')
    return response.data
  },

  getMonitorById: async (id) => {
    const response = await apiClient.get(`/monitors/${id}`)
    return response.data
  },

  updateMonitor: async (id, monitorData) => {
    const response = await apiClient.put(`/monitors/${id}`, monitorData)
    return response.data
  },

  deleteMonitor: async (id) => {
    const response = await apiClient.delete(`/monitors/${id}`)
    return response.data
  },
}

export default monitorService
