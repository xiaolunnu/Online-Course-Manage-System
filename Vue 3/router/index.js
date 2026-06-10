import { createRouter, createWebHashHistory } from 'vue-router'
import NaiveUI from '../views/Element/NaiveUI.vue'

const routes = [
  {
    path: '/',
    redirect:'/login'
  },
  {
    path:'/naive',
    name:'naive',
    component:NaiveUI
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/LogIn.vue')
  },
  {
    path:'/chooselesson',
    name:'chooselesson',
    component:()=>import('../views/meaus/ChooseLessonView.vue')
  },
  {
    path:'/personalcenter',
    name:'personalcenter',
    component:()=>import("../views/Element/NaiveUI.vue")
  },
  {
    path: '/grade',
    name: 'grade',
    component: () => import("../views/meaus/GradeView.vue")
  },
  {
    path: '/releaselesson',
    name: 'releaselesson',
    component: () => import("../views/meaus/ReleaseLessonView.vue")
  },
  {
    path: '/releaseclass',
    name: 'releaseclass',
    component: () => import("../views/meaus/ReleaseClassView.vue")
  },
  {
    path: '/homework',
    name: 'homework',
    component: () => import("../views/meaus/HomeworkView.vue")
  },
  {
    path: '/signin',
    name: 'signin',
    component: () => import("../views/meaus/SingInView.vue")
  },
  {
    path:'/studentUI',
    name:'studentUI',
    component:()=> import("../views/Element/NaiveStudentUI.vue")
  },
  {
    path: '/chooseclass',
    name: 'chooseclass',
    component: () => import("../views/meaus/ChooseClassView.vue")
  },
  {
    path:'/register',
    name:'register',
    component: ()=> import("../views/RegisterView.vue"),
  },
  {
    path:'/studentchooselesson',
    name:'studentchooselesson',
    component: ()=>import("../views/studentMeaus/StudentChooseLesson.vue"),
  },
  {
    path:'/studentchooseclass',
    name:'studentchooseclass',
    component: ()=>import("../views/studentMeaus/StudentChooseClass.vue"),
  },
  {
    path: '/studentclass',
    name: 'studentclass',
    component: () => import("../views/studentMeaus/StudentClass.vue"),
  },
  {
    path: '/studentGrade',
    name: 'studentGrade',
    component: () => import("../views/studentMeaus/StudentGrade.vue"),
  },
  {
    path: '/studenthomework',
    name: 'studenthomework',
    component: () => import("../views/studentMeaus/StudentHomework.vue"),
  },
  {
    path: '/about',
    name: 'about',
    // route level code-splitting
    // this generates a separate chunk (about.[hash].js) for this route
    // which is lazy-loaded when the route is visited.
    component: () => import(/* webpackChunkName: "about" */ '../views/AboutView.vue')
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

export default router
