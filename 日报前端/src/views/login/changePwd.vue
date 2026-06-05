<template>
	<div class="login-container flex">
		<div class="login-left">
			<div class="login-left-logo">
				<!-- <img :src="logoMini" /> -->
				<div class="login-left-logo-text">
					<span>{{ getThemeConfig.globalViceTitle }}</span>
					<span class="login-left-logo-text-msg">{{ getThemeConfig.globalViceTitleMsg }}</span>
				</div>
			</div>
			<div class="login-left-img">
				<img :src="loginMain" />
			</div>
			<img :src="loginBg" class="login-left-waves" />
		</div>
		<div class="login-right flex">
			<div class="login-right-warp flex-margin">
				<span class="login-right-warp-one"></span>
				<span class="login-right-warp-two"></span>
				<div class="login-right-warp-mian">
					<div class="login-right-warp-main-title">密码修改</div>
					<div class="login-right-warp-main-form">
						<el-form size="large" class="login-content-form">
							<el-form-item class="login-animation1">
								<el-input
									text
									:placeholder="$t('message.account.accountPlaceholder1')"
									v-model="state.ruleForm.ntNumber"
									clearable
									autocomplete="off"
								>
									<template #prefix>
										<el-icon class="el-input__icon"><ele-User /></el-icon>
									</template>
								</el-input>
							</el-form-item>
							<el-form-item class="login-animation2">
								<el-input
									:type="state.isShowPassword ? 'text' : 'password'"
									:placeholder="$t('message.account.accountPlaceholder2')"
									v-model="state.ruleForm.oldPassword"
									autocomplete="off"
								>
									<template #prefix>
										<el-icon class="el-input__icon"><ele-Unlock /></el-icon>
									</template>
									<template #suffix>
										<i
											class="iconfont el-input__icon login-content-password"
											:class="state.isShowPassword ? 'icon-yincangmima' : 'icon-xianshimima'"
											@click="state.isShowPassword = !state.isShowPassword"
										>
										</i>
									</template>
								</el-input>
							</el-form-item>
							<el-form-item class="login-animation2">
								<el-input
									:type="state.isShowPassword1 ? 'text' : 'password'"
									:placeholder="$t('message.account.accountPlaceholder3')"
									v-model="state.ruleForm.newPassword"
									autocomplete="off"
								>
									<template #prefix>
										<el-icon class="el-input__icon"><ele-Unlock /></el-icon>
									</template>
									<template #suffix>
										<i
											class="iconfont el-input__icon login-content-password"
											:class="state.isShowPassword1 ? 'icon-yincangmima' : 'icon-xianshimima'"
											@click="state.isShowPassword1 = !state.isShowPassword1"
										>
										</i>
									</template>
								</el-input>
							</el-form-item>
							<el-form-item class="login-animation2">
								<el-input
									:type="state.isShowPassword2 ? 'text' : 'password'"
									:placeholder="$t('message.account.accountPlaceholder3')"
									v-model="state.ruleForm.querenpassword"
									autocomplete="off"
								>
									<template #prefix>
										<el-icon class="el-input__icon"><ele-Unlock /></el-icon>
									</template>
									<template #suffix>
										<i
											class="iconfont el-input__icon login-content-password"
											:class="state.isShowPassword2 ? 'icon-yincangmima' : 'icon-xianshimima'"
											@click="state.isShowPassword2 = !state.isShowPassword2"
										>
										</i>
									</template>
								</el-input>
							</el-form-item>

							<el-form-item class="login-animation4">
								<el-button type="primary" class="login-content-submit" round v-waves @click="onSignIn" :loading="state.loading.signIn">
									<span>{{ $t('message.account.changePasswordBtnText') }}</span>
								</el-button>
							</el-form-item>
						</el-form>
					</div>
				</div>
			</div>
		</div>
	</div>
</template>

<script setup lang="ts" name="loginIndex">
import { defineAsyncComponent, onMounted, reactive, computed } from 'vue';
import { useRouter } from 'vue-router';
import { storeToRefs } from 'pinia';
import { useThemeConfig } from '/@/stores/themeConfig';
import { NextLoading } from '/@/utils/loading';
import loginMain from '/@/assets/login-main.svg';
import loginBg from '/@/assets/login-bg.svg';
import { useLoginApi } from '/@/api/login/index';
import { ElMessage } from 'element-plus';
import { Local } from '/@/utils/storage';
// 引入组件
const userApi = useLoginApi();
const router = useRouter();
// 定义变量内容
const storesThemeConfig = useThemeConfig();
const { themeConfig } = storeToRefs(storesThemeConfig);

// 获取布局配置信息
const getThemeConfig = computed(() => {
	return themeConfig.value;
});

const state = reactive({
	isShowPassword: false,
	isShowPassword1: false,
	isShowPassword2: false,
	ruleForm: {
		ntNumber: '',
		oldPassword: '',
		newPassword: '',
		querenpassword: '',
	},
	loading: {
		signIn: false,
	},
});

