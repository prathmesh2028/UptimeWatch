import apiClient from './api'

const profileService = {
  getMyProfile: async () => {
    const response = await apiClient.get('/profile/me')
    return response.data
  },

  updateMyProfile: async (fullName) => {
    const response = await apiClient.patch('/profile/me', { fullName })
    return response.data
  },

  changeMyPassword: async (currentPassword, newPassword) => {
    const response = await apiClient.post('/profile/change-password', {
      currentPassword,
      newPassword,
    })
    return response.data
  },

  requestEmailChange: async (newEmail, currentPassword) => {
    const response = await apiClient.post('/profile/email-change/request', {
      newEmail,
      currentPassword,
    })
    return response.data
  },

  confirmEmailChange: async (token) => {
    const response = await apiClient.post('/profile/email-change/confirm', { token })
    return response.data
  },
}

export default profileService
