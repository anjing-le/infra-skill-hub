import { AppRouteRecord } from '@/types/router'

export const skillRegistryRoutes: AppRouteRecord = {
  path: '/skills',
  name: 'SkillHub',
  component: '/index/index',
  meta: {
    title: 'Skill Hub',
    icon: 'ri:apps-2-line',
    roles: ['R_SUPER', 'R_ADMIN']
  },
  children: [
    {
      path: 'registry',
      name: 'SkillRegistry',
      component: '/skill-registry/index',
      meta: {
        title: 'Skill 注册中心',
        keepAlive: true,
        roles: ['R_SUPER', 'R_ADMIN']
      }
    },
    {
      path: 'governance',
      name: 'SkillGovernance',
      component: '/skill-governance/index',
      meta: {
        title: '调用治理',
        keepAlive: true,
        roles: ['R_SUPER', 'R_ADMIN']
      }
    }
  ]
}