const onSignIn = async () => {
	state.loading.signIn = true;
	if (state.ruleForm.querenpassword.length < 6 || state.ruleForm.newPassword.length < 6) {
		ElMessage({
			message: '密码长度不能小于6位',
			type: 'error',
		});
		state.loading.signIn = false;
		return;
	}
	if (state.ruleForm.newPassword != state.ruleForm.querenpassword) {
		ElMessage({
			message: '两次输入的密码不一致',
			type: 'error',
		});
		
		state.loading.signIn = false;
		return;
	}
	userApi.changePassword(state.ruleForm).then(async (res) => {
		// 存储 token 到浏览器缓存
		if (res.msg == '修改成功' && res.code == 200) {
			ElMessage({
				message: res.msg,
				type: 'success',
			});
			router.replace({ path: '/login' });
		} else {
			ElMessage({
				message: res.msg,
				type: 'error',
			});
		}
	});
};
// 页面加载时
onMounted(() => {
	if (Local.get('user')) {
		state.ruleForm.ntNumber = Local.get('user').userName ? Local.get('user').userName : '';
	}
	NextLoading.done();
});
</script>

<style scoped lang="scss">
.login-container {
	height: 100%;
	background: var(--el-color-white);
	.login-left {
		flex: 1;
		position: relative;
		background-color: rgba(211, 239, 255, 1);
		margin-right: 100px;
		.login-left-logo {
			display: flex;
			align-items: center;
			position: absolute;
			top: 50px;
			left: 80px;
			z-index: 1;
			animation: logoAnimation 0.3s ease;
			img {
				width: 52px;
				height: 52px;
			}
			.login-left-logo-text {
				display: flex;
				flex-direction: column;
				span {
					margin-left: 10px;
					font-size: 28px;
					color: #26a59a;
				}
				.login-left-logo-text-msg {
					font-size: 12px;
					color: #32a99e;
				}
			}
		}
		.login-left-img {
			position: absolute;
			top: 50%;
			left: 50%;
			transform: translate(-50%, -50%);
			width: 100%;
			height: 52%;
			img {
				width: 100%;
				height: 100%;
				animation: error-num 0.6s ease;
			}
		}
		.login-left-waves {
			position: absolute;
			top: 0;
			right: -100px;
		}
	}
	.login-right {
		width: 700px;
		.login-right-warp {
			border: 1px solid var(--el-color-primary-light-3);
			border-radius: 3px;
			width: 500px;
			height: 500px;
			position: relative;
			overflow: hidden;
			background-color: var(--el-color-white);
			.login-right-warp-one,
			.login-right-warp-two {
				position: absolute;
				display: block;
				width: inherit;
				height: inherit;
				&::before,
				&::after {
					content: '';
					position: absolute;
					z-index: 1;
				}
			}
			.login-right-warp-one {
				&::before {
					filter: hue-rotate(0deg);
					top: 0px;
					left: 0;
					width: 100%;
					height: 3px;
					background: linear-gradient(90deg, transparent, var(--el-color-primary));
					animation: loginLeft 3s linear infinite;
				}
				&::after {
					filter: hue-rotate(60deg);
					top: -100%;
					right: 2px;
					width: 3px;
					height: 100%;
					background: linear-gradient(180deg, transparent, var(--el-color-primary));
					animation: loginTop 3s linear infinite;
					animation-delay: 0.7s;
				}
			}
			.login-right-warp-two {
				&::before {
					filter: hue-rotate(120deg);
					bottom: 2px;
					right: -100%;
					width: 100%;
					height: 3px;
					background: linear-gradient(270deg, transparent, var(--el-color-primary));
					animation: loginRight 3s linear infinite;
					animation-delay: 1.4s;
				}
				&::after {
					filter: hue-rotate(300deg);
					bottom: -100%;
					left: 0px;
					width: 3px;
					height: 100%;
					background: linear-gradient(360deg, transparent, var(--el-color-primary));
					animation: loginBottom 3s linear infinite;
					animation-delay: 2.1s;
				}
			}
			.login-right-warp-mian {
				display: flex;
				flex-direction: column;
				height: 100%;
				.login-right-warp-main-title {
					height: 130px;
					line-height: 130px;
					font-size: 27px;
					text-align: center;
					letter-spacing: 3px;
					animation: logoAnimation 0.3s ease;
					animation-delay: 0.3s;
					color: var(--el-text-color-primary);
				}
				.login-right-warp-main-form {
					flex: 1;
					padding: 0 50px 50px;
					.login-content-main-sacn {
						position: absolute;
						top: 0;
						right: 0;
						width: 50px;
						height: 50px;
						overflow: hidden;
						cursor: pointer;
						transition: all ease 0.3s;
						color: var(--el-color-primary);
						&-delta {
							position: absolute;
							width: 35px;
							height: 70px;
							z-index: 2;
							top: 2px;
							right: 21px;
							background: var(--el-color-white);
							transform: rotate(-45deg);
						}
						&:hover {
							opacity: 1;
							transition: all ease 0.3s;
							color: var(--el-color-primary) !important;
						}
						i {
							width: 47px;
							height: 50px;
							display: inline-block;
							font-size: 48px;
							position: absolute;
							right: 1px;
							top: 0px;
						}
					}
				}
			}
		}
	}
}
</style>
