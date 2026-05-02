import Vue from 'vue'
import Vuex from 'vuex'
import api from '@/api'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    user: null,
    token: localStorage.getItem('token') || null
  },
  getters: {
    isLoggedIn: state => !!state.token,
    isAdmin: state => state.user && state.user.role === 1,
    user: state => state.user
  },
  mutations: {
    SET_USER(state, user) {
      state.user = user
      if (user) {
        localStorage.setItem('user', JSON.stringify(user))
      } else {
        localStorage.removeItem('user')
      }
    },
    SET_TOKEN(state, token) {
      state.token = token
      if (token) {
        localStorage.setItem('token', token)
      } else {
        localStorage.removeItem('token')
      }
    },
    LOGOUT(state) {
      state.user = null
      state.token = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    }
  },
  actions: {
    async login({ commit }, credentials) {
      const res = await api.auth.login(credentials)
      if (res.code === 200) {
        commit('SET_TOKEN', res.data.token)
        commit('SET_USER', res.data.user)
      }
      return res
    },
    async fetchUserInfo({ commit }) {
      const res = await api.auth.getUserInfo()
      if (res.code === 200) {
        commit('SET_USER', res.data)
      }
      return res
    },
    logout({ commit }) {
      commit('LOGOUT')
    }
  }
})
