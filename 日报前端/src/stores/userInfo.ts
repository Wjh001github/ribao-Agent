import { defineStore } from 'pinia';
import Cookies from 'js-cookie';
import { Local, Session } from '/@/utils/storage';

/**
 * 用户信息
 * @methods setUserInfos 设置用户信息
 */
export const useUserInfo = defineStore('userInfo', {
	state: (): UserInfosState => ({
		userInfos: {
			userName: '',
			photo: '',
			time: 0,
			roles: [],
			authBtnList: [],
			name: '',
			hasUnderLower: '',
			hasunderling: '',
			token: ''
		},
	}),
	actions: {
		async setUserInfos() {
			// 存储用户信息到浏览器缓存
			if (Session.get('userInfo')) {
				this.userInfos = Session.get('userInfo');
			} else {
				const userInfos = <UserInfos>await this.getApiUserInfo();
				this.userInfos = userInfos;
			}
		},
		// 模拟接口数据
		// https://gitee.com/lyt-top/vue-next-admin/issues/I5F1HP
		async getApiUserInfo() {
			return new Promise((resolve) => {
				setTimeout(() => {
					// 模拟数据，请求接口时，记得删除多余代码及对应依赖的引入
					const localUser = Local.get('user') || {};
					const userName = localUser.userName || Cookies.get('userName') || '';
					let defaultRoles: Array<string> = localUser.routeRoles?.length
						? localUser.routeRoles
						: ['common'];
					let defaultAuthBtnList: Array<string> = ['btn.add', 'btn.link'];
					if (defaultRoles.includes('admin')) {
						defaultAuthBtnList = ['btn.add', 'btn.del', 'btn.edit', 'btn.link'];
					}
					const userInfos = {
						userName: userName,
						photo: '',
						time: localUser.time || new Date().getTime(),
						roles: defaultRoles,
						authBtnList: defaultAuthBtnList,
						name: localUser.name || '',
						hasUnderLower: localUser.hasUnderLower,
						hasunderling: localUser.hasunderling,
						dept: localUser.dept,
					};
					Session.set('userInfo', userInfos);
					resolve(userInfos);
				}, 0);
			});
		},
	},
});
