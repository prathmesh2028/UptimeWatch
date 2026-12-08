import apiClient from './api'

const activityService = {
  getRecentActivity: async (limit = 20) => {
    const response = await apiClient.get('/activity', { params: { limit } })
    return response.data
  },
}

export default activityService
