import axios, { AxiosInstance } from 'axios';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Session } from '/@/utils/storage';
import qs from 'qs';

// 配置新建一个 axios 实例
const service: AxiosInstance = axios.create({
	baseURL: import.meta.env.VITE_API_URL,
	timeout: 50000,
	headers: { 'Content-Type': 'application/json' },
	paramsSerializer: {
		serialize(params) {
			return qs.stringify(params, { allowDots: true });
		},
	},
});

/** 后端业务 msg 映射为面向用户的提示 */
const resolveBizMessage = (msg: string): string => {
	const map: Record<string, string> = {
		'接口路径找不到': '功能暂时不可用，请稍后重试或联系管理员',
		'不存在': '未找到相关数据，请刷新后重试',
		'该用户不存在': '未找到对应人员信息，请检查数据是否已录入',
		'该员工不存在': '未找到该员工信息',
		'获取审核人姓名和部门名称失败': '未能加载审核人信息，请稍后重试',
	};
	return map[msg] || msg;
};

/** 将 HTTP/业务错误转为用户可读提示，技术细节仅输出到控制台 */
const resolveHttpErrorMessage = (error: any): string => {
	const status = error.response?.status;
	const bizCode = error.response?.data?.code;
	const bizMsg = error.response?.data?.msg;

	if (typeof bizMsg === 'string' && bizMsg.trim() && [400, 403, 500].includes(bizCode)) {
		return resolveBizMessage(bizMsg);
	}

	switch (status) {
		case 400:
			return bizMsg || '请求参数有误，请检查后重试';
		case 401:
			return '登录已失效，请重新登录';
		case 403:
			return bizMsg || '暂无权限执行此操作';
		case 404:
			return '服务暂时不可用，请稍后重试';
		case 408:
			return '请求超时，请稍后重试';
		case 500:
			return bizMsg || '服务器异常，请稍后重试';
		case 502:
		case 503:
		case 504:
			return '服务繁忙，请稍后再试';
		default:
			return '网络异常，请稍后重试';
	}
};

// 添加请求拦截器
service.interceptors.request.use(
	(config) => {
		// 在发送请求之前做些什么 token
		if (Session.get('token')) {
			config.headers!['Authorization'] = `${Session.get('token')}`;
		}
		return config;
	},
	(error) => {
		// 对请求错误做些什么

		return Promise.reject(error);
	}
);

// 添加响应拦截器
service.interceptors.response.use(
	(response) => {
		// 对响应数据做点什么
		const res = response.data;
		if (res.code && res.code !== 200) {
			// `token` 过期或者账号已在别处登录
			if (res.code === 401 || res.code === 4001) {
				Session.clear(); // 清除浏览器全部临时缓存
				window.location.href = '/'; // 去登录页
				ElMessageBox.alert('你已被登出，请重新登录', '提示', {})
					.then(() => { })
					.catch(() => { });
			}
			if (res.code === 500 || res.code === 403 || res.code === 400) {
				ElMessage({
					message: typeof res.msg === 'string' ? resolveBizMessage(res.msg) : '操作失败，请稍后重试',
					type: 'error'
				});
			}
			return Promise.reject(service.interceptors.response);
		} else {
			return res;
		}
	},
	(error) => {
		console.error('[API]', error.config?.method, error.config?.url, error.response?.status, error.response?.data ?? error.message);
		if (error.message?.includes('timeout')) {
			ElMessage.error('请求超时，请稍后重试');
		} else if (error.code === 'ERR_NETWORK' || !error.response) {
			ElMessage.error('无法连接服务器，请确认网络正常或联系管理员');
		} else {
			ElMessage.error(resolveHttpErrorMessage(error));
		}

		return Promise.reject(error);
	}
);

// 导出 axios 实例
export default service;
