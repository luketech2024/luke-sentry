/**
 * @description: Login interface parameters
 */
export interface LoginParams {
  userAccount: string;
  password: string;
}

export interface RoleInfo {
  roleName: string;
  value: string;
}

/**
 * @description: Login interface return value
 */
export type LoginResultModel = string;

/**
 * @description: Get user information return value
 */
export interface GetUserInfoModel {
  roles?: RoleInfo[];
  projectKey?: string;
  phoneNumber?: string;
  // 用户id
  userAccount?: string | number;
  // 用户名
  username: string;
  // 真实名字
  realName: string;
  // 头像
  avatar?: string;
  // 介绍
  desc?: string;
}
