import { AppRouteRecord } from '@/types/router'
import { dashboardRoutes } from './dashboard'
import { systemRoutes } from './system'
import { resultRoutes } from './result'
import { exceptionRoutes } from './exception'
import { themeRoutes } from './theme'
import { skillRegistryRoutes } from './skill-registry'

/**
 * 导出所有模块化路由
 */
export const routeModules: AppRouteRecord[] = [
  dashboardRoutes,
  skillRegistryRoutes,
  systemRoutes,
  resultRoutes,
  exceptionRoutes,
  themeRoutes
]
