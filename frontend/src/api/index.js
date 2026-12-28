import http from './http'

export const authApi = {
  login: (data) => http.post('/auth/login', data),
  me: () => http.get('/auth/me'),
  changePassword: (data) => http.put('/auth/password', data)
}

export const majorApi = {
  list: () => http.get('/majors'),
  create: (data) => http.post('/majors', data),
  update: (id, data) => http.put(`/majors/${id}`, data),
  remove: (id) => http.delete(`/majors/${id}`)
}

export const classApi = {
  list: (majorId) => http.get('/classes', { params: { majorId } }),
  create: (data) => http.post('/classes', data),
  update: (id, data) => http.put(`/classes/${id}`, data),
  remove: (id) => http.delete(`/classes/${id}`)
}

export const studentApi = {
  page: (params) => http.get('/students', { params }),
  byClass: (clazzId) => http.get(`/students/by-class/${clazzId}`),
  create: (data) => http.post('/students', data),
  update: (id, data) => http.put(`/students/${id}`, data),
  remove: (id) => http.delete(`/students/${id}`)
}

export const teacherApi = {
  list: () => http.get('/teachers'),
  create: (data) => http.post('/teachers', data),
  update: (id, data) => http.put(`/teachers/${id}`, data),
  remove: (id) => http.delete(`/teachers/${id}`)
}

export const courseApi = {
  list: () => http.get('/courses'),
  create: (data) => http.post('/courses', data),
  update: (id, data) => http.put(`/courses/${id}`, data),
  remove: (id) => http.delete(`/courses/${id}`)
}

export const offeringApi = {
  list: (params) => http.get('/offerings', { params }),
  semesters: () => http.get('/offerings/semesters'),
  mine: () => http.get('/offerings/mine'),
  create: (data) => http.post('/offerings', data),
  update: (id, data) => http.put(`/offerings/${id}`, data),
  remove: (id) => http.delete(`/offerings/${id}`)
}

export const gradeApi = {
  roster: (offeringId) => http.get(`/grades/offering/${offeringId}`),
  save: (offeringId, data) => http.post(`/grades/offering/${offeringId}`, data),
  mine: () => http.get('/grades/mine'),
  student: (studentId) => http.get(`/grades/student/${studentId}`)
}

export const statsApi = {
  dashboard: () => http.get('/stats/dashboard'),
  offering: (offeringId) => http.get(`/stats/offering/${offeringId}`)
}
