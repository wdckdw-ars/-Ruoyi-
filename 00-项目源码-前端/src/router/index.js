import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import PatientIndex from '../views/patient/Index.vue'
import PatientRegistration from '../views/patient/Registration.vue'
import PatientMyRegistrations from '../views/patient/MyRegistrations.vue'
import PatientProfile from '../views/patient/Profile.vue'
import AdminIndex from '../views/admin/Index.vue'
import AdminUsers from '../views/admin/Users.vue'
import AdminDepartments from '../views/admin/Departments.vue'
import AdminDoctors from '../views/admin/Doctors.vue'
import AdminSchedules from '../views/admin/Schedules.vue'
import AdminRegistrations from '../views/admin/Registrations.vue'
import AdminHospitals from '../views/admin/Hospitals.vue'

const routes = [
  { path: '/login', component: Login },
  { path: '/register', component: Register },
  { path: '/patient/index', component: PatientIndex, meta: { requiresAuth: true } },
  { path: '/patient/registration', component: PatientRegistration, meta: { requiresAuth: true } },
  { path: '/patient/my-registrations', component: PatientMyRegistrations, meta: { requiresAuth: true } },
  { path: '/patient/profile', component: PatientProfile, meta: { requiresAuth: true } },
  { path: '/admin/index', component: AdminIndex, meta: { requiresAuth: true } },
  { path: '/admin/users', component: AdminUsers, meta: { requiresAuth: true } },
  { path: '/admin/departments', component: AdminDepartments, meta: { requiresAuth: true } },
  { path: '/admin/doctors', component: AdminDoctors, meta: { requiresAuth: true } },
  { path: '/admin/schedules', component: AdminSchedules, meta: { requiresAuth: true } },
  { path: '/admin/registrations', component: AdminRegistrations, meta: { requiresAuth: true } },
  { path: '/admin/hospitals', component: AdminHospitals, meta: { requiresAuth: true } },
  { path: '/', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userType = localStorage.getItem('userType')
  
  // 需要登录的页面，未登录跳转登录页
  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }
  
  // 管理员页面，非管理员不允许访问
  if (to.path.startsWith('/admin') && userType !== 'admin' && token) {
    next('/patient/index')
    return
  }
  
  // 已登录用户访问登录页，跳到对应首页
  if (to.path === '/login' && token) {
    if (userType === 'admin') {
      next('/admin/index')
    } else {
      next('/patient/index')
    }
    return
  }
  
  next()
})

export default router